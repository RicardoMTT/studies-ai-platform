package com.studiesai.cognitive_service.event;

import java.time.Instant;

public record ProcessingFailedEvent(
        String imageId,
        String userId,
        String blobUrl,
        String errorMessage,
        String errorType,    // "OPENAI_ERROR", "DOWNLOAD_ERROR", "PARSE_ERROR"
        int attemptNumber,
        Instant failedAt// Guarda el momento en que falló
) {
}
