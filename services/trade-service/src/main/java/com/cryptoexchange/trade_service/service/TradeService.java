package com.cryptoexchange.trade_service.service;

import com.cryptoexchange.trade_service.dto.response.TradeSpecialResponse;
import com.cryptoexchange.trade_service.entity.Trade;
import com.cryptoexchange.trade_service.event.TradeExecutedEvent;
import com.cryptoexchange.trade_service.grpc.TradeRequest;
import com.cryptoexchange.trade_service.grpc.TradeResponse;
import com.cryptoexchange.trade_service.mapper.TradeMapper;
import com.cryptoexchange.trade_service.repository.TradeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class TradeService {

    private final TradeRepository tradeRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private  final TradeMapper tradeMapper;

    public TradeService(TradeRepository tradeRepository, ApplicationEventPublisher applicationEventPublisher, TradeMapper tradeMapper) {
        this.tradeRepository = tradeRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.tradeMapper = tradeMapper;
    }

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
}