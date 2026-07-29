package com.outbox.document;

/**
 * What a DocumentStore hands back after taking custody of some bytes.
 * Deliberately says nothing about disks or buckets — that is the whole
 * point of the abstraction.
 */
public record StoredFile(String storageKey, String sha256, long sizeBytes) { }
