package br.com.maranatha.infrastructure.persistence.storage;

import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class StorageSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(StorageSeeder.class);

    private final MinioClient minioClient;
    private final StorageProperties storageProperties;

    private static final String SOURCE_IMAGE_PATH = "assets/default-avatar.png";

    public StorageSeeder(MinioClient minioClient, StorageProperties storageProperties) {
        this.minioClient = minioClient;
        this.storageProperties = storageProperties;
    }

    @Override
    public void run(String... args) {
        try {
            String bucketName = storageProperties.getBucketName();
            String objectKey = storageProperties.getDefaultProfileImageKey();

            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());

            if (!found) {
                logger.info("Bucket '{}' not found. Creating...", bucketName);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }

<<<<<<< feature/cultos
            setPublicFolderPolicy(bucketName, "cultos");
=======
            setPublicFolderPolicy(bucketName);
>>>>>>> main

            if (!isObjectExist(bucketName, objectKey)) {
                uploadDefaultAvatar(bucketName, objectKey);
            } else {
                logger.debug("Standard Image already exists!");
            }

        } catch (Exception e) {
            logger.error("Error seeding MinIO storage", e);
        }
    }

    private void setPublicFolderPolicy(String bucketName, String folderName) {
        try {
            String policyJson = """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"AWS": ["*"]},
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/%s/*"]
                    }
                  ]
                }
                """.formatted(bucketName, folderName);

            minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder()
                            .bucket(bucketName)
                            .config(policyJson)
                            .build()
            );

            logger.info("Access Policy: Folder '{}' set as public in bucket: '{}'.", folderName, bucketName);

        } catch (Exception e) {
            logger.error("Error trying to apply public folder policy in folder: '{}'", folderName, e);
        }
    }

    private void uploadDefaultAvatar(String bucketName, String objectKey) {
        logger.info("Standard Image not found. Uploading...");
        ClassPathResource resource = new ClassPathResource(SOURCE_IMAGE_PATH);

        if (!resource.exists()) {
            logger.error("Fatal error: '{}' not found in src/main/resources!", SOURCE_IMAGE_PATH);
            return;
        }

        try (InputStream inputStream = resource.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectKey)
                            .stream(inputStream, resource.contentLength(), -1)
                            .contentType("image/png")
                            .build()
            );
            logger.info("Standard Image uploaded successfully!");
        } catch (Exception e) {
            logger.error("Failed to upload default avatar", e);
        }
    }

    private boolean isObjectExist(String bucket, String key) {
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(key).build());
            return true;
        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                return false;
            }
            throw new IllegalStateException("Error verifying object in MinIO", e);
        } catch (Exception e) {
            throw new IllegalStateException("Unknown error verifying object", e);
        }
    }
<<<<<<< feature/cultos
}
=======

    private void setPublicFolderPolicy(String bucketName) {
        try {
            String policyJson = String.format("""
                    {
                      "Version":"2012-10-17",
                      "Statement":[
                        {
                          "Effect":"Allow",
                          "Principal":{"AWS":["*"]},
                          "Action":["s3:GetObject"],
                          "Resource":[
                            "arn:aws:s3:::%s/cultos/*",
                            "arn:aws:s3:::%s/users/*",
                            "arn:aws:s3:::%s/notices/*",
                            "arn:aws:s3:::%s/ministries/*",
                            "arn:aws:s3:::%s/defaults/*"
                          ]
                        }
                      ]
                    }
                    """, bucketName, bucketName, bucketName, bucketName, bucketName);

            minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder()
                            .bucket(bucketName)
                            .config(policyJson)
                            .build()
            );
        } catch (Exception e) {
            logger.error("Error applying public folder policy", e);
        }
    }
}
>>>>>>> main
