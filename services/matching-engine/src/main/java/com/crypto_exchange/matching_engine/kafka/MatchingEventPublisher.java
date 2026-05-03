package com.crypto_exchange.matching_engine.kafka;

import com.crypto_exchange.matching_engine.event.TradeMatchedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@RequiredArgsConstructor
@Component
public class MatchingEventPublisher {

    private final KafkaTemplate<String,Object> kafkaTemplate;
    private static final String TOPIC="trade-matched";

    public  void publishTradeMatched(TradeMatchedEvent event){

        log.info("Publishing TradeMatchedEvent: buyOrderId:{}, sellOrderId={}",event.getBuyOrderId(),event.getSellOrderId());

        CompletableFuture<SendResult<String,Object>> future= kafkaTemplate.send(TOPIC,event.getSymbol(),event);

        future.whenComplete((result,ex)->{
            if (ex == null) {
                log.info("TradeMatchedEvent published successfully to topic [{}], partition={}, offset={}",
                        TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish TradeMatchedEvent to topic [{}]",
                        TOPIC, ex);
            }
        });

    }
}
