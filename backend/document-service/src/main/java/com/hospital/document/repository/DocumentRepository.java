package com.hospital.document.repository;

import com.hospital.document.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByPatientIdOrderByUploadedAtDesc(Long patientId);
}
