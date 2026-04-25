package com.studiesai.cognitive_service.config;

import com.studiesai.cognitive_service.event.ImageUploadedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.ExponentialBackOff;

import java.util.HashMap;
import java.util.Map;


// Esta clase es el encargado de configurar el consumer
// a que clase JAVA deserializar los mensajes
@Configuration
public class KafkaConsumerConfig {


    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;


    // Aca el consumer factory es el que se encarga de crear los consumidores
    // Cuando el listener necesita un consumidor nuevo , lo pide a esta fabrica
    @Bean
    public ConsumerFactory<String, ImageUploadedEvent> consumerFactory() {
        // Aca le decimos los bytes del value conviértelos a un objeto ImageUploadedEvent
        JsonDeserializer<ImageUploadedEvent> jsonDeserializer = new JsonDeserializer<>(ImageUploadedEvent.class);
        jsonDeserializer.addTrustedPackages("*");
        jsonDeserializer.setUseTypeHeaders(false); // Ignora los headers del Ingestion Service para que no llegue los headers

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        // Dejaremos el autocommit en true por ahora para simplificar la prueba
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false); // Manual para que el retry funcione, porque con esto kafka solo confirma el mensaje como leido si spring lo confirma

        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, jsonDeserializer);
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), jsonDeserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ImageUploadedEvent>
    kafkaListenerContainerFactory(  KafkaTemplate<String, Object> kafkaTemplate) {


        // Recuperador: envía el mensaje fallido al tópico DLQ
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                // Enviamos siempre al tópico fijo osea "note.processing.failed" en vez de {topic}.DLT
                (record, ex) -> new org.apache.kafka.common.TopicPartition("note.processing.failed", 0)
        );

        // Backoff exponencial: reintenta 3 veces con espera creciente
        ExponentialBackOff backOff = new ExponentialBackOff(1_000L, 2.0); // 1s, 2s, 4s
        backOff.setMaxAttempts(3); // Maximo de intentos es 3 , luego se envia al DLQ

        // Aca definimos el errorHandler que es el encargado de manejar los errores
        // y el recoverer que es el encargado de enviar el mensaje al tópico DLQ
        // Aca lo que sucede es que el errorHandler maneja los errores y el recoverer envia el mensaje al tópico DLQ
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        ConcurrentKafkaListenerContainerFactory<String, ImageUploadedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());
        factory.setCommonErrorHandler(errorHandler);
        factory.setConcurrency(1); // Bájalo a 1 para pruebas locales si solo tienes 1 partición en tu tópico
        return factory;
    }

}
