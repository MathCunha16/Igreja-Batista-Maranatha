package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UploadUserPhotoCommand;
import br.com.maranatha.application.port.in.user.UploadUserPhotoResult;
import br.com.maranatha.application.port.in.user.UploadUserPhotoUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class UploadUserPhotoImpl implements UploadUserPhotoUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;
    private final String defaultProfileImageKey;

    private static final Logger logger = LoggerFactory.getLogger(UploadUserPhotoImpl.class);

    public UploadUserPhotoImpl(UserRepositoryPort userRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil, String defaultProfileImageKey) {
        this.userRepositoryPort = userRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
        this.defaultProfileImageKey = defaultProfileImageKey;
    }

    @Override
    public UploadUserPhotoResult execute(UploadUserPhotoCommand command) {
        MultipartFile file = command.file();

        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("File cannot be empty");
        }

        if (file.getSize() > 5L * 1024L * 1024L) {
            throw new InvalidImageException("File size exceeds maximum allowed size of 5 MB");
        }

        if (!fileStorageUtil.isAllowedImage(file.getOriginalFilename(), file.getContentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        User user = userRepositoryPort.findById(command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", command.userId()));

        String oldFileKey = user.getProfileImageKey();
        String folderPath = "users/" + command.userId();
        String newFileKey = fileStorageUtil.generateUniqueFileKey(folderPath, file.getOriginalFilename(), file.getContentType());

        try {
            fileStoragePort.upload(newFileKey, file.getInputStream(), file.getContentType());
        } catch (IOException ex) {
            throw new InvalidImageException("Unable to read uploaded file.");
        }

        user.setProfileImageKey(newFileKey);

        try {
            userRepositoryPort.save(user);
        } catch (Exception dbException) {
            logger.error("Error updating user photo in DB. Compensating: deleting NEW file {}", newFileKey);
            fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            throw dbException;
        }

        if (oldFileKey != null && !oldFileKey.equals(newFileKey) && !oldFileKey.equals(defaultProfileImageKey)) {
            fileStorageUtil.deleteSilently(fileStoragePort, oldFileKey);
        }

        return new UploadUserPhotoResult(newFileKey);
    }
}