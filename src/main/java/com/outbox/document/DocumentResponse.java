package com.outbox.document;

import java.time.Instant;

/**
 * What the API returns. A DTO rather than the entity because entities
 * leak: return Document directly and you expose storageKey (an internal
 * disk path) and trigger a lazy-load of the whole application graph
 * during JSON serialisation.
 */
public record DocumentResponse(
        Long id,
        Long applicationId,
        DocType docType,
        String filename,
        String mimeType,
        long sizeBytes,
        String sha256,
        Instant uploadedAt,
        String downloadUrl
) {
    static DocumentResponse from(Document d) {
        return new DocumentResponse(
                d.getId(),
                d.getApplication().getId(),
                d.getDocType(),
                d.getOriginalFilename(),
                d.getMimeType(),
                d.getSizeBytes(),
                d.getFileHash(),
                d.getUploadedAt(),
                "/api/documents/" + d.getId()
        );
    }
}
