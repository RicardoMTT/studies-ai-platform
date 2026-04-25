package com.studiesai.ingestion_service.service;

import com.studiesai.ingestion_service.event.NoteEventPublisher;
import com.studiesai.ingestion_service.repository.StorageRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
public class NoteIngestionService {

    private final StorageRepository storageRepository;
    private final NoteEventPublisher eventPublisher;

    public NoteIngestionService(StorageRepository storageRepository, NoteEventPublisher eventPublisher) {
        this.storageRepository = storageRepository;
        this.eventPublisher = eventPublisher;
    }

    public String processAndDispatch(String userId, MultipartFile file) {
        String imageId = UUID.randomUUID().toString();

        // 1. Guardar en el Blob Storage
        String blobUrl = storageRepository.uploadImage(imageId, file);

        // 2. Publicar evento en Kafka para que el Cognitive Service comience
        eventPublisher.publishImageUploadedEvent(userId, imageId, blobUrl);
        return imageId;
    }
}
