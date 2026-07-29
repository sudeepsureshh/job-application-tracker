package com.outbox.document;

import com.outbox.common.StorageException;
import com.outbox.config.StorageProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Component
public class LocalDiskDocumentStore implements DocumentStore {

    private static final Logger log = LoggerFactory.getLogger(LocalDiskDocumentStore.class);

    private final Path root;

    public LocalDiskDocumentStore(StorageProperties props) {
        this.root = Paths.get(props.root()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new StorageException("Cannot create storage root at " + root, e);
        }
        log.info("Document storage root: {}", root);
    }

    @Override
    public StoredFile put(Long applicationId, MultipartFile file) {
        String key = "applications/%d/%s%s".formatted(
                applicationId, UUID.randomUUID(), extensionOf(file.getOriginalFilename()));
        Path target = resolve(key);

        try {
            Files.createDirectories(target.getParent());

            // Hash and write in a single pass. Reading the file twice
            // would work but doubles the I/O for no reason.
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = file.getInputStream();
                 DigestInputStream hashing = new DigestInputStream(in, digest);
                 OutputStream out = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW)) {
                hashing.transferTo(out);
            }

            return new StoredFile(key, HexFormat.of().formatHex(digest.digest()), Files.size(target));

        } catch (IOException | NoSuchAlgorithmException e) {
            // Never leave a half-written file behind.
            try { Files.deleteIfExists(target); } catch (IOException ignored) { }
            throw new StorageException("Failed to write " + key, e);
        }
    }

    @Override
    public Resource get(String storageKey) {
        Path path = resolve(storageKey);
        if (!Files.isReadable(path)) {
            throw new StorageException("File missing on disk: " + storageKey);
        }
        return new FileSystemResource(path);
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(resolve(storageKey));
        } catch (IOException e) {
            // Worth logging but never worth failing a request over —
            // an orphaned file is harmless and can be swept later.
            log.warn("Could not delete {}", storageKey, e);
        }
    }

    /**
     * Resolves a key under the root and refuses anything that escapes it.
     * Without this check a key of "../../etc/passwd" would read or write
     * outside the storage directory — the classic path traversal bug.
     */
    private Path resolve(String storageKey) {
        Path path = root.resolve(storageKey).normalize();
        if (!path.startsWith(root)) {
            throw new StorageException("Rejected storage key outside root: " + storageKey);
        }
        return path;
    }

    private String extensionOf(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) return "";
        String ext = filename.substring(dot).toLowerCase(Locale.ROOT);
        return ext.matches("\\.[a-z0-9]{1,6}") ? ext : "";
    }
}
