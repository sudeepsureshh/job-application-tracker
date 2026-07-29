package com.outbox.document;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Thin by design: bind the request, call the service, map to a DTO.
 * No business logic and no try/catch — ApiExceptionHandler turns our
 * exceptions into status codes.
 *
 * These stay REST even once the Thymeleaf pages exist, because a file
 * download is inherently a raw HTTP response rather than a rendered page.
 */
@RestController
@RequestMapping("/api")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @GetMapping("/applications/{applicationId}/documents")
    List<DocumentResponse> list(@PathVariable Long applicationId) {
        return service.listFor(applicationId).stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @PostMapping(path = "/applications/{applicationId}/documents",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    DocumentResponse upload(@PathVariable Long applicationId,
                            @RequestParam DocType type,
                            @RequestPart("file") MultipartFile file) {
        return DocumentResponse.from(service.attach(applicationId, type, file));
    }

    @GetMapping("/documents/{id}")
    ResponseEntity<Resource> download(@PathVariable Long id) {
        Document document = service.require(id);
        Resource body = service.open(document);

        // inline, not attachment: PDFs open in the browser tab, which is
        // what you want when a recruiter rings and you need to see the
        // exact CV you sent them.
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(document.getOriginalFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(document.getMimeType()))
                .contentLength(document.getSizeBytes())
                .body(body);
    }

    @DeleteMapping("/documents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.remove(service.require(id));
    }
}
