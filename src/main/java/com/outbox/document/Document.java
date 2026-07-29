package com.outbox.document;

import com.outbox.application.JobApplication;
import jakarta.persistence.*;

import java.time.Instant;

/** Metadata only. The bytes live wherever the DocumentStore put them. */
@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @Enumerated(EnumType.STRING)
    @Column(name = "doc_type", nullable = false, length = 20)
    private DocType docType;

    @Column(length = 120)
    private String label;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "file_hash", length = 64)
    private String fileHash;

    @Column(name = "uploaded_at", insertable = false, updatable = false)
    private Instant uploadedAt;

    protected Document() { }

    public Document(JobApplication application, DocType docType,
                    String originalFilename, StoredFile stored, String mimeType) {
        this.application = application;
        this.docType = docType;
        this.originalFilename = originalFilename;
        this.storageKey = stored.storageKey();
        this.fileHash = stored.sha256();
        this.sizeBytes = stored.sizeBytes();
        this.mimeType = mimeType;
    }

    public Long getId() { return id; }
    public JobApplication getApplication() { return application; }
    public DocType getDocType() { return docType; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getOriginalFilename() { return originalFilename; }
    public String getStorageKey() { return storageKey; }
    public String getMimeType() { return mimeType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getFileHash() { return fileHash; }
    public Instant getUploadedAt() { return uploadedAt; }
}
