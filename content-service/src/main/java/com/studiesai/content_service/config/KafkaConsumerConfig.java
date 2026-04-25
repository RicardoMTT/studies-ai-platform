package com.studiesai.content_service.config;

import com.studiesai.content_service.dto.StudyMaterialEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;


// Aca tenemos 2 consumer factory porque se consume 2 tipos de eventos distintos
// 1. StudyMaterialEvent del topic study.material.generated
// 2. Map del topic note.processing.failed
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;


    // Este bean se encarga de la creación de un ConsumerFactory que es el encargado de la creación de un consumidor
    @Bean
    public ConsumerFactory<String, StudyMaterialEvent> consumerFactory() {
        JsonDeserializer<StudyMaterialEvent> deserializer = new JsonDeserializer<>(StudyMaterialEvent.class);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }


    // Este bean se encarga de la creación de un ConsumerFactory que es el encargado de la creación de un consumidor a traves de map
    @Bean
    public ConsumerFactory<String, Map> errorConsumerFactory() {
        JsonDeserializer<Map> deserializer = new JsonDeserializer<>(Map.class);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "content-error-group");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Map> errorKafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, Map> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(errorConsumerFactory());
        factory.setConcurrency(1);
        return factory;
    }

    // Este bean es el encargado de la creación de un listener
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, StudyMaterialEvent> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, StudyMaterialEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.setConcurrency(1);
        return factory;
    }
}
