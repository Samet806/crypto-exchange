package com.cryptoexchange.wallet_service.kafka;

import com.cryptoexchange.wallet_service.event.TradeExecutedEvent;
import com.cryptoexchange.wallet_service.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class TradeEventConsumer {

    private final WalletService walletService;

    public TradeEventConsumer(WalletService walletService) {
        this.walletService = walletService;
    }

    @KafkaListener(topics = "trade-executed", groupId = "wallet-service",
            properties = {
                    "spring.json.value.default.type=com.cryptoexchange.wallet_service.event.TradeExecutedEvent"
            })
    public void handleTradeExecuted(TradeExecutedEvent event) {
        log.info("TradeExecutedEvent received: tradeId={}, symbol={}, amount={}, price={}",
                event.getTradeId(), event.getSymbol(), event.getAmount(), event.getPrice());

        try {
            walletService.settleTrade(event);
            log.info("Trade settled: tradeId={}", event.getTradeId());
        } catch (Exception e) {
            log.error("Failed to settle trade: tradeId={}", event.getTradeId(), e);
            throw e;
        }
    }
}