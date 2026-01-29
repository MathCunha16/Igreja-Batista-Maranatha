package br.com.maranatha.application.utils;

import java.util.UUID;

public class FileStorageUtil {
    public String generateUniqueFileKey(UUID userId, String originalName, String contentType) {
        String extension = "";

        // 1. Try to get an extension from a name
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        // 2. Fallback: try to guess from content-type if name is missing
        else if (contentType != null) {
            if (contentType.equals("image/png")) extension = ".png";
            else if (contentType.contains("jpeg") || contentType.contains("jpg")) extension = ".jpg";
        }

        return String.format("users/%s/%s%s", userId, UUID.randomUUID(), extension);
    }
}
