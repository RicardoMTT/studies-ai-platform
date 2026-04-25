package com.studiesai.content_service.service;

import com.studiesai.content_service.document.StudyMaterialDocument;
import com.studiesai.content_service.dto.StudyMaterialEvent;
import com.studiesai.content_service.repository.StudyMaterialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudyMaterialService {

    private static final Logger log = LoggerFactory.getLogger(StudyMaterialService.class);

    private final StudyMaterialRepository repository;

    public StudyMaterialService(StudyMaterialRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "study.material.generated", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(StudyMaterialEvent event) {
        log.info("Evento recibido — imageId: {} | userId: {}", event.imageId(), event.userId());

        // Idempotencia: si ya procesamos esta imagen, la ignoramos
        if (repository.existsByImageId(event.imageId())) {
            log.warn("ImageId {} ya existe en BD, ignorando duplicado.", event.imageId());
            return;
        }

        StudyMaterialDocument document = new StudyMaterialDocument(
                event.userId(),
                event.imageId(),
                event.flashcards(),
                event.quiz(),
                event.funFact()
        );

        repository.save(document);
        log.info("Material guardado en MongoDB con imageId: {}", event.imageId());
    }

    public List<StudyMaterialDocument> getByUserId(String userId) {
        return repository.findByUserId(userId);
    }

    public StudyMaterialDocument getByImageId(String imageId) {
        return repository.findByImageId(imageId)
                .orElseThrow(() -> new RuntimeException("Material no encontrado para imageId: " + imageId));
    }

}
