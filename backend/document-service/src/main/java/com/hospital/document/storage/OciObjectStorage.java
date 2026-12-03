package com.hospital.document.storage;

import com.oracle.bmc.objectstorage.ObjectStorageClient;
import com.oracle.bmc.objectstorage.requests.DeleteObjectRequest;
import com.oracle.bmc.objectstorage.requests.GetObjectRequest;
import com.oracle.bmc.objectstorage.requests.PutObjectRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
@ConditionalOnProperty(name = "app.storage.oci.enabled", havingValue = "true")
public class OciObjectStorage implements DocumentStorage {
    private final ObjectStorageClient client;
    private final String namespace;
    private final String bucket;

    public OciObjectStorage(ObjectStorageClient client,
                            @Value("${app.storage.oci.namespace}") String namespace,
                            @Value("${app.storage.oci.bucket}") String bucket) {
        this.client = client;
        this.namespace = namespace;
        this.bucket = bucket;
    }

    @Override
    public void put(String objectName, InputStream content, long size, String contentType) {
        client.putObject(PutObjectRequest.builder()
                .namespaceName(namespace).bucketName(bucket).objectName(objectName)
                .contentLength(size).contentType(contentType).putObjectBody(content).build());
    }

    @Override
    public InputStream get(String objectName) {
        return client.getObject(GetObjectRequest.builder()
                .namespaceName(namespace).bucketName(bucket).objectName(objectName).build()).getInputStream();
    }

    @Override
    public void delete(String objectName) {
        client.deleteObject(DeleteObjectRequest.builder()
                .namespaceName(namespace).bucketName(bucket).objectName(objectName).build());
    }
}
