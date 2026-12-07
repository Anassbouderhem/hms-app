package com.hospital.document.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;

@Component
@ConditionalOnProperty(name = "app.storage.oci.enabled", havingValue = "true")
public class OciObjectStorage implements DocumentStorage {
    private final S3Client client;
    private final String bucket;

    public OciObjectStorage(S3Client client, @Value("${app.storage.oci.bucket}") String bucket) {
        this.client = client;
        this.bucket = bucket;
    }

    @Override
    public void put(String objectName, InputStream content, long size, String contentType) {
        client.putObject(PutObjectRequest.builder()
                        .bucket(bucket).key(objectName)
                        .contentType(contentType).contentLength(size).build(),
                RequestBody.fromInputStream(content, size));
    }

    @Override
    public InputStream get(String objectName) {
        return client.getObject(GetObjectRequest.builder().bucket(bucket).key(objectName).build());
    }

    @Override
    public void delete(String objectName) {
        client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(objectName).build());
    }
}
