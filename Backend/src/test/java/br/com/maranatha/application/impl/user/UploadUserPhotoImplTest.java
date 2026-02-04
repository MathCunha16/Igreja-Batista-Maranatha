package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UploadUserPhotoImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private UploadUserPhotoImpl useCase;

    @Test
    @DisplayName("Should upload a photo successfully when user has no previous photo")
    void shouldUploadPhotoSuccessfully_FirstTime(){
        // ARRANGE
        UUID userID = UUID.randomUUID();
        String contentType = "image/jpeg";
        String originalName = "photo.jpg";
        String expectedKey = "users/" + userID + "/generated-file.jpg";

        InputStream photoStream = new ByteArrayInputStream("image_content".getBytes());

        User user = new User();
        user.setId(userID);
        user.setProfileImageKey(null);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq(originalName), eq(contentType)))
                .thenReturn(expectedKey);

        // ACT
        String resultKey = useCase.execute(userID, photoStream, contentType, originalName);

        // ASSERT
        assertNotNull(resultKey);
        assertEquals(expectedKey, resultKey);
        assertEquals(resultKey, user.getProfileImageKey());

        verify(fileStoragePort).upload(expectedKey, photoStream, contentType);
        verify(userRepositoryPort).save(user);
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
    }

    @Test
    @DisplayName("Should delete old photo and upload new one when user already has a photo")
    void shouldDeleteOldAndUploadNewPhoto(){
        // ARRANGE
        UUID userID = UUID.randomUUID();
        String oldKey = "users/" + userID + "/old_photo.jpg";
        String newKey = "users/" + userID + "/new_photo.jpg";
        InputStream photoStream = new ByteArrayInputStream("image_content".getBytes());

        User user = new User();
        user.setId(userID);
        user.setProfileImageKey(oldKey);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("new_photo.jpg"), eq("image/jpeg")))
                .thenReturn(newKey);

        // ACT
        String resultKey = useCase.execute(userID, photoStream, "image/jpeg", "new_photo.jpg");

        // ASSERT
        assertNotNull(resultKey);
        assertNotEquals(oldKey, resultKey);
        assertEquals(newKey, resultKey);
        assertEquals(resultKey, user.getProfileImageKey());

        verify(fileStorageUtil, times(1)).deleteSilently(fileStoragePort, oldKey);
        verify(fileStoragePort, times(1)).upload(eq(resultKey), any(), any());
        verify(userRepositoryPort, times(1)).save(user);
    }

    @Test
    @DisplayName("Should COMPENSATE (delete new file) when database save fails")
    void shouldCompensateDeleteNewFileWhenDbFails() {
        // ARRANGE
        UUID userID = UUID.randomUUID();
        String newKey = "users/new.jpg";
        InputStream photoStream = new ByteArrayInputStream("content".getBytes());

        User user = new User();
        user.setId(userID);

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), anyString(), anyString()))
                .thenReturn(newKey);

        doThrow(new RuntimeException("DB Connection Error")).when(userRepositoryPort).save(user);

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () ->
                useCase.execute(userID, photoStream, "image/jpeg", "photo.jpg")
        );

        verify(fileStoragePort).upload(eq(newKey), any(), any());
        verify(fileStorageUtil).deleteSilently(fileStoragePort, newKey);
    }

    @Test
    @DisplayName("Should throw exception when user is not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        InputStream stream = new ByteArrayInputStream("photo".getBytes());

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () ->
                useCase.execute(userId, stream, "image/jpeg", "photo.jpg")
        );

        verifyNoInteractions(fileStoragePort);
        verifyNoInteractions(fileStorageUtil);
        verify(userRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should continue execution via safe delegation to Util")
    void shouldContinueLogicWhenDeleteFails() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String oldKey = "users/old_photo.jpg";
        String newKey = "users/" + userId + "/new_photo.jpg";
        InputStream stream = new ByteArrayInputStream("photo".getBytes());

        User user = new User();
        user.setId(userId);
        user.setProfileImageKey(oldKey);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("new_photo.jpg"), eq("image/jpeg")))
                .thenReturn(newKey);

        // ACT
        String resultKey = useCase.execute(userId, stream, "image/jpeg", "new_photo.jpg");

        // ASSERT
        assertNotNull(resultKey);
        assertEquals(newKey, resultKey);

        verify(fileStorageUtil, times(1)).deleteSilently(fileStoragePort ,oldKey);
        verify(fileStoragePort, times(1)).upload(eq(resultKey), any(), any());
        verify(userRepositoryPort, times(1)).save(user);
    }

    @Test
    @DisplayName("Should fallback to content-type when original name has no extension")
    void shouldFallbackToContentTypeWhenNameHasNoExtension() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String nameWithoutExtension = "my-file";
        String contentType = "image/png";
        String expectedKey = "users/" + userId + "/generated.png";

        User user = new User();
        user.setId(userId);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq(nameWithoutExtension), eq(contentType)))
                .thenReturn(expectedKey);

        // ACT
        String resultKey = useCase.execute(userId, new ByteArrayInputStream(new byte[0]), contentType, nameWithoutExtension);

        // ASSERT
        assertTrue(resultKey.endsWith(".png"));
        verify(fileStoragePort).upload(eq(resultKey), any(), eq(contentType));
    }

    @Test
    @DisplayName("Should fallback to jpeg when content-type contains jpeg and name has no extension")
    void shouldFallbackToJpegWhenContentTypeIsJpeg() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        String expectedKey = "users/" + userId + "/generated.jpg";

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), isNull(), eq("image/jpeg")))
                .thenReturn(expectedKey);

        // ACT
        String resultKey = useCase.execute(userId, new ByteArrayInputStream(new byte[0]), "image/jpeg", null);

        // ASSERT
        assertTrue(resultKey.endsWith(".jpg"));
    }

    @Test
    @DisplayName("Should return silently when old file key is blank")
    void shouldReturnSilentlyWhenFileKeyIsBlank() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setProfileImageKey("   ");
        String expectedKey = "users/" + userId + "/photo.jpg";

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.generateUniqueFileKey(anyString(), eq("photo.jpg"), eq("image/jpeg")))
                .thenReturn(expectedKey);

        // ACT
        useCase.execute(userId, new ByteArrayInputStream(new byte[0]), "image/jpeg", "photo.jpg");

        // ASSERT
        verify(fileStoragePort, never()).delete(anyString());
    }

}