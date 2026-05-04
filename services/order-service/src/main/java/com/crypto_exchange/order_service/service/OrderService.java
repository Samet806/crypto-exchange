package com.crypto_exchange.order_service.service;


import com.crypto_exchange.order_service.dto.request.CreateOrderRequest;
import com.crypto_exchange.order_service.dto.response.OrderResponse;
import com.crypto_exchange.order_service.dto.response.PageResponse;
import com.crypto_exchange.order_service.entity.Order;
import com.crypto_exchange.order_service.entity.OrderSide;
import com.crypto_exchange.order_service.entity.OrderStatus;
import com.crypto_exchange.order_service.event.TradeExecutedEvent;
import com.crypto_exchange.order_service.exception.InvalidOrderException;
import com.crypto_exchange.order_service.exception.OrderNotFoundException;
import com.crypto_exchange.order_service.grpc.MatchingGrpcClient;
import com.crypto_exchange.order_service.grpc.WalletGrpcClient;
import com.crypto_exchange.order_service.mapper.OrderMapper;
import com.crypto_exchange.order_service.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service

public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final WalletGrpcClient walletGrpcClient;
    private final MatchingGrpcClient matchingGrpcClient;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper, WalletGrpcClient walletGrpcClient, MatchingGrpcClient matchingGrpcClient) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.walletGrpcClient = walletGrpcClient;
        this.matchingGrpcClient = matchingGrpcClient;
    }

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public OrderResponse createOrder(UUID userId, CreateOrderRequest request) {
        validateOrder(request);

        UUID orderId = UUID.randomUUID();

        // Lock hesapla
        String[] parts = request.getSymbol().split("/");
        String baseAsset = parts[0];
        String quoteAsset = parts[1];

        String lockAsset;
        BigDecimal lockAmount;

        if (request.getSide() == OrderSide.BUY) {
            lockAsset = quoteAsset;
            lockAmount = request.getPrice().multiply(request.getAmount());
        } else {
            lockAsset = baseAsset;
            lockAmount = request.getAmount();
        }

        // 1. Wallet lock
        walletGrpcClient.lockBalance(userId, lockAsset, lockAmount, orderId.toString());

        // 2. DB save
        Order order;
        try {
            order = Order.builder()
                    .id(orderId)
                    .userId(userId)
                    .symbol(request.getSymbol())
                    .side(request.getSide())
                    .type(request.getType())
                    .price(request.getPrice())
                    .amount(request.getAmount())
                    .status(OrderStatus.PENDING)
                    .build();

            order = orderRepository.save(order);
        } catch (Exception e) {
            log.error("DB save failed, attempting unlock", e);
            try {
                walletGrpcClient.unlockBalance(userId, lockAsset, lockAmount, orderId.toString());
            } catch (Exception unlockEx) {
                log.error("CRITICAL: Unlock failed!", unlockEx);
            }
            throw e;
        }

        // 3. Matching engine'e gönder
        try {
            matchingGrpcClient.submitOrder(order);
        } catch (Exception e) {
            log.error("Matching submit failed, attempting rollback", e);
            // DB'den sil + unlock
            try {
                orderRepository.delete(order);
                walletGrpcClient.unlockBalance(userId, lockAsset, lockAmount, orderId.toString());
            } catch (Exception rollbackEx) {
                log.error("CRITICAL: Rollback failed!", rollbackEx);
            }
            throw e;
        }

        log.info("Order created and submitted: orderId={}, locked {} {}", orderId, lockAmount, lockAsset);
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID userId, UUID orderId) {
        // 1. Order'ı bul
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        // 2. Sahiplik kontrolü
        if (!order.getUserId().equals(userId)) {
            throw new OrderNotFoundException("Order not found: " + orderId);
        }

        // 3. Status kontrolü
        if (order.getStatus() != OrderStatus.PENDING &&
                order.getStatus() != OrderStatus.PARTIALLY_FILLED) {
            throw new InvalidOrderException(
                    "Cannot cancel order in status: " + order.getStatus());
        }

        // 4. Unlock hesapla
        String[] parts = order.getSymbol().split("/");
        String baseAsset = parts[0];
        String quoteAsset = parts[1];

        BigDecimal remaining = order.getRemainingAmount();
        String unlockAsset;
        BigDecimal unlockAmount;

        if (order.getSide() == OrderSide.BUY) {
            unlockAsset = quoteAsset;
            unlockAmount = order.getPrice().multiply(remaining);
        } else {
            unlockAsset = baseAsset;
            unlockAmount = remaining;
        }

        // 5. Matching engine'den çıkar (önce bunu yap)
        try {
            matchingGrpcClient.cancelOrder(orderId.toString(), order.getSymbol());
        } catch (Exception e) {
            log.error("Matching cancel failed", e);
            throw new RuntimeException("Failed to cancel order in matching engine", e);
        }

        // 6. Wallet'a unlock at
        walletGrpcClient.unlockBalance(userId, unlockAsset, unlockAmount, orderId.toString());

        // 7. DB'de status güncelle
        Order saved;
        try {
            order.setStatus(OrderStatus.CANCELLED);
            saved = orderRepository.save(order);
        } catch (Exception e) {
            log.error("DB save failed after unlock, attempting re-lock", e);
            try {
                walletGrpcClient.lockBalance(userId, unlockAsset, unlockAmount, orderId.toString());
            } catch (Exception relockEx) {
                log.error("CRITICAL: Re-lock failed!", relockEx);
            }
            throw e;
        }

        log.info("Order cancelled: orderId={}, unlocked {} {}", orderId, unlockAmount, unlockAsset);
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID userId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found: " + orderId));

        if (!order.getUserId().equals(userId)) {
            throw new OrderNotFoundException("Order not found: " + orderId);
        }

        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getMyOrders(UUID userId, Pageable pageable) {

        Page<Order> page = orderRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return new PageResponse<>(
                page.map(orderMapper::toResponse).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOpenOrders(UUID userId) {
        List<OrderStatus> openStatuses = List.of(
                OrderStatus.PENDING,
                OrderStatus.PARTIALLY_FILLED
        );
        return orderRepository
                .findByUserIdAndStatusInOrderByCreatedAtDesc(userId, openStatuses)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    private void validateOrder(CreateOrderRequest request) {
        if (request.getAmount().signum() <= 0) {
            throw new InvalidOrderException("Amount must be positive");
        }
        if (request.getPrice() != null && request.getPrice().signum() <= 0) {
            throw new InvalidOrderException("Price must be positive");
        }
        if (!request.getSymbol().contains("/")) {
            throw new InvalidOrderException("Symbol must be in format BASE/QUOTE");
        }
    }

    @Transactional
    public void markOrderAsFilled(TradeExecutedEvent event) {
        UUID buyOrderId = event.getBuyOrderId();
        UUID sellOrderId = event.getSellOrderId();
        BigDecimal tradeAmount = event.getAmount();

        // 1. Buy order güncelle
        updateOrderFill(buyOrderId, tradeAmount, event.getTradeId());

        // 2. Sell order güncelle
        updateOrderFill(sellOrderId, tradeAmount, event.getTradeId());

        log.info("Both orders updated for tradeId={}: buyOrderId={}, sellOrderId={}",
                event.getTradeId(), buyOrderId, sellOrderId);
    }

    private void updateOrderFill(UUID orderId, BigDecimal tradeAmount, UUID tradeId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for trade settlement: " + orderId));

        BigDecimal newFilled = order.getFilledAmount().add(tradeAmount);
        order.setFilledAmount(newFilled);

        // Status belirle
        if (newFilled.compareTo(order.getAmount()) >= 0) {
            order.setStatus(OrderStatus.FILLED);
        } else {
            order.setStatus(OrderStatus.PARTIALLY_FILLED);
        }

        orderRepository.save(order);

        log.info("Order updated: orderId={}, status={}, filled={}/{}, tradeId={}",
                orderId, order.getStatus(), newFilled, order.getAmount(), tradeId);
    }
}