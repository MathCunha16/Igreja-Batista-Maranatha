package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UploadUserPhotoCommand;
import br.com.maranatha.application.port.in.user.UploadUserPhotoResult;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UploadUserPhotoImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    private final String defaultProfileImageKey = "defaults/user-avatar.png";

    private UploadUserPhotoImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new UploadUserPhotoImpl(userRepositoryPort, fileStoragePort, fileStorageUtil, defaultProfileImageKey);
    }

    @Test
    @DisplayName("Should upload a photo successfully when user has no previous photo")
    void shouldUploadPhotoSuccessfully_FirstTime() {
        UUID userID = UUID.randomUUID();
        String contentType = "image/jpeg";
        String originalName = "photo.jpg";
        String expectedKey = "users/" + userID + "/generated-file.jpg";
        MockMultipartFile file = new MockMultipartFile("file", originalName, contentType, "image_content".getBytes());

        User user = new User();
        user.setId(userID);
        user.setProfileImageKey(null);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage(originalName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq(originalName), eq(contentType)))
                .thenReturn(expectedKey);

        UploadUserPhotoResult result = useCase.execute(new UploadUserPhotoCommand(userID, file));

        assertNotNull(result);
        assertEquals(expectedKey, result.photoUrl());
        assertEquals(expectedKey, user.getProfileImageKey());

        verify(fileStoragePort).upload(eq(expectedKey), any(), eq(contentType));
        verify(userRepositoryPort).save(user);
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
    }

    @Test
    @DisplayName("Should delete old photo and upload new one when user already has a photo")
    void shouldDeleteOldAndUploadNewPhoto() {
        UUID userID = UUID.randomUUID();
        String oldKey = "users/" + userID + "/old_photo.jpg";
        String newKey = "users/" + userID + "/new_photo.jpg";
        MockMultipartFile file = new MockMultipartFile("file", "new_photo.jpg", "image/jpeg", "image_content".getBytes());

        User user = new User();
        user.setId(userID);
        user.setProfileImageKey(oldKey);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage("new_photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("new_photo.jpg"), eq("image/jpeg")))
                .thenReturn(newKey);

        UploadUserPhotoResult result = useCase.execute(new UploadUserPhotoCommand(userID, file));

        assertNotNull(result);
        assertEquals(newKey, result.photoUrl());
        assertEquals(newKey, user.getProfileImageKey());

        verify(fileStorageUtil).deleteSilently(fileStoragePort, oldKey);
        verify(fileStoragePort).upload(eq(newKey), any(), eq("image/jpeg"));
        verify(userRepositoryPort).save(user);
    }

    @Test
    @DisplayName("Should COMPENSATE (delete new file) when database save fails")
    void shouldCompensateDeleteNewFileWhenDbFails() {
        UUID userID = UUID.randomUUID();
        String newKey = "users/new.jpg";
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "content".getBytes());

        User user = new User();
        user.setId(userID);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), anyString(), anyString()))
                .thenReturn(newKey);
        doThrow(new RuntimeException("DB Connection Error")).when(userRepositoryPort).save(user);

        UploadUserPhotoCommand command = new UploadUserPhotoCommand(userID, file);

        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        verify(fileStoragePort).upload(eq(newKey), any(), any());
        verify(fileStorageUtil).deleteSilently(fileStoragePort, newKey);
    }

    @Test
    @DisplayName("Should throw exception when user is not found")
    void shouldThrowExceptionWhenUserNotFound() {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "photo".getBytes());

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        UploadUserPhotoCommand command = new UploadUserPhotoCommand(userId, file);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verifyNoInteractions(fileStoragePort);
        verify(userRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should continue execution via safe delegation to Util")
    void shouldContinueLogicWhenDeleteFails() {
        UUID userId = UUID.randomUUID();
        String oldKey = "users/old_photo.jpg";
        String newKey = "users/" + userId + "/new_photo.jpg";
        MockMultipartFile file = new MockMultipartFile("file", "new_photo.jpg", "image/jpeg", "photo".getBytes());

        User user = new User();
        user.setId(userId);
        user.setProfileImageKey(oldKey);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage("new_photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("new_photo.jpg"), eq("image/jpeg")))
                .thenReturn(newKey);

        UploadUserPhotoResult result = useCase.execute(new UploadUserPhotoCommand(userId, file));

        assertNotNull(result);
        assertEquals(newKey, result.photoUrl());

        verify(fileStorageUtil).deleteSilently(fileStoragePort, oldKey);
        verify(fileStoragePort).upload(eq(newKey), any(), eq("image/jpeg"));
        verify(userRepositoryPort).save(user);
    }

    @Test
    @DisplayName("Should throw exception when file is empty")
    void shouldThrowExceptionWhenFileIsEmpty() {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[0]);
        UploadUserPhotoCommand command = new UploadUserPhotoCommand(userId, file);

        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verifyNoInteractions(userRepositoryPort, fileStoragePort, fileStorageUtil);
    }

    @Test
    @DisplayName("Should throw exception when file type is invalid")
    void shouldThrowExceptionWhenFileTypeIsInvalid() {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile("file", "photo.txt", "text/plain", "content".getBytes());

        when(fileStorageUtil.isAllowedImage("photo.txt", "text/plain")).thenReturn(false);
        UploadUserPhotoCommand command = new UploadUserPhotoCommand(userId, file);

        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verifyNoInteractions(userRepositoryPort, fileStoragePort);
    }

    @Test
    @DisplayName("Should return silently when old file key is blank")
    void shouldReturnSilentlyWhenFileKeyIsBlank() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setProfileImageKey("   ");
        String expectedKey = "users/" + userId + "/photo.jpg";
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "photo".getBytes());

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("photo.jpg"), eq("image/jpeg")))
                .thenReturn(expectedKey);

        UploadUserPhotoResult result = useCase.execute(new UploadUserPhotoCommand(userId, file));

        assertEquals(expectedKey, result.photoUrl());
        verify(fileStorageUtil).deleteSilently(fileStoragePort, "   ");
    }

    @Test
    @DisplayName("Should not delete old photo when user old photo is the default avatar")
    void shouldNotDeleteOldPhotoWhenItIsDefaultAvatar() {
        UUID userID = UUID.randomUUID();
        String newKey = "users/" + userID + "/new_photo.jpg";
        MockMultipartFile file = new MockMultipartFile("file", "new_photo.jpg", "image/jpeg", "image_content".getBytes());

        User user = new User();
        user.setId(userID);
        user.setProfileImageKey(defaultProfileImageKey);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage("new_photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("new_photo.jpg"), eq("image/jpeg")))
                .thenReturn(newKey);

        UploadUserPhotoResult result = useCase.execute(new UploadUserPhotoCommand(userID, file));

        assertNotNull(result);
        assertEquals(newKey, result.photoUrl());
        assertEquals(newKey, user.getProfileImageKey());

        verify(fileStorageUtil, never()).deleteSilently(any(), eq(defaultProfileImageKey));
        verify(fileStoragePort).upload(eq(newKey), any(), eq("image/jpeg"));
        verify(userRepositoryPort).save(user);
    }
}
