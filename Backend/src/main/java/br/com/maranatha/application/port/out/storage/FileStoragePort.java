package br.com.maranatha.application.port.out.storage;

import java.io.InputStream;

public interface FileStoragePort {

    void upload(String key, InputStream content, String contentType);

    void delete(String fileName);
}
