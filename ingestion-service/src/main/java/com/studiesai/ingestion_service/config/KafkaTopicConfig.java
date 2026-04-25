package com.studiesai.ingestion_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic imageUploadedTopic() {
        return TopicBuilder.name("note.image.uploaded")
                .partitions(1) // 1 partición es suficiente para desarrollo local
                .replicas(1)   // 1 réplica porque solo tienes un nodo de Kafka local
                .build();
    }
}
