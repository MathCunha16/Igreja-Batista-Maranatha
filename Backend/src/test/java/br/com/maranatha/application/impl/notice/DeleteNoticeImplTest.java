package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.DeleteNoticeCommand;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.domain.model.Notice;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteNoticeImplTest {

    @Mock
    private NoticeRepositoryPort noticeRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @InjectMocks
    private DeleteNoticeImpl useCase;

    @Test
    @DisplayName("Should delete notice and associated image successfully")
    void shouldDeleteNoticeAndImageSuccessfully() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        String imageKey = "notices/banner.jpg";
        DeleteNoticeCommand command = new DeleteNoticeCommand(noticeId);

        Notice notice = new Notice();
        notice.setId(noticeId);
        notice.setImageKey(imageKey);

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(notice));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(noticeRepositoryPort, times(1)).findById(noticeId);
        verify(fileStoragePort, times(1)).delete(imageKey);
        verify(noticeRepositoryPort, times(1)).deleteById(noticeId);
    }

    @Test
    @DisplayName("Should delete notice successfully when it has no image (null or blank)")
    void shouldDeleteNoticeSuccessfullyWhenNoImage() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        DeleteNoticeCommand command = new DeleteNoticeCommand(noticeId);

        Notice notice = new Notice();
        notice.setId(noticeId);
        notice.setImageKey(null); // Or "" (blank)

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.of(notice));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(noticeRepositoryPort, times(1)).findById(noticeId);
        verify(fileStoragePort, never()).delete(anyString()); // Should NOT call storage delete
        verify(noticeRepositoryPort, times(1)).deleteById(noticeId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when notice does not exist")
    void shouldThrowExceptionWhenNoticeNotFound() {
        // ARRANGE
        UUID noticeId = UUID.randomUUID();
        DeleteNoticeCommand command = new DeleteNoticeCommand(noticeId);

        when(noticeRepositoryPort.findById(noticeId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(noticeRepositoryPort, times(1)).findById(noticeId);
        verify(fileStoragePort, never()).delete(anyString());
        verify(noticeRepositoryPort, never()).deleteById(any());
    }
}