package com.crypto_exchange.order_service.kafka;

import com.crypto_exchange.order_service.event.TradeExecutedEvent;
import com.crypto_exchange.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class TradeExecutedConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "trade-executed", groupId = "order-service",
            properties = {
                    "spring.json.value.default.type=com.crypto_exchange.order_service.event.TradeExecutedEvent"
            })
    public void handleTradeExecuted(TradeExecutedEvent event) {
        log.info("TradeExecutedEvent received to order service: tradeId={}, symbol={}, amount={}, price={}",
                event.getTradeId(), event.getSymbol(), event.getAmount(), event.getPrice());

        try {
            orderService.markOrderAsFilled(event);
            log.info("Trade settled: tradeId={}", event.getTradeId());
        } catch (Exception e) {
            log.error("Failed to settle trade: tradeId={}", event.getTradeId(), e);
            throw e;
        }
    }
}
