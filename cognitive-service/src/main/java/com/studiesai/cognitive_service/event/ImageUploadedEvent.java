package com.studiesai.cognitive_service.event;

public record ImageUploadedEvent(String userId,
                                 String imageId,
                                 String blobUrl) {
}
