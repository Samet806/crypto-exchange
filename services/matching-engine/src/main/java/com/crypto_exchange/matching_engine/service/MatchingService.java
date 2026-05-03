package com.crypto_exchange.matching_engine.service;

import com.crypto_exchange.matching_engine.event.TradeMatchedEvent;
import com.crypto_exchange.matching_engine.kafka.MatchingEventPublisher;
import com.cryptoexchange.matching_engine.grpc.MatchingOrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchingService {

    private final OrderBookService orderBookService;
    private final MatchingEventPublisher  eventPublisher;

    public void processOrder(MatchingOrderRequest order) {
        String oppositeSide = "BUY".equals(order.getSide()) ? "SELL" : "BUY";
        BigDecimal incomingPrice = new BigDecimal(order.getPrice());
        BigDecimal incomingAmount = new BigDecimal(order.getAmount());

        // 1. Karşı taraftan en iyi order'ı al
        Set<String> topOpposite = orderBookService.getTopOrders(
                order.getSymbol(), oppositeSide, 1);

        if (topOpposite == null || topOpposite.isEmpty()) {
            // Karşı tarafta hiç order yok → orderbook'a ekle, bekle
            log.info("No opposite order, adding to orderbook: orderId={}", order.getOrderId());
            orderBookService.addOrder(order);
            return;
        }

        String oppositeOrderId = topOpposite.iterator().next();
        Map<Object, Object> opposite = orderBookService.getOrderDetails(oppositeOrderId);

        if (opposite == null || opposite.isEmpty()) {
            log.warn("Opposite order in sorted set but hash empty: orderId={}", oppositeOrderId);
            orderBookService.addOrder(order);
            return;
        }

        BigDecimal oppositePrice = new BigDecimal((String) opposite.get("price"));
        BigDecimal oppositeAmount = new BigDecimal((String) opposite.get("remainingAmount"));

        // 2. Fiyat eşleşme kontrolü
        boolean priceMatches;
        if ("BUY".equals(order.getSide())) {
            // BUY price >= SELL price ise eşleşir
            priceMatches = incomingPrice.compareTo(oppositePrice) >= 0;
        } else {
            // SELL price <= BUY price ise eşleşir
            priceMatches = incomingPrice.compareTo(oppositePrice) <= 0;
        }

        if (!priceMatches) {
            log.info("Price doesn't match, adding to orderbook: incoming={}, opposite={}",
                    incomingPrice, oppositePrice);
            orderBookService.addOrder(order);
            return;
        }

        // 3. Eşleşme var — trade yarat
        // ŞİMDİLİK: tam eşleşme varsayalım (amount aynı)
        if (incomingAmount.compareTo(oppositeAmount) != 0) {
            log.warn("Partial fill not yet supported. Adding to orderbook. incoming={}, opposite={}",
                    incomingAmount, oppositeAmount);
            orderBookService.addOrder(order);
            return;
        }

        // Trade!
        BigDecimal tradePrice = oppositePrice;  // resting order'ın fiyatı kullanılır (maker price)
        BigDecimal tradeAmount = incomingAmount;

        String buyOrderId, sellOrderId, buyerId, sellerId;
        if ("BUY".equals(order.getSide())) {
            buyOrderId = order.getOrderId();
            sellOrderId = oppositeOrderId;
            buyerId = order.getUserId();
            sellerId = (String) opposite.get("userId");
        } else {
            buyOrderId = oppositeOrderId;
            sellOrderId = order.getOrderId();
            buyerId = (String) opposite.get("userId");
            sellerId = order.getUserId();
        }

        log.info("MATCH! buyOrderId={}, sellOrderId={}, price={}, amount={}",
                buyOrderId, sellOrderId, tradePrice, tradeAmount);

        // Karşı order'ı orderbook'tan kaldır
        orderBookService.removeOrder(oppositeOrderId, order.getSymbol());

        TradeMatchedEvent event = TradeMatchedEvent.builder()
                .buyOrderId(buyOrderId)
                .sellOrderId(sellOrderId)
                .buyerId(buyerId)
                .sellerId(sellerId)
                .symbol(order.getSymbol())
                .price(tradePrice)
                .amount(tradeAmount)
                .matchedAt(LocalDateTime.now())
                .build();

        eventPublisher.publishTradeMatched(event);


        log.info("Trade matched: tradeId(simulated)={}, buyOrderId={}, sellOrderId={}",
                UUID.randomUUID(), buyOrderId, sellOrderId);
    }
}