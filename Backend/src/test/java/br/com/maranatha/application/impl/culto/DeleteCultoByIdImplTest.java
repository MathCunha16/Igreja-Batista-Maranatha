package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.DeleteAlbumUseCase;
import br.com.maranatha.application.port.in.culto.DeleteCultoCommand;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Culto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteCultoByIdImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

    @Mock
    private DeleteAlbumUseCase deleteAlbumUseCase;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private DeleteCultoByIdImpl useCase;

    @Test
    @DisplayName("Should delete culto and storage thumbnail successfully")
    void shouldDeleteCultoAndThumbnailSuccessfully() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String thumbnailUrl = "http://localhost:9000/maranatha-storage/cultos/thumb.jpg";
        String expectedFileKey = "cultos/thumb.jpg";

        DeleteCultoCommand command = new DeleteCultoCommand(cultoId, false);
        Culto culto = new Culto();
        culto.setId(cultoId);
        culto.setThumbnailUrl(thumbnailUrl);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(fileStorageUtil.extractFileKeyFromUrl(thumbnailUrl)).thenReturn(expectedFileKey);

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(fileStorageUtil).extractFileKeyFromUrl(thumbnailUrl);
        verify(fileStorageUtil).deleteSilently(fileStoragePort, expectedFileKey);
        verify(cultoRepositoryPort, times(1)).deleteById(cultoId);
    }

    @Test
    @DisplayName("Should delete culto successfully when thumbnail is from YouTube (no storage delete)")
    void shouldDeleteCultoSuccessfullyWhenYoutubeThumbnail() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String youtubeThumbnail = "https://img.youtube.com/vi/abc123xyz/hqdefault.jpg";

        DeleteCultoCommand command = new DeleteCultoCommand(cultoId, false);
        Culto culto = new Culto();
        culto.setId(cultoId);
        culto.setThumbnailUrl(youtubeThumbnail);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(fileStorageUtil, never()).extractFileKeyFromUrl(anyString());
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
        verify(cultoRepositoryPort, times(1)).deleteById(cultoId);
    }

    @Test
    @DisplayName("Should delete culto successfully when thumbnail url is null")
    void shouldDeleteCultoSuccessfullyWhenThumbnailNull() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        DeleteCultoCommand command = new DeleteCultoCommand(cultoId, false);

        Culto culto = new Culto();
        culto.setId(cultoId);
        culto.setThumbnailUrl(null);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(fileStorageUtil, never()).extractFileKeyFromUrl(anyString());
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
        verify(cultoRepositoryPort, times(1)).deleteById(cultoId);
    }

    @Test
    @DisplayName("Should delete linked album when requested")
    void shouldDeleteLinkedAlbumWhenRequested() {
        UUID cultoId = UUID.randomUUID();
        UUID albumId = UUID.randomUUID();
        DeleteCultoCommand command = new DeleteCultoCommand(cultoId, true);

        Culto culto = new Culto();
        culto.setId(cultoId);
        culto.setThumbnailUrl(null);

        Album album = new Album();
        album.setId(albumId);
        album.setCultoId(cultoId);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(albumRepositoryPort.findByCultoId(cultoId)).thenReturn(Optional.of(album));

        useCase.execute(command);

        verify(deleteAlbumUseCase).execute(albumId);
        verify(albumRepositoryPort, never()).deleteById(any());
        verify(albumRepositoryPort, never()).save(any());
        verify(cultoRepositoryPort).deleteById(cultoId);
    }

    @Test
    @DisplayName("Should unlink linked album when deletion is not requested")
    void shouldUnlinkLinkedAlbumWhenDeletionIsNotRequested() {
        UUID cultoId = UUID.randomUUID();
        UUID albumId = UUID.randomUUID();
        DeleteCultoCommand command = new DeleteCultoCommand(cultoId, false);

        Culto culto = new Culto();
        culto.setId(cultoId);
        culto.setThumbnailUrl(null);

        Album album = new Album();
        album.setId(albumId);
        album.setCultoId(cultoId);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(albumRepositoryPort.findByCultoId(cultoId)).thenReturn(Optional.of(album));

        useCase.execute(command);

        assertNull(album.getCultoId());
        verify(albumRepositoryPort).save(album);
        verify(albumRepositoryPort, never()).deleteById(any());
        verify(cultoRepositoryPort).deleteById(cultoId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when culto does not exist")
    void shouldThrowExceptionWhenCultoNotFound() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        DeleteCultoCommand command = new DeleteCultoCommand(cultoId, false);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(fileStorageUtil, never()).extractFileKeyFromUrl(anyString());
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
        verify(albumRepositoryPort, never()).findByCultoId(any());
        verify(cultoRepositoryPort, never()).deleteById(any());
    }
}
