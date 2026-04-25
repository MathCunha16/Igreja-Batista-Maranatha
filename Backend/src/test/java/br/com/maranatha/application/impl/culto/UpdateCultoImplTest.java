package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.InvalidYouTubeUrlException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.SetListItemCommand;
import br.com.maranatha.application.port.in.culto.UpdateCultoCommand;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Culto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateCultoImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private UpdateCultoImpl useCase;

    // --- Success scenarios ---

    @Test
    @DisplayName("Should replace setlist when new setList is provided")
    void shouldReplaceSetlistWhenNewProvided() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId1 = UUID.randomUUID();
        UUID songId2 = UUID.randomUUID();
        String currentThumbnail = "http://localhost:9000/maranatha-storage/cultos/thumb.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, currentThumbnail, new ArrayList<>()
        );

        List<SetListItemCommand> newSetList = List.of(
                new SetListItemCommand(songId1, 1),
                new SetListItemCommand(songId2, 2)
        );

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, null, null, null, null, newSetList
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(songRepositoryPort.existsById(any(UUID.class))).thenReturn(true);
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Culto result = useCase.execute(command);

        // ASSERT
        assertEquals(2, result.getSetList().size());
        verify(songRepositoryPort, times(2)).existsById(any(UUID.class));
        verify(cultoRepositoryPort).save(any(Culto.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when song in update setlist does not exist")
    void shouldThrowExceptionWhenSongInUpdateDoesNotExist() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId = UUID.randomUUID();
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.now(),
                null, "Pr.", null, null, "thumb", new ArrayList<>()
        );

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, null, null, null, null, 
                List.of(new SetListItemCommand(songId, 1))
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(songRepositoryPort.existsById(songId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
        verify(songRepositoryPort).existsById(songId);
        verify(cultoRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should update cult fields only (no photo, no youtube change)")
    void shouldUpdateFieldsOnly() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String currentThumbnail = "https://img.youtube.com/vi/abc123/hqdefault.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Old Title", LocalDateTime.of(2026, 1, 1, 19, 0),
                "Old desc", "Old preacher", null, "abc123", currentThumbnail, new ArrayList<>()
        );

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, "New Title", null, null, "New preacher",
                null, null, null, null, null, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Culto result = useCase.execute(command);

        // ASSERT
        assertEquals("New Title", result.getTitle());
        assertEquals("New preacher", result.getPreacherName());
        assertEquals(currentThumbnail, result.getThumbnailUrl()); // thumbnail unchanged
        assertEquals("abc123", result.getYoutubeVideoId());      // youtube unchanged

        verify(cultoRepositoryPort).save(any(Culto.class));
        verifyNoInteractions(fileStoragePort);
        verify(fileStorageUtil, never()).generateUniqueFileKey(any(), any(), any());
    }

    @Test
    @DisplayName("Should update thumbnail when photo is uploaded")
    void shouldUpdateThumbnailWhenPhotoUploaded() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String oldThumbnail = "http://localhost:9000/maranatha-storage/cultos/old.jpg";
        String oldFileKey = "cultos/old.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, oldThumbnail, new ArrayList<>()
        );

        String fileName = "new.png";
        String contentType = "image/png";
        InputStream inputStream = new ByteArrayInputStream("img".getBytes());
        String expectedFileKey = "cultos/new-key.png";
        String expectedPublicUrl = "http://localhost:9000/maranatha-storage/cultos/new-key.png";

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, null, inputStream, contentType, fileName, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(fileStorageUtil.extractFileKeyFromUrl(oldThumbnail)).thenReturn(oldFileKey);
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("cultos", fileName, contentType)).thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn(expectedPublicUrl);
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Culto result = useCase.execute(command);

        // ASSERT
        assertEquals(expectedPublicUrl, result.getThumbnailUrl());

        verify(fileStoragePort).upload(expectedFileKey, inputStream, contentType);
        verify(fileStorageUtil).deleteSilently(fileStoragePort, oldFileKey);
        verify(cultoRepositoryPort).save(any(Culto.class));
    }

    @Test
    @DisplayName("Should update youtube thumbnail when youtube URL is provided")
    void shouldUpdateYoutubeThumbnailWhenYoutubeProvided() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String oldThumbnail = "https://img.youtube.com/vi/oldVideo/hqdefault.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, "oldVideo", oldThumbnail, new ArrayList<>()
        );

        String newYoutubeUrl = "https://www.youtube.com/watch?v=newVid123";
        String newYoutubeId = "newVid123";

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, newYoutubeUrl, null, null, null, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(newYoutubeUrl))
                    .thenReturn(newYoutubeId);

            // ACT
            Culto result = useCase.execute(command);

            // ASSERT
            assertEquals(newYoutubeId, result.getYoutubeVideoId());
            assertEquals("https://img.youtube.com/vi/" + newYoutubeId + "/hqdefault.jpg", result.getThumbnailUrl());

            verify(fileStoragePort, never()).upload(any(), any(), any());
            verifyNoInteractions(fileStoragePort, fileStorageUtil);
        }
    }

    @Test
    @DisplayName("Should update cult when BOTH photo and youtube are provided")
    void shouldUpdateWhenBothPhotoAndYoutubeProvided() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String currentThumbnail = "http://localhost:9000/maranatha-storage/cultos/thumb.jpg";
        String oldFileKey = "cultos/thumb.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, "oldVid", currentThumbnail, new ArrayList<>()
        );

        String newYoutubeUrl = "https://www.youtube.com/watch?v=xyz789";
        String extractedId = "xyz789";
        String expectedFileKey = "cultos/new.jpg";
        String expectedPublicUrl = "http://localhost:9000/maranatha-storage/cultos/new.jpg";

        InputStream inputStream = new ByteArrayInputStream("data".getBytes());

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, newYoutubeUrl, inputStream, "image/jpeg", "photo.jpg", null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(fileStorageUtil.extractFileKeyFromUrl(currentThumbnail)).thenReturn(oldFileKey);
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("cultos", "photo.jpg", "image/jpeg")).thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn(expectedPublicUrl);
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(newYoutubeUrl))
                    .thenReturn(extractedId);

            // ACT
            Culto result = useCase.execute(command);

            // ASSERT
            assertEquals(expectedPublicUrl, result.getThumbnailUrl()); // photo takes priority
            assertEquals(extractedId, result.getYoutubeVideoId());

            verify(fileStoragePort).upload(expectedFileKey, inputStream, "image/jpeg");
            verify(fileStorageUtil).deleteSilently(fileStoragePort, oldFileKey);
        }
    }

    // --- Error scenarios ---

    @Test
    @DisplayName("Should throw ResourceNotFoundException when cult does not exist")
    void shouldThrowExceptionWhenCultoNotFound() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, "Title", null, null, null,
                null, null, null, null, null, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verifyNoInteractions(fileStoragePort, fileStorageUtil);
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when cult has no thumbnail and no photo/youtube provided")
    void shouldThrowExceptionWhenNoThumbnailAndNoMedia() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, null, new ArrayList<>()
        );

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, "New Title", null, null, null,
                null, null, null, null, null, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw InvalidImageException when file type is not allowed")
    void shouldThrowExceptionWhenInvalidImage() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String currentThumbnail = "http://localhost:9000/maranatha-storage/cultos/thumb.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, currentThumbnail, new ArrayList<>()
        );

        InputStream inputStream = new ByteArrayInputStream("bad".getBytes());

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, null, inputStream, "application/exe", "virus.exe", null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(fileStorageUtil.isAllowedImage("virus.exe", "application/exe")).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(cultoRepositoryPort, times(1)).findById(cultoId);
        verify(cultoRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidYouTubeUrlException when youtube URL is invalid")
    void shouldThrowExceptionWhenInvalidYoutube() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String currentThumbnail = "http://localhost:9000/maranatha-storage/cultos/thumb.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, currentThumbnail, new ArrayList<>()
        );

        String badYoutube = "https://www.youtube.com/watch?v=invalid";

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, badYoutube, null, null, null, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(anyString()))
                    .thenReturn(null);

            // ACT & ASSERT
            assertThrows(InvalidYouTubeUrlException.class, () -> useCase.execute(command));

            verifyNoInteractions(fileStoragePort);
            verify(fileStorageUtil, never()).isAllowedImage(any(), any());
            verify(cultoRepositoryPort, times(1)).findById(cultoId);
            verify(cultoRepositoryPort, never()).save(any());
        }
    }

    @Test
    @DisplayName("Should COMPENSATE by deleting new file when DB save fails after upload")
    void shouldCompensateWhenDbFailsAfterUpload() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String currentThumbnail = "http://localhost:9000/maranatha-storage/cultos/old.jpg";
        String oldFileKey = "cultos/old.jpg";
        String expectedFileKey = "cultos/new.jpg";
        String expectedPublicUrl = "http://localhost:9000/maranatha-storage/cultos/new.jpg";

        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, currentThumbnail, new ArrayList<>()
        );

        InputStream inputStream = new ByteArrayInputStream("data".getBytes());

        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, null, inputStream, "image/jpeg", "photo.jpg", null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(fileStorageUtil.extractFileKeyFromUrl(currentThumbnail)).thenReturn(oldFileKey);
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("cultos", "photo.jpg", "image/jpeg")).thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn(expectedPublicUrl);
        doThrow(new RuntimeException("DB error")).when(cultoRepositoryPort).save(any(Culto.class));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        verify(fileStoragePort).upload(expectedFileKey, inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, expectedFileKey);
    }

    @Test
    @DisplayName("Should NOT delete old image when updating with new YouTube URL")
    void shouldNotDeleteOldImageWhenUpdatingWithYoutubeOnly() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        String oldThumbnail = "http://localhost:9000/maranatha-storage/cultos/old.jpg";
        Culto existingCulto = new Culto(
                cultoId, "Culto", LocalDateTime.of(2026, 1, 1, 19, 0),
                null, "Pr.", null, null, oldThumbnail, new ArrayList<>()
        );

        String newYoutubeUrl = "https://www.youtube.com/watch?v=newabc";
        UpdateCultoCommand command = new UpdateCultoCommand(
                cultoId, null, null, null, null,
                null, newYoutubeUrl, null, null, null, null
        );

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(existingCulto));
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(newYoutubeUrl))
                    .thenReturn("newabc");

            // ACT
            Culto result = useCase.execute(command);

            // ASSERT
            assertEquals("https://img.youtube.com/vi/newabc/hqdefault.jpg", result.getThumbnailUrl());
            verify(fileStorageUtil, never()).deleteSilently(any(), any());
            verify(fileStoragePort, never()).upload(any(), any(), any());
        }
    }
}
