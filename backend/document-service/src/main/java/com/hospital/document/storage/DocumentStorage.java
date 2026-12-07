package com.hospital.document.storage;

import java.io.IOException;
import java.io.InputStream;

public interface DocumentStorage {
    void put(String objectName, InputStream content, long size, String contentType) throws IOException;
    InputStream get(String objectName) throws IOException;
    void delete(String objectName);
}
