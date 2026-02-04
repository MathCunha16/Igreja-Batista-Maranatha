package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UploadUserPhotoUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.UUID;

public class UploadUserPhotoImpl implements UploadUserPhotoUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private static final Logger logger = LoggerFactory.getLogger(UploadUserPhotoImpl.class);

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

        String folderPath = "users/" + userId.toString();
        String newFileKey = fileStorageUtil.generateUniqueFileKey(folderPath, originalFileName, contentType);

        fileStoragePort.upload(newFileKey, photoInputStream, contentType);

        user.setProfileImageKey(newFileKey);

        try {
            userRepositoryPort.save(user);
        } catch (Exception dbException) {
            logger.error("Error updating user photo in DB. Compensating: deleting NEW file {}", newFileKey);
            fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            throw dbException;
        }

        if (oldFileKey != null && !oldFileKey.equals(newFileKey)) {
            fileStorageUtil.deleteSilently(fileStoragePort, oldFileKey);
        }

        return newFileKey;
    }
}