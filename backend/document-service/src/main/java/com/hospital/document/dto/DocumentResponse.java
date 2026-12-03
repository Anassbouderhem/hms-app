package com.hospital.document.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class DocumentResponse {
    Long id;
    Long patientId;
    String originalFilename;
    String contentType;
    long size;
    Instant uploadedAt;
}
