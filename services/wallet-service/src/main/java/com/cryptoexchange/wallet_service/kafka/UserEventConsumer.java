package com.cryptoexchange.wallet_service.kafka;


import com.cryptoexchange.wallet_service.event.UserActivatedEvent;
import com.cryptoexchange.wallet_service.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UserEventConsumer {

    private final WalletService walletService;
    public static final String CONSUMER_GROUP = "wallet-service";

    public UserEventConsumer(WalletService walletService) {
        this.walletService = walletService;
    }


    @KafkaListener(
            topics = "user.activated",
            groupId = CONSUMER_GROUP ,
            properties = {
            "spring.json.value.default.type=com.cryptoexchange.wallet_service.event.UserActivatedEvent" }
    )
    public void handleUserActivated(UserActivatedEvent event){
        log.info("Received UserActivatedEvent: userId={}, email={}",
                event.getUserId(), event.getEmail());

        try {
            walletService.createWalletForUser(event.getUserId());
            log.info("Wallet created successfully for user: {}", event.getUserId());
        } catch (Exception e) {
            log.error("Failed to create wallet for user: {}", event.getUserId(), e);
            throw e;
        }
    }

}
