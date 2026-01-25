package br.com.maranatha.infrastructure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;

class InfrastructureHealthIT extends BaseIntegrationTest{

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(InfrastructureHealthIT.class);

    @Test
    @DisplayName("Smoke Test: Check if Postgres and MinIO are up and Bucket is created")
    void shouldCheckIfInfrastructureIsRunning() throws IOException, InterruptedException {
        // Postgres
        assertTrue(postgres.isRunning(), "Postgres container should be running");
        logger.info("Postgres is UP! JDBC URL: {}", postgres.getJdbcUrl());

        // MinIO
        assertTrue(minio.isRunning(), "MinIO container should be running");
        logger.info("MinIO is UP! S3 URL: {}", minio.getS3URL());

        var result = minio.execInContainer("ls", "/data");
        String stdout = result.getStdout();

        assertTrue(stdout.contains("maranatha-storage"),
                "The bucket 'maranatha-storage' should exist inside /data volume");

        logger.info("Bucket 'maranatha-storage' confirmed created.");
    }
}
