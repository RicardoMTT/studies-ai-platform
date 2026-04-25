package com.studiesai.content_service.repository;

import com.studiesai.content_service.document.ProcessingFailedDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProcessingErrorRepository extends MongoRepository<ProcessingFailedDocument, String> {

    List<ProcessingFailedDocument> findByUserId(String userId);
}
