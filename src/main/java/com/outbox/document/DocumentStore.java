package com.outbox.document;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Where the actual bytes live. One implementation today
 * (LocalDiskDocumentStore); swapping in S3 or MinIO later means writing
 * one new class and changing a config property. Nothing above this
 * interface knows or cares which is in use.
 */
public interface DocumentStore {

    StoredFile put(Long applicationId, MultipartFile file);

    Resource get(String storageKey);

    void delete(String storageKey);
}
