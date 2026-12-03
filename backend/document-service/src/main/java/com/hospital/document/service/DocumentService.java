package com.hospital.document.service;

import com.hospital.document.dto.DocumentResponse;
import com.hospital.document.entity.Document;
import com.hospital.document.repository.DocumentRepository;
import com.hospital.document.storage.DocumentStorage;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {
    private static final long MAX_SIZE = 25 * 1024 * 1024;
    private final DocumentRepository repository;
    private final DocumentStorage storage;

    public DocumentService(DocumentRepository repository, DocumentStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    public DocumentResponse upload(Long patientId, MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("File cannot be empty");
        if (file.getSize() > MAX_SIZE) throw new IllegalArgumentException("Maximum file size is 25 MB");
        String original = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename();
        String objectName = patientId + "/" + UUID.randomUUID() + "-" + sanitize(original);
        storage.put(objectName, file.getInputStream(), file.getSize(), file.getContentType());
        return toResponse(repository.save(Document.builder().patientId(patientId).originalFilename(original)
                .objectName(objectName).contentType(file.getContentType()).size(file.getSize())
                .uploadedAt(Instant.now()).build()));
    }

    public List<DocumentResponse> byPatient(Long patientId) { return repository.findByPatientIdOrderByUploadedAtDesc(patientId).stream().map(this::toResponse).toList(); }
    public Document get(Long id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found")); }
    public void delete(Long id) { Document document = get(id); storage.delete(document.getObjectName()); repository.delete(document); }
    public InputStreamWithName download(Long id) throws IOException { Document d = get(id); return new InputStreamWithName(d.getOriginalFilename(), d.getContentType(), storage.get(d.getObjectName())); }

    private String sanitize(String value) { return value.replaceAll("[^a-zA-Z0-9._-]", "_"); }
    private DocumentResponse toResponse(Document d) { return DocumentResponse.builder().id(d.getId()).patientId(d.getPatientId()).originalFilename(d.getOriginalFilename()).contentType(d.getContentType()).size(d.getSize()).uploadedAt(d.getUploadedAt()).build(); }
    public record InputStreamWithName(String name, String contentType, java.io.InputStream stream) { }
}
