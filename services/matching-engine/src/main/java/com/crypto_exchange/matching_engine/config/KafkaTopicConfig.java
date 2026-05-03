package com.crypto_exchange.matching_engine.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic tradeMatchedTopic(){
        return TopicBuilder.name("trade-matched")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
