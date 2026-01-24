package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UploadUserPhotoUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.UUID;

@Transactional
public class UploadUserPhotoImpl implements UploadUserPhotoUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final FileStoragePort fileStoragePort;

    private static final Logger logger = LoggerFactory.getLogger(UploadUserPhotoImpl.class);

    public UploadUserPhotoImpl(UserRepositoryPort userRepositoryPort, FileStoragePort fileStoragePort) {
        this.userRepositoryPort = userRepositoryPort;
        this.fileStoragePort = fileStoragePort;
    }

    @Override
    public String execute(UUID userId, InputStream photoInputStream, String contentType, String originalFileName) {
        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        String oldFileKey = user.getProfileImageKey();

        // Generates new key (e.g. users/uuid/random.jpg)
        String newFileKey = generateUniqueFileKey(userId, originalFileName, contentType);

        fileStoragePort.upload(newFileKey, photoInputStream, contentType);

        user.setProfileImageKey(newFileKey);
        userRepositoryPort.save(user);

        deleteOldPhotoSilently(oldFileKey);

        return newFileKey;
    }

    private String generateUniqueFileKey(UUID userId, String originalName, String contentType) {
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

    private void deleteOldPhotoSilently(String fileKey) {
        if (fileKey == null || fileKey.isBlank()) return;

        try {
            // Simple delete because now we store the key directly
            fileStoragePort.delete(fileKey);
        } catch (Exception e) {
            logger.error("Error deleting old photo {}", fileKey, e);
        }
    }
}