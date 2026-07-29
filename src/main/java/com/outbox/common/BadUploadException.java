package com.outbox.common;

/** The file the user chose is not acceptable — their problem, not the server's. */
public class BadUploadException extends RuntimeException {
    public BadUploadException(String message) {
        super(message);
    }
}
