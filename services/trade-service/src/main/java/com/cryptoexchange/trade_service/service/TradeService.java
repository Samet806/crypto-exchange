package com.cryptoexchange.trade_service.service;

import com.cryptoexchange.trade_service.dto.response.TradeSpecialResponse;
import com.cryptoexchange.trade_service.entity.Trade;
import com.cryptoexchange.trade_service.event.TradeExecutedEvent;
import com.cryptoexchange.trade_service.event.TradeMatchedEvent;
import com.cryptoexchange.trade_service.grpc.TradeRequest;
import com.cryptoexchange.trade_service.grpc.TradeResponse;
import com.cryptoexchange.trade_service.mapper.TradeMapper;
import com.cryptoexchange.trade_service.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private  final TradeMapper tradeMapper;



    @Transactional
    public TradeResponse processTrade(TradeRequest request) {

        Trade trade = Trade.builder()
                .symbol(request.getSymbol())
                .price(new BigDecimal(request.getPrice()))
                .amount(new BigDecimal(request.getAmount()))
                .buyerId(UUID.fromString(request.getBuyerId()))
                .sellerId(UUID.fromString(request.getSellerId()))
                .buyOrderId(UUID.fromString(request.getBuyOrderId()))
                .sellOrderId(UUID.fromString(request.getSellOrderId()))
                .build();

        Trade savedTrade = tradeRepository.save(trade);
        log.info("Trade DB'ye kaydedildi: {}", savedTrade.getId());


        TradeExecutedEvent event = tradeMapper.toEvent(savedTrade);
        applicationEventPublisher.publishEvent(event);

        return TradeResponse.newBuilder()
                .setTradeId(savedTrade.getId().toString())
                .setStatus("SUCCESS")
                .setMessage("Trade successfully executed")
                .build();
    }

    @Transactional(readOnly = true)
    public List<TradeSpecialResponse> getTradesByUser(UUID userId) {
        return tradeMapper.toResponseList(
                tradeRepository.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(userId, userId)
        );
    }

    @Transactional(readOnly = true)
    public List<TradeSpecialResponse> getTradesBySymbol(String symbol) {
        return tradeMapper.toResponseList(
                tradeRepository.findBySymbolOrderByCreatedAtDesc(symbol)
        );
    }

    @Transactional
    public void processMatchedTrade(TradeMatchedEvent event) {
        Trade trade = Trade.builder()
                .symbol(event.getSymbol())
                .price(event.getPrice())
                .amount(event.getAmount())
                .buyerId(UUID.fromString(event.getBuyerId()))
                .sellerId(UUID.fromString(event.getSellerId()))
                .buyOrderId(UUID.fromString(event.getBuyOrderId()))
                .sellOrderId(UUID.fromString(event.getSellOrderId()))
                .build();

        Trade savedTrade = tradeRepository.save(trade);
        log.info("Trade saved to DB: tradeId={}", savedTrade.getId());

        // TradeExecutedEvent yayınla (Wallet ve Order servisleri dinleyecek)
        TradeExecutedEvent executedEvent = TradeExecutedEvent.builder()
                .tradeId(savedTrade.getId())
                .buyOrderId(savedTrade.getBuyOrderId())
                .sellOrderId(savedTrade.getSellOrderId())
                .buyerId(savedTrade.getBuyerId())
                .sellerId(savedTrade.getSellerId())
                .symbol(savedTrade.getSymbol())
                .price(savedTrade.getPrice())
                .amount(savedTrade.getAmount())
                .createdAt(savedTrade.getCreatedAt())
                .build();

        applicationEventPublisher.publishEvent(executedEvent);
    }
}