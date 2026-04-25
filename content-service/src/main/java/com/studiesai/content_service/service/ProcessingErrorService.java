package com.studiesai.content_service.service;

import com.studiesai.content_service.document.ProcessingFailedDocument;
import com.studiesai.content_service.repository.ProcessingErrorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProcessingErrorService {

    private static final Logger log = LoggerFactory.getLogger(ProcessingErrorService.class);
    private final ProcessingErrorRepository repository;

    public ProcessingErrorService(ProcessingErrorRepository repository) {
        this.repository = repository;
    }

    // Consume los mensajes que fallaron en cognitive-service
    // El mensaje en la DLQ es el ImageUploadedEvent original que falló
    @KafkaListener(
            topics = "note.processing.failed", groupId = "content-error-group", containerFactory = "errorKafkaListenerContainerFactory")
    public void consumeFailedEvent(Map<String, Object> rawEvent) {
        log.warn("Error recibido en DLQ: {}", rawEvent);

        String imageId = String.valueOf(rawEvent.getOrDefault("imageId", "unknown"));
        String userId  = String.valueOf(rawEvent.getOrDefault("userId", "unknown"));
        String blobUrl = String.valueOf(rawEvent.getOrDefault("blobUrl", ""));

        ProcessingFailedDocument doc = new ProcessingFailedDocument(
                imageId,
                userId,
                blobUrl,
                "Fallo en cognitive-service tras 3 reintentos"
        );

        repository.save(doc);
        log.warn("Error persistido en MongoDB para imageId: {}", imageId);
    }

    public List<ProcessingFailedDocument> getAllErrors() {
        return repository.findAll();
    }

    public List<ProcessingFailedDocument> getErrorsByUser(String userId) {
        return repository.findByUserId(userId);
    }
}
