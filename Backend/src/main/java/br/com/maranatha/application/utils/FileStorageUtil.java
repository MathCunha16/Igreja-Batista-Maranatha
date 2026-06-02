package br.com.maranatha.application.utils;

import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FileStorageUtil {

    private final StorageProperties storageProperties;

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(
            Arrays.asList(".png", ".jpg", ".jpeg", ".webp")
    );

    private final Logger logger = LoggerFactory.getLogger(FileStorageUtil.class);

    public FileStorageUtil(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    public String generateUniqueFileKey(String folder, String originalName, String contentType) {
        String extension = "";

        // 1. Try to extract the extension from the original filename
        if (originalName != null && originalName.contains(".")) {
            String candidateExtension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            if (ALLOWED_IMAGE_EXTENSIONS.contains(candidateExtension)) {
                extension = candidateExtension;
            }
        }
        // 2. Fallback: try to guess extension from content-type if name is missing or has no extension
        if (extension.isEmpty() && contentType != null) {
            String normalizedContentType = contentType.toLowerCase();
            if (normalizedContentType.equals("image/png")) {
                extension = ".png";
            } else if (normalizedContentType.contains("jpeg") || normalizedContentType.contains("jpg")) {
                extension = ".jpg";
            } else if (normalizedContentType.equals("image/webp")) {
                extension = ".webp";
            }
        }
        // Format: folder/random-uuid.extension
        // Example result: "notices/550e8400-e29b-41d4-a716-446655440000.jpg"
        return String.format("%s/%s%s", folder, UUID.randomUUID(), extension);
    }

    public String buildPublicUrl(String fileKey) {
        if (fileKey == null || fileKey.isBlank()) return null;

        String endpoint = storageProperties.getPublicUrl();
        if (endpoint == null || endpoint.isBlank()) return null;

        while (endpoint.endsWith("/")) endpoint = endpoint.substring(0, endpoint.length() - 1);

        String bucket = storageProperties.getBucketName();

        if (endpoint.endsWith("/" + bucket)) {
            return String.format("%s/%s", endpoint, fileKey);
        }

        return String.format("%s/%s/%s", endpoint, bucket, fileKey);
    }


    public boolean isAllowedImage(String originalName, String contentType) {

        boolean extensionValid = false;
        boolean contentTypeValid = false;

        // 1. Validate extension
        if (originalName != null && originalName.contains(".")) {
            String candidate = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            extensionValid = ALLOWED_IMAGE_EXTENSIONS.contains(candidate);
        }

        // 2. Validate content-type
        if (contentType != null) {
            String ct = contentType.toLowerCase();
            contentTypeValid = ct.equals("image/png") || ct.equals("image/webp") || ct.contains("jpeg") || ct.contains("jpg");
        }

        // Allow files with no extension as long as they have a valid image content-type
        return (extensionValid || contentType != null) && contentTypeValid;
    }

    public String extractFileKeyFromUrl(String url) {
        if (url == null || url.isBlank()) return null;

        String endpoint = storageProperties.getPublicUrl();
        String bucket = storageProperties.getBucketName();

        // Remove the public URL prefix
        String stripped = url;
        if (endpoint != null && !endpoint.isBlank()) {
            String normalizedEndpoint = endpoint.endsWith("/") ? endpoint : endpoint + "/";
            if (stripped.startsWith(normalizedEndpoint)) {
                stripped = stripped.substring(normalizedEndpoint.length());
            }
        }

        // Remove bucket name prefix if present
        String bucketPrefix = bucket + "/";
        if (stripped.startsWith(bucketPrefix)) {
            stripped = stripped.substring(bucketPrefix.length());
        }

        return stripped;
    }


    public void deleteSilently(FileStoragePort storagePort, String fileKey) {
        if (fileKey == null || fileKey.isBlank()) return;

        try {
            storagePort.delete(fileKey);
        } catch (Exception e) {
            logger.warn("Could not delete file '{}'. Manual cleanup may be required.", fileKey, e);
        }
    }

}