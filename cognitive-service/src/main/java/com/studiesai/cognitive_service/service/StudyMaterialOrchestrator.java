package com.studiesai.cognitive_service.service;

import com.studiesai.cognitive_service.dto.StudyMaterial;
import com.studiesai.cognitive_service.event.ImageUploadedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudyMaterialOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(StudyMaterialOrchestrator.class);

    private final OpenAiService  aiService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Inyectamos el servicio de IA y el publicador de Kafka
    public StudyMaterialOrchestrator(OpenAiService aiService, KafkaTemplate<String, Object> kafkaTemplate) {
        this.aiService = aiService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "note.image.uploaded", groupId = "cognitive-group-1")
    public void consumeImageUploadedEvent(ImageUploadedEvent event) {
        log.info("¡Evento recibido! Iniciando procesamiento para el usuario: {}", event.userId());
        log.info("ID de Imagen a procesar: {}", event.imageId());


        // 1. Llamamos al método correcto del servicio (descarga y analiza)
        StudyMaterial material = aiService.analyzeNote(event.imageId(), event.blobUrl());

        StudyMaterial materialWithUser = new StudyMaterial(
                event.userId(),        // ← inyectar aquí
                material.imageId(),
                material.flashcards(),
                material.quiz(),
                material.funFact()
        );

        // 2. Publicamos el resultado al siguiente tópico (usando el userId como llave)
        kafkaTemplate.send("study.material.generated", event.userId(), materialWithUser);

        log.info("Material didáctico generado y publicado con éxito para la imagen: {}", event.imageId());

        // Si surge un error, el errorHandler del KafkaListenerContainerFactory se encarga de manejarlo con reintentos y la DLQ

    }

}
