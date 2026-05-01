package com.cryptoexchange.user_service.service;

import com.cryptoexchange.user_service.dto.kafka.UserActivatedEvent;
import com.cryptoexchange.user_service.dto.kafka.UserRegisteredEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class UserEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.user-registered}")
    private String userRegisteredTopic;

    @Value("${app.kafka.topics.user-activated}")
    private String userActivatedTopic;

    public UserEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserRegistered(UserRegisteredEvent event) {
        log.info("Publishing UserRegisteredEvent: {}", event);

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(userRegisteredTopic, event.getUserId().toString(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published successfully to topic [{}], partition [{}], offset [{}]",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish event to topic [{}]: {}",
                        userRegisteredTopic, ex.getMessage(), ex);
            }
        });
    }


    public void publishUserActivated(UserActivatedEvent event)
    {
        log.info("Publishing userActivatedEvent {}",event);

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(userActivatedTopic, event.getUserId().toString(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published successfully to topic ");
            } else {
                log.error("Failed to publish event to topic [{}]: {}",
                        userRegisteredTopic, ex.getMessage(), ex);
            }
        });



    }
}