package com.hospital.document.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
@ConditionalOnProperty(name = "app.storage.oci.enabled", havingValue = "false", matchIfMissing = true)
public class LocalDocumentStorage implements DocumentStorage {
    private final Path root;

    public LocalDocumentStorage(@Value("${app.storage.local-root:./data/documents}") String root) {
        this.root = Path.of(root);
    }

    @Override
    public void put(String objectName, InputStream content, long size, String contentType) throws IOException {
        Path target = root.resolve(objectName).normalize();
        if (!target.startsWith(root.normalize())) throw new IOException("Invalid object name");
        Files.createDirectories(target.getParent());
        Files.copy(content, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    @Override public InputStream get(String objectName) throws IOException { return Files.newInputStream(root.resolve(objectName)); }
    @Override public void delete(String objectName) { try { Files.deleteIfExists(root.resolve(objectName)); } catch (IOException ignored) { } }
}
