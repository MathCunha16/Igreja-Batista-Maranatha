package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.UpdateNoticeCommand;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Notice;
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
class UpdateNoticeImplTest {

    @Mock
    private NoticeRepositoryPort noticeRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private UpdateNoticeImpl useCase;

    @Test
    @DisplayName("Should update notice fields without changing image successfully")
    void shouldUpdateNoticeFieldsWithoutImage() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        String newTitle = "Updated Title";
        String newContent = "Updated Content";
        boolean newHighlight = false;

        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId,
                newTitle,
                newContent,
                newHighlight,
                null, // No new photo
                null,
                null
        );

        Notice existingNotice = new Notice();
        existingNotice.setId(noticeId);
        existingNotice.setTitle("Old Title");
        existingNotice.setContent("Old Content");
        existingNotice.setIsHighlighted(true);
        existingNotice.setImageKey("old-key.jpg");

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(existingNotice));
        when(noticeRepositoryPort.save(any(Notice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Notice result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(newTitle, result.getTitle());
        assertEquals(newContent, result.getContent());
        assertEquals(newHighlight, result.getIsHighlighted());
        assertEquals("old-key.jpg", result.getImageKey()); // Image key should remain the same

        verify(noticeRepositoryPort, times(1)).save(existingNotice);
        verifyNoInteractions(fileStorageUtil);
        verifyNoInteractions(fileStoragePort);
    }

    @Test
    @DisplayName("Should update notice and replace image successfully (Upload First -> Save -> Clean Old)")
    void shouldUpdateNoticeAndReplaceImage() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        String fileName = "new-banner.jpg";
        String contentType = "image/jpeg";
        InputStream inputStream = new ByteArrayInputStream("image_content".getBytes());
        String oldImageKey = "notices/old-banner.jpg";
        String newImageKey = "notices/generated-new-key.jpg";

        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId,
                "Title",
                "Content",
                true,
                inputStream,
                contentType,
                fileName
        );

        Notice existingNotice = new Notice();
        existingNotice.setId(noticeId);
        existingNotice.setImageKey(oldImageKey);

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(existingNotice));
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("notices", fileName, contentType))
                .thenReturn(newImageKey);
        when(noticeRepositoryPort.save(any(Notice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Notice result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(newImageKey, result.getImageKey());

        verify(fileStoragePort).upload(newImageKey, inputStream, contentType);
        verify(noticeRepositoryPort).save(existingNotice);
        verify(fileStorageUtil).deleteSilently(fileStoragePort, oldImageKey);
    }

    @Test
    @DisplayName("Should COMPENSATE by deleting new uploaded file when DB save fails")
    void shouldCompensateByDeletingNewFileWhenDbSaveFails() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        String newImageKey = "notices/new.jpg";
        InputStream inputStream = new ByteArrayInputStream("content".getBytes());

        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId, "T", "C", true, inputStream, "image/jpeg", "img.jpg"
        );

        Notice existingNotice = new Notice();
        existingNotice.setId(noticeId);
        existingNotice.setImageKey("notices/old.jpg");

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(existingNotice));
        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(any(), any(), any())).thenReturn(newImageKey);

        // Simulate DB Failure
        doThrow(new RuntimeException("DB Error")).when(noticeRepositoryPort).save(any(Notice.class));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        verify(fileStoragePort).upload(newImageKey, inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, newImageKey);
        verify(fileStorageUtil, never()).deleteSilently(fileStoragePort, "notices/old.jpg");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when notice not found")
    void shouldThrowExceptionWhenNoticeNotFound() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId, "Title", "Content", true, null, null, null
        );

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(noticeRepositoryPort, never()).save(any());
        verifyNoInteractions(fileStoragePort);
    }

    @Test
    @DisplayName("Should throw InvalidImageException when new image type is invalid")
    void shouldThrowInvalidImageExceptionWhenImageTypeInvalid() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        String fileName = "virus.exe";
        String contentType = "application/x-msdownload";

        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId,
                "Title",
                "Content",
                true,
                new ByteArrayInputStream(new byte[0]),
                contentType,
                fileName
        );

        Notice existingNotice = new Notice();
        existingNotice.setId(noticeId);

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(existingNotice));
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(noticeRepositoryPort, never()).save(any());
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should delegate cleanup to Util (handling silent delete logic)")
    void shouldDelegateCleanupToUtil() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        String oldImageKey = "notices/old.jpg";
        String newImageKey = "notices/new.jpg";
        String fileName = "img.jpg";
        String contentType = "image/jpeg";
        InputStream inputStream = new ByteArrayInputStream("content".getBytes());

        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId, null, null, null,
                inputStream, contentType, fileName
        );

        Notice existingNotice = new Notice();
        existingNotice.setId(noticeId);
        existingNotice.setImageKey(oldImageKey);

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(existingNotice));
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("notices", fileName, contentType))
                .thenReturn(newImageKey);
        when(noticeRepositoryPort.save(any(Notice.class))).thenReturn(existingNotice);

        // ACT
        Notice result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(newImageKey, result.getImageKey());
        verify(fileStoragePort).upload(newImageKey, inputStream, contentType);
        verify(fileStorageUtil).deleteSilently(fileStoragePort, oldImageKey);
    }
}