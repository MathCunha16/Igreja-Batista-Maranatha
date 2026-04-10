package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.InvalidYouTubeUrlException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.CreateCultoCommand;
import br.com.maranatha.application.port.in.culto.SetListItemCommand;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Culto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateCultoImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private CreateCultoImpl useCase;

    @Test
    @DisplayName("Should create culto successfully with setlist songs")
    void shouldCreateCultoSuccessfullyWithSetlist() {
        // ARRANGE
        UUID songId = UUID.randomUUID();
        CreateCultoCommand command = new CreateCultoCommand(
                "Culto with Songs",
                LocalDateTime.now(),
                null,
                "Preacher",
                null,
                "https://youtube.com/watch?v=123",
                null,
                null,
                null,
                List.of(new SetListItemCommand(songId, 1))
        );

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(anyString()))
                    .thenReturn("123");

            when(songRepositoryPort.existsById(songId)).thenReturn(true);
            when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // ACT
            Culto result = useCase.execute(command);

            // ASSERT
            assertNotNull(result);
            assertEquals(1, result.getSetList().size());
            assertEquals(songId, result.getSetList().getFirst().getSongId());
            verify(songRepositoryPort).existsById(songId);
        }
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when song in setlist does not exist")
    void shouldThrowExceptionWhenSongDoesNotExist() {
        // ARRANGE
        UUID songId = UUID.randomUUID();
        CreateCultoCommand command = new CreateCultoCommand(
                "Culto with Invalid Song",
                LocalDateTime.now(),
                null,
                "Preacher",
                null,
                "https://youtube.com/watch?v=123",
                null,
                null,
                null,
                List.of(new SetListItemCommand(songId, 1))
        );

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(anyString()))
                    .thenReturn("123");

            when(songRepositoryPort.existsById(songId)).thenReturn(false);

            // ACT & ASSERT
            assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
            verify(songRepositoryPort).existsById(songId);
            verify(cultoRepositoryPort, never()).save(any());
        }
    }

    @Test
    @DisplayName("Should create culto successfully when PHOTO is provided (upload + public url + persist)")
    void shouldCreateCultoSuccessfullyWithPhoto() {
        // ARRANGE
        String title = "Culto de Domingo";
        LocalDateTime date = LocalDateTime.of(2026, 2, 11, 19, 0);
        String description = "Lovely culto";
        String preacherName = "Pr. João";
        String documentUrl = "https://example.com/doc.pdf";

        String fileName = "thumb.png";
        String contentType = "image/png";
        InputStream inputStream = new ByteArrayInputStream("img".getBytes());

        String expectedFileKey = "cultos/generated.png";
        String expectedPublicUrl = "http://localhost:9000/maranatha-storage/cultos/generated.png";

        CreateCultoCommand command = new CreateCultoCommand(
                title,
                date,
                description,
                preacherName,
                documentUrl,
                null,      // youtubeVideoUrl
                inputStream,            // photoInputStream
                contentType,
                fileName,
                List.of()              // setList
        );

        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("cultos", fileName, contentType)).thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn(expectedPublicUrl);

        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Culto result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(date, result.getDate());
        assertEquals(description, result.getDescription());
        assertEquals(preacherName, result.getPreacherName());
        assertEquals(documentUrl, result.getDocumentUrl());

        // photo path:
        assertNull(result.getYoutubeVideoId(), "Photo path should not require youtubeVideoId");
        assertEquals(expectedPublicUrl, result.getThumbnailUrl());

        // createdAt set
        assertNotNull(result.getCreatedAt(), "createdAt should be set");
        assertFalse(result.getCreatedAt().isAfter(LocalDateTime.now()), "createdAt should be <= now");

        // verify upload + save
        verify(fileStoragePort).upload(expectedFileKey, inputStream, contentType);

        ArgumentCaptor<Culto> captor = ArgumentCaptor.forClass(Culto.class);
        verify(cultoRepositoryPort).save(captor.capture());

        Culto saved = captor.getValue();
        assertNotNull(saved.getId());
        assertEquals(expectedPublicUrl, saved.getThumbnailUrl());
    }

    @Test
    @DisplayName("Should create culto successfully when ONLY YOUTUBE URL is provided (extract + yt thumbnail + persist)")
    void shouldCreateCultoSuccessfullyWithYoutubeOnly() {
        // ARRANGE
        String title = "Culto com YouTube";
        LocalDateTime date = LocalDateTime.of(2026, 2, 11, 19, 0);
        String description = "YouTube";
        String preacherName = "Pr. Pedro";
        String documentUrl = "https://example.com/doc.pdf";

        String youtubeUrl = "https://www.youtube.com/watch?v=abcdEFGHijk";
        String extractedId = "abcdEFGHijk";
        String expectedThumbnail = "https://img.youtube.com/vi/" + extractedId + "/hqdefault.jpg";

        CreateCultoCommand command = new CreateCultoCommand(
                title,
                date,
                description,
                preacherName,
                documentUrl,
                youtubeUrl,     // youtubeVideoUrl
                null,           // photoInputStream
                null,
                null,
                null            // setList
        );

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(youtubeUrl))
                    .thenReturn(extractedId);

            when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // ACT
            Culto result = useCase.execute(command);

            // ASSERT
            assertNotNull(result);
            assertEquals(extractedId, result.getYoutubeVideoId());
            assertEquals(expectedThumbnail, result.getThumbnailUrl());

            // no storage interactions
            verifyNoInteractions(fileStoragePort);
            verify(fileStorageUtil, never()).generateUniqueFileKey(any(), any(), any());
            verify(fileStorageUtil, never()).buildPublicUrl(any());

            verify(cultoRepositoryPort).save(any(Culto.class));
        }
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when neither PHOTO nor YOUTUBE is provided")
    void shouldThrowBusinessRuleExceptionWhenNoPhotoAndNoYoutube() {
        // ARRANGE
        CreateCultoCommand command = new CreateCultoCommand(
                "No media",
                LocalDateTime.now(),
                null,
                null,
                null,
                null,   // youtubeVideoUrl
                null,   // photoInputStream
                null,
                null,
                null
        );

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));

        // Fail fast (no side effects)
        verifyNoInteractions(fileStoragePort, cultoRepositoryPort, fileStorageUtil);
    }

    @Test
    @DisplayName("Should throw InvalidYouTubeUrlException when youtube url exists but extractor returns null")
    void shouldThrowInvalidYouTubeUrlExceptionWhenYoutubeInvalid() {
        // ARRANGE
        String youtubeUrl = "https://www.youtube.com/watch?v=invalid";
        CreateCultoCommand command = new CreateCultoCommand(
                "Bad youtube",
                LocalDateTime.now(),
                null,
                null,
                null,
                youtubeUrl,
                null,
                null,
                null,
                null
        );

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(youtubeUrl))
                    .thenReturn(null);

            // ACT & ASSERT
            assertThrows(InvalidYouTubeUrlException.class, () -> useCase.execute(command));

            // Fail fast (no side effects)
            verifyNoInteractions(fileStoragePort, cultoRepositoryPort);
            verify(fileStorageUtil, never()).isAllowedImage(any(), any());
        }
    }

    @Test
    @DisplayName("Should throw InvalidImageException when PHOTO is provided but file type is not allowed")
    void shouldThrowInvalidImageExceptionWhenPhotoInvalid() {
        // ARRANGE
        String fileName = "thumb.exe";
        String contentType = "application/octet-stream";
        InputStream inputStream = new ByteArrayInputStream("bad".getBytes());

        CreateCultoCommand command = new CreateCultoCommand(
                "Bad image",
                LocalDateTime.now(),
                null,
                null,
                null,
                null,
                inputStream,
                contentType,
                fileName,
                null
        );

        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        // Verify fail fast: no upload, no save
        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(cultoRepositoryPort, never()).save(any());

        verify(fileStorageUtil).isAllowedImage(fileName, contentType);
    }

    @Test
    @DisplayName("Should COMPENSATE by deleting file when DB save fails after upload")
    void shouldCompensateWhenDbFailsAfterUpload() {
        // ARRANGE
        String fileName = "thumb.jpg";
        String contentType = "image/jpeg";
        InputStream inputStream = new ByteArrayInputStream("img".getBytes());

        String expectedFileKey = "cultos/key.jpg";
        String expectedPublicUrl = "http://localhost:9000/maranatha-storage/cultos/key.jpg";

        CreateCultoCommand command = new CreateCultoCommand(
                "Culto",
                LocalDateTime.now(),
                null,
                null,
                "https://example.com/doc.pdf",
                null,           // youtubeVideoUrl
                inputStream,    // photoInputStream
                contentType,
                fileName,
                null
        );

        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("cultos", fileName, contentType)).thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn(expectedPublicUrl);

        doThrow(new RuntimeException("DB down"))
                .when(cultoRepositoryPort).save(any(Culto.class));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        // Upload happened
        verify(fileStoragePort).upload(expectedFileKey, inputStream, contentType);

        // Compensation happened
        verify(fileStorageUtil).deleteSilently(fileStoragePort, expectedFileKey);
    }

    @Test
    @DisplayName("Should accept BOTH photo and youtube: upload photo, but persist youtubeVideoId as well")
    void shouldUsePhotoThumbnailButKeepYoutubeVideoIdWhenBothProvided() {
        // ARRANGE
        String youtubeUrl = "https://www.youtube.com/watch?v=abcdEFGHijk";
        String extractedId = "abcdEFGHijk";

        String fileName = "thumb.png";
        String contentType = "image/png";
        InputStream inputStream = new ByteArrayInputStream("img".getBytes());

        String expectedFileKey = "cultos/key.png";
        String expectedPublicUrl = "http://localhost:9000/maranatha-storage/cultos/key.png";

        CreateCultoCommand command = new CreateCultoCommand(
                "Both",
                LocalDateTime.now(),
                null,
                null,
                "https://example.com/doc.pdf",
                youtubeUrl,
                inputStream,
                contentType,
                fileName,
                null
        );

        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("cultos", fileName, contentType)).thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn(expectedPublicUrl);
        when(cultoRepositoryPort.save(any(Culto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<br.com.maranatha.application.utils.YouTubeIdExtractorUtil> mocked =
                     mockStatic(br.com.maranatha.application.utils.YouTubeIdExtractorUtil.class)) {

            mocked.when(() -> br.com.maranatha.application.utils.YouTubeIdExtractorUtil.extract(youtubeUrl))
                    .thenReturn(extractedId);

            // ACT
            Culto result = useCase.execute(command);

            // ASSERT
            assertNotNull(result);
            assertEquals(extractedId, result.getYoutubeVideoId(), "When both are provided, keep youtubeVideoId");
            assertEquals(expectedPublicUrl, result.getThumbnailUrl(), "Thumbnail should come from uploaded photo");

            verify(fileStoragePort).upload(expectedFileKey, inputStream, contentType);
            verify(cultoRepositoryPort).save(any(Culto.class));
        }
    }
}
