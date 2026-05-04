package com.cryptoexchange.trade_service.kafka;

import com.cryptoexchange.trade_service.event.TradeMatchedEvent;
import com.cryptoexchange.trade_service.service.TradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TradeMatchedConsumer {

    private final TradeService tradeService;

    @KafkaListener(
            topics = "trade-matched",
            groupId = "trade-service",
            properties = {
                    "spring.json.value.default.type=com.cryptoexchange.trade_service.event.TradeMatchedEvent"
            }
    )
    public void handleTradeMatched(TradeMatchedEvent event) {
        log.info("TradeMatchedEvent received: buyOrderId={}, sellOrderId={}, symbol={}, price={}, amount={}",
                event.getBuyOrderId(),
                event.getSellOrderId(),
                event.getSymbol(),
                event.getPrice(),
                event.getAmount());

        try {
            tradeService.processMatchedTrade(event);
            log.info("Trade processed successfully: buyOrderId={}", event.getBuyOrderId());
        } catch (Exception e) {
            log.error("Failed to process matched trade", e);
            throw e;
        }
    }
}