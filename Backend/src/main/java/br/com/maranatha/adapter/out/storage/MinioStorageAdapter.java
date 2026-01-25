package br.com.maranatha.adapter.out.storage;

import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class MinioStorageAdapter implements FileStoragePort {

    private static final Logger logger = LoggerFactory.getLogger(MinioStorageAdapter.class);

    private final MinioClient minioClient;
    private final StorageProperties storageProperties;

    public MinioStorageAdapter(MinioClient minioClient, StorageProperties storageProperties) {
        this.minioClient = minioClient;
        this.storageProperties = storageProperties;
    }

    @Override
    public void upload(String fileName, InputStream content, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(storageProperties.getBucketName())
                            .object(fileName)
                            .stream(content, -1, 10485760)
                            .contentType(contentType)
                            .build()
            );

            logger.info("File {} uploaded successfully", fileName);

        } catch (Exception e) {
            logger.error("Error uploading file {}", fileName);
            throw new FileUploadException("An error occurred trying to upload the file", e);
        }
    }

    @Override
    public void delete(String fileName) {
        try{
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(storageProperties.getBucketName())
                            .object(fileName)
                            .build()
            );

            logger.info("File {} deleted successfully", fileName);
        } catch (Exception e) {
            logger.warn("Failed to delete file {}: {}", fileName, e.getMessage());
        }

    }

}
