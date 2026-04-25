package com.studiesai.content_service.repository;

import com.studiesai.content_service.document.StudyMaterialDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface StudyMaterialRepository extends MongoRepository<StudyMaterialDocument, String> {

    // Todos los materiales de un usuario
    List<StudyMaterialDocument> findByUserId(String userId);

    // Un material específico por imageId
    Optional<StudyMaterialDocument> findByImageId(String imageId);

    // Verificar si ya fue procesada (evitar duplicados)
    boolean existsByImageId(String imageId);

}
