package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.CreateNoticeCommand;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Notice;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateNoticeImplTest {

    @Mock
    private NoticeRepositoryPort noticeRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private CreateNoticeImpl useCase;

    @Test
    @DisplayName("Should create notice successfully when all data is valid")
    void shouldCreateNoticeSuccessfully() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String title = "Youth Service";
        String content = "Saturday at 7 PM";
        boolean isHighlighted = true;
        String fileName = "banner.jpg";
        String contentType = "image/jpeg";
        InputStream inputStream = new ByteArrayInputStream("image_content".getBytes());
        String expectedFileKey = "notices/generated-key.jpg";

        CreateNoticeCommand command = new CreateNoticeCommand(
                title,
                content,
                isHighlighted,
                userId,
                inputStream,
                contentType,
                fileName
        );

        User user = new User();
        user.setId(userId);

        Notice savedNotice = new Notice();
        savedNotice.setId(UUID.randomUUID());
        savedNotice.setTitle(title);
        savedNotice.setImageKey(expectedFileKey);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));

        // Agora os mocks esperam os valores lógicos corretos:
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("notices", fileName, contentType))
                .thenReturn(expectedFileKey);

        when(noticeRepositoryPort.save(any(Notice.class))).thenReturn(savedNotice);

        // ACT
        Notice result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(savedNotice.getId(), result.getId());
        assertEquals(expectedFileKey, result.getImageKey());

        verify(userRepositoryPort, times(1)).findById(userId);
        verify(fileStorageUtil, times(1)).isAllowedImage(fileName, contentType);
        verify(noticeRepositoryPort, times(1)).save(any(Notice.class));
        verify(fileStoragePort, times(1)).upload(expectedFileKey, inputStream, contentType);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user does not exist")
    void shouldThrowResourceNotFoundExceptionWhenUserNotFound() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        CreateNoticeCommand command = new CreateNoticeCommand(
                "Title",
                "Content",
                false,
                userId,
                new ByteArrayInputStream(new byte[0]),
                "image/jpeg",
                "img.jpg"
        );

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(userRepositoryPort, times(1)).findById(userId);
        verifyNoInteractions(fileStorageUtil);
        verifyNoInteractions(noticeRepositoryPort);
        verifyNoInteractions(fileStoragePort);
    }

    @Test
    @DisplayName("Should throw InvalidImageException when file type is not allowed")
    void shouldThrowInvalidImageExceptionWhenImageIsNotAllowed() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String fileName = "script.sh";
        String contentType = "application/x-sh";

        CreateNoticeCommand command = new CreateNoticeCommand(
                "Title",
                "Content",
                false,
                userId,
                new ByteArrayInputStream(new byte[0]),
                contentType,
                fileName
        );

        User user = new User();
        user.setId(userId);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(userRepositoryPort, times(1)).findById(userId);
        verify(fileStorageUtil, times(1)).isAllowedImage(fileName, contentType);
        verify(noticeRepositoryPort, never()).save(any());
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should COMPENSATE by deleting file when DB save fails")
    void shouldCompensateWhenDbFails() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        CreateNoticeCommand command = createValidCommand(userId);
        String expectedFileKey = "notices/key.jpg";

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(new User()));
        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(any(), any(), any())).thenReturn(expectedFileKey);

        // Simulate DB Failure
        doThrow(new RuntimeException("DB Constraint Violation"))
                .when(noticeRepositoryPort).save(any(Notice.class));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        // Verify Compensation
        verify(fileStoragePort).upload(eq(expectedFileKey), any(), any()); // Uploaded...
        verify(fileStorageUtil).deleteSilently(fileStoragePort, expectedFileKey); // ...then Deleted!
    }

    @Test
    @DisplayName("Should validate image before upload")
    void shouldThrowInvalidImageException() {
        UUID userId = UUID.randomUUID();
        CreateNoticeCommand command = createValidCommand(userId);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(new User()));
        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(false);

        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    // Helper
    private CreateNoticeCommand createValidCommand(UUID userId) {
        return new CreateNoticeCommand(
                "Title", "Content", true, userId,
                new ByteArrayInputStream(new byte[0]), "image/jpeg", "img.jpg"
        );
    }
}