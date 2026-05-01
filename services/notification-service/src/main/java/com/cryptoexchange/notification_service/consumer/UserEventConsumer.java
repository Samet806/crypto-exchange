package com.cryptoexchange.notification_service.consumer;


import com.cryptoexchange.notification_service.dto.kafka.UserRegisteredEvent;
import com.cryptoexchange.notification_service.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserEventConsumer {

    private final EmailService emailService;

    public UserEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.user-registered}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleUserRegistered(
            @Payload UserRegisteredEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received UserRegisteredEvent from topic={}, partition={}, offset={}: {}",
                topic, partition, offset, event);

        try {
            emailService.sendVerificationEmail(
                    event.getEmail(),
                    event.getFirstName(),
                    event.getVerificationToken()
            );
            log.info("Verification email sent successfully to: {}", event.getEmail());

        } catch (Exception e) {
            log.error("Failed to send verification email for user: {}, email: {}",
                    event.getUserId(), event.getEmail(), e);
            throw e;
        }
    }
}