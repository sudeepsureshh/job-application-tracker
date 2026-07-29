package com.outbox.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Binds the {@code outbox.storage.*} block in application.yml.
 *
 * A record works here because config is read-only after startup.
 * Keeping these values in one typed object (rather than scattering
 * {@code @Value} annotations around) means a typo in the YAML fails
 * at boot instead of at 2am when someone uploads a file.
 */
@ConfigurationProperties(prefix = "outbox.storage")
public record StorageProperties(
        String root,
        long maxFileSizeBytes,
        List<String> allowedMimeTypes
) {}
