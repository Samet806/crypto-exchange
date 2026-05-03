package com.crypto_exchange.matching_engine.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@Slf4j
public class RedisConfig {

    @Bean
    public RedisTemplate<String,Object> configureRedis(RedisConnectionFactory connectionFactory){
          RedisTemplate<String,Object> template=new RedisTemplate<>();

        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());

        template.setConnectionFactory(connectionFactory);

        return template;
    }

    @Bean
    CommandLineRunner testRedis(RedisTemplate<String, String> redisTemplate) {
        return args -> {
            try {
                redisTemplate.opsForValue().set("matching:test", "hello");
                String value = redisTemplate.opsForValue().get("matching:test");
                log.info("✅ Redis test value: {}", value);
            } catch (Exception e) {
                log.error("❌ Redis connection failed", e);
            }
        };
    }

}
