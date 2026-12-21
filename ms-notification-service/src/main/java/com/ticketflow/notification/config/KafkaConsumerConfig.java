package com.ticketflow.notification.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class KafkaConsumerConfig {

    // En cas d'erreur : 3 nouvelles tentatives espacees d'1 s, puis le message est ignore (journalise)
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(
                (message, erreur) -> log.error("Message Kafka abandonne apres 3 tentatives : {}", erreur.getMessage()),
                new FixedBackOff(1000L, 3));
    }
}
