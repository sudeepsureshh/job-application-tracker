package com.outbox.document;

import com.outbox.application.JobApplication;
import com.outbox.application.JobApplicationRepository;
import com.outbox.common.BadUploadException;
import com.outbox.common.NotFoundException;
import com.outbox.config.StorageProperties;
import com.outbox.user.CurrentUser;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

@Service
public class DocumentService {

    private static final byte[] PDF_MAGIC  = { 0x25, 0x50, 0x44, 0x46 };            // %PDF
    private static final byte[] ZIP_MAGIC  = { 0x50, 0x4B, 0x03, 0x04 };            // PK.. (docx is a zip)

    private final DocumentRepository documents;
    private final JobApplicationRepository applications;
    private final DocumentStore store;
    private final StorageProperties props;
    private final CurrentUser currentUser;

    public DocumentService(DocumentRepository documents,
                           JobApplicationRepository applications,
                           DocumentStore store,
                           StorageProperties props,
                           CurrentUser currentUser) {
        this.documents = documents;
        this.applications = applications;
        this.store = store;
        this.props = props;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<Document> listFor(Long applicationId) {
        return documents.findByApplicationIdOrderByDocTypeAsc(applicationId);
    }

    /**
     * The most security-critical method in the app. Without the owner check,
     * anyone logged in could walk /api/documents/1, /2, /3 and download other
     * people's CVs — which carry their home address and phone number.
     */
    @Transactional(readOnly = true)
    public Document require(Long documentId) {
        Document document = documents.findById(documentId)
                .orElseThrow(() -> new NotFoundException("No document with id " + documentId));

        Long owner = document.getApplication().getUser() == null
                ? null : document.getApplication().getUser().getId();

        if (owner == null || !owner.equals(currentUser.id())) {
            // Same message as genuinely-missing, on purpose.
            throw new NotFoundException("No document with id " + documentId);
        }
        return document;
    }

    @Transactional(readOnly = true)
    public Resource open(Document document) {
        return store.get(document.getStorageKey());
    }

    /**
     * Attaches a CV or cover letter to an application.
     *
     * Order matters here: the file is written to storage first, then the
     * row is inserted. An orphaned file is harmless and sweepable; an
     * orphaned row pointing at a file that does not exist breaks every
     * later download. The rollback hook below cleans up the file if the
     * surrounding transaction fails to commit.
     */
    @Transactional
    public Document attach(Long applicationId, DocType type, MultipartFile file) {
        JobApplication application = applications.findByIdForUser(applicationId, currentUser.id())
                .orElseThrow(() -> new NotFoundException("No application with id " + applicationId));

        validate(file);

        // Re-uploading a CV replaces the previous one rather than
        // tripping the partial unique index in the database.
        if (type.isSingleton()) {
            documents.findByApplicationIdAndDocType(applicationId, type)
                    .ifPresent(this::remove);
        }

        StoredFile stored = store.put(applicationId, file);
        deleteFileIfTransactionRollsBack(stored.storageKey());

        Document document = new Document(
                application, type, safeFilename(file.getOriginalFilename()),
                stored, file.getContentType());

        return documents.save(document);
    }

    @Transactional
    public void remove(Document document) {
        String key = document.getStorageKey();
        documents.delete(document);
        // Only unlink the bytes once the delete has actually committed.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                store.delete(key);
            }
        });
    }

    // ── validation ──────────────────────────────────────────

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadUploadException("No file was selected.");
        }
        if (file.getSize() > props.maxFileSizeBytes()) {
            throw new BadUploadException("That file is over the %d MB limit."
                    .formatted(props.maxFileSizeBytes() / (1024 * 1024)));
        }
        if (!props.allowedMimeTypes().contains(file.getContentType())) {
            throw new BadUploadException("Only PDF and DOCX files are accepted.");
        }
        // The declared content type comes from the browser and can be
        // anything at all, so check what the bytes actually start with.
        if (!hasExpectedMagicBytes(file)) {
            throw new BadUploadException("That file is not a real PDF or DOCX.");
        }
    }

    private boolean hasExpectedMagicBytes(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(4);
            return Arrays.equals(head, PDF_MAGIC) || Arrays.equals(head, ZIP_MAGIC);
        } catch (IOException e) {
            return false;
        }
    }

    /** Strips any path a browser may have included; we only keep it for display. */
    private String safeFilename(String original) {
        if (original == null || original.isBlank()) return "upload";
        String name = original.replaceAll(".*[/\\\\]", "").trim();
        return name.length() > 255 ? name.substring(name.length() - 255) : name;
    }

    private void deleteFileIfTransactionRollsBack(String storageKey) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    store.delete(storageKey);
                }
            }
        });
    }
}
