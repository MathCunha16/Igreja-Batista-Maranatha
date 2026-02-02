package br.com.maranatha.application.utils;

import java.util.UUID;

public class FileStorageUtil {

    public String generateUniqueFileKey(String folder, String originalName, String contentType) {
        String extension = "";

        // 1. Try to extract the extension from the original filename
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        // 2. Fallback: try to guess extension from content-type if name is missing or has no extension
        else if (contentType != null) {
            if (contentType.equals("image/png")) extension = ".png";
            else if (contentType.contains("jpeg") || contentType.contains("jpg")) extension = ".jpg";
        }

        // Format: folder/random-uuid.extension
        // Example result: "notices/550e8400-e29b-41d4-a716-446655440000.jpg"
        return String.format("%s/%s%s", folder, UUID.randomUUID(), extension);
    }
}