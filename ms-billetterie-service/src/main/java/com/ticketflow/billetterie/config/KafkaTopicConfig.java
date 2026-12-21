package com.ticketflow.billetterie.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    // Cree le topic "reservations" au demarrage s'il n'existe pas
    @Bean
    public NewTopic topicReservations(@Value("${ticketflow.kafka.topic:reservations}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }
}
