package com.studiesai.content_service.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "processing_errors")
public class ProcessingFailedDocument {

    @Id
    private String id;

    @Indexed
    private String imageId;

    @Indexed
    private String userId;

    private String blobUrl;
    private String errorMessage;
    private Instant failedAt;

    public ProcessingFailedDocument(String imageId, String userId,
                                    String blobUrl, String errorMessage) {
        this.imageId = imageId;
        this.userId = userId;
        this.blobUrl = blobUrl;
        this.errorMessage = errorMessage;
        this.failedAt = Instant.now();
    }

    public String getId()           { return id; }
    public String getImageId()      { return imageId; }
    public String getUserId()       { return userId; }
    public String getBlobUrl()      { return blobUrl; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getFailedAt()    { return failedAt; }

}
