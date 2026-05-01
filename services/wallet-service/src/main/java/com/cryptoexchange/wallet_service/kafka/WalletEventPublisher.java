package com.cryptoexchange.wallet_service.kafka;

import com.cryptoexchange.wallet_service.event.BalanceUpdatedEvent;
import com.cryptoexchange.wallet_service.event.WalletCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class WalletEventPublisher {

    private static final String WALLET_CREATED_TOPIC = "wallet-created-events";
    private static final String BALANCE_UPDATED_TOPIC = "balance-updated-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishWalletCreated(WalletCreatedEvent event) {
        log.info("Publishing WalletCreatedEvent: {}", event);

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(WALLET_CREATED_TOPIC, event.getUserId().toString(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("WalletCreatedEvent published successfully to topic [{}], partition={}, offset={}",
                        WALLET_CREATED_TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish WalletCreatedEvent to topic [{}]",
                        WALLET_CREATED_TOPIC, ex);
            }
        });
    }


    public void publishBalanceUpdated(BalanceUpdatedEvent event) {
        log.info("Publishing BalanceUpdatedEvent: {}", event);

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(BALANCE_UPDATED_TOPIC, event.getUserId().toString(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("BalanceUpdatedEvent published successfully to topic [{}], partition={}, offset={}",
                        BALANCE_UPDATED_TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish BalanceUpdatedEvent to topic [{}]",
                        BALANCE_UPDATED_TOPIC, ex);
            }
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBalanceUpdated(BalanceUpdatedEvent event) {
        publishBalanceUpdated(event);
    }
}