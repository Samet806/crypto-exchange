package com.cryptoexchange.trade_service.cofig;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic tradeExecutedTopic() {
        return TopicBuilder.name("trade-executed")
                .partitions(3)
                .replicas(1)
                .build();
    }
}