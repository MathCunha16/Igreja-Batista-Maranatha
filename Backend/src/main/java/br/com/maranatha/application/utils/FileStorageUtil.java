package br.com.maranatha.application.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FileStorageUtil {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(
            Arrays.asList(".png", ".jpg", ".jpeg")
    );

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

            }
        }
        // Format: folder/random-uuid.extension
        // Example result: "notices/550e8400-e29b-41d4-a716-446655440000.jpg"
        return String.format("%s/%s%s", folder, UUID.randomUUID(), extension);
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
            contentTypeValid = ct.equals("image/png") || ct.contains("jpeg") || ct.contains("jpg");
        }

        return extensionValid && contentTypeValid;
    }

}