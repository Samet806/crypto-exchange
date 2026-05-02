package com.cryptoexchange.trade_service.kafka;

import com.cryptoexchange.trade_service.event.TradeExecutedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component

public class TradeEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;


    private static final String TOPIC = "trade-executed";

    public TradeEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTradeExecuted(TradeExecutedEvent event) {
        log.info("Publishing TradeExecutedEvent to Kafka for tradeId: {}", event.getTradeId());

        CompletableFuture<SendResult<String,Object>> future=  kafkaTemplate.send(TOPIC, event.getTradeId().toString(), event);

        future.whenComplete((result,ex)->{
            if (ex == null) {
                log.info("trade-executed event published successfully to topic [{}], partition={}, offset={}",
                        TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish trade-executed to topic [{}]",
                        TOPIC, ex);
            }
        });

    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTradeExecuted(TradeExecutedEvent event) {
        log.info("Transaction commit edildi, Kafka mesajı gönderiliyor. TradeId: {}", event.getTradeId());
        publishTradeExecuted(event);
    }
}