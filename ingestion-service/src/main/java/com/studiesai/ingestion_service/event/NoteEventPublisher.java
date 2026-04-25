package com.studiesai.ingestion_service.event;

import com.studiesai.ingestion_service.config.ImageUploadedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NoteEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "note.image.uploaded";

    public NoteEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishImageUploadedEvent(String userId, String imageId, String blobUrl) {
        // En un caso real, esto sería un DTO/Record estructurado
        ImageUploadedEvent event = new ImageUploadedEvent(userId, imageId, blobUrl);

        kafkaTemplate.send(TOPIC, userId, event);
    }

}
