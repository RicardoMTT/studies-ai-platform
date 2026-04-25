package com.studiesai.cognitive_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic imageUploadedTopic() {
        return TopicBuilder.name("study.material.generated")
                .partitions(1) // 1 partición es suficiente para desarrollo local
                .replicas(1)   // 1 réplica porque solo tienes un nodo de Kafka local
                .build();
    }


    @Bean
    public NewTopic processingFailedTopic() {
        return TopicBuilder.name("note.processing.failed")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
