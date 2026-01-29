package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UploadUserPhotoUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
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
    private final FileStorageUtil fileStorageUtil;

    public UploadUserPhotoImpl(UserRepositoryPort userRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.userRepositoryPort = userRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public String execute(UUID userId, InputStream photoInputStream, String contentType, String originalFileName) {
        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        String oldFileKey = user.getProfileImageKey();

        // Generates new key (e.g. users/uuid/random.jpg)
        String newFileKey = fileStorageUtil.generateUniqueFileKey(userId, originalFileName, contentType);

        fileStoragePort.upload(newFileKey, photoInputStream, contentType);

        user.setProfileImageKey(newFileKey);
        userRepositoryPort.save(user);

        deleteOldPhotoSilently(oldFileKey);

        return newFileKey;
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