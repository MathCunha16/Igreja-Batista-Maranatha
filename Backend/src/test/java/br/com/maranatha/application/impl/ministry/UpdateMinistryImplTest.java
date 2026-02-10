package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.UpdateMinistryCommand;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Ministry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateMinistryImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private UpdateMinistryImpl useCase;

    static Stream<Arguments> missingImageMetadataProvider() {
        return Stream.of(
                Arguments.of(null, "image/png", "fileName is null"),
                Arguments.of("photo.png", null, "contentType is null"),
                Arguments.of("   ", "image/png", "fileName is blank"),
                Arguments.of("photo.png", "  ", "contentType is blank")
        );
    }

    @Test
    @DisplayName("Should successfully update all fields including image and delete old image")
    void shouldUpdateAllFieldsAndReplaceImage() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        UUID newLeaderId = UUID.randomUUID();
        InputStream photoStream = new ByteArrayInputStream(new byte[]{1, 2, 3});
        String contentType = "image/png";
        String fileName = "new-photo.png";

        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, "New Name", "New Desc", newLeaderId,
                photoStream, contentType, fileName
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);
        existingMinistry.setName("Old Name");
        existingMinistry.setLeaderId(UUID.randomUUID());
        existingMinistry.setImageKey("old/key.png");

        String generatedKey = "ministries/new-photo.png";

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        when(ministryRepositoryPort.existsByName(command.name())).thenReturn(false);
        when(userRepositoryPort.existsById(newLeaderId)).thenReturn(true);

        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("ministries", fileName, contentType)).thenReturn(generatedKey);

        when(ministryRepositoryPort.save(any(Ministry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Ministry result = useCase.execute(command);

        // ASSERT
        assertEquals("New Name", result.getName());
        assertEquals("New Desc", result.getDescription());
        assertEquals(newLeaderId, result.getLeaderId());
        assertEquals(generatedKey, result.getImageKey());
        assertNotNull(result.getUpdatedAt());

        // Verifications (Raw values passed directly)
        verify(fileStoragePort).upload(generatedKey, photoStream, contentType);
        verify(ministryRepositoryPort).save(existingMinistry);
        verify(fileStorageUtil).deleteSilently(fileStoragePort, "old/key.png");
    }

    @Test
    @DisplayName("Should successfully update only text fields (Partial Update)")
    void shouldUpdateOnlyTextFields() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, "New Name", null, null,
                null, null, null
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);
        existingMinistry.setName("Old Name");
        existingMinistry.setImageKey("old/key.png");

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        when(ministryRepositoryPort.existsByName("New Name")).thenReturn(false);
        when(ministryRepositoryPort.save(any(Ministry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Ministry result = useCase.execute(command);

        // ASSERT
        assertEquals("New Name", result.getName());
        assertEquals("old/key.png", result.getImageKey()); // Image remains unchanged

        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(fileStorageUtil, never()).deleteSilently(any(), any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when Ministry does not exist")
    void shouldThrowExceptionWhenMinistryNotFound() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        UpdateMinistryCommand command = new UpdateMinistryCommand(ministryId, null, null, null, null, null, null);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verifyNoInteractions(fileStoragePort);
        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when new name is already taken")
    void shouldThrowExceptionWhenNameExists() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, "Duplicate Name", null, null,
                new ByteArrayInputStream(new byte[]{}), "image/png", "photo.png"
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);
        existingMinistry.setName("Old Name");

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        when(ministryRepositoryPort.existsByName("Duplicate Name")).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));

        // Ensure Fail Fast: Upload should NOT happen if name validation fails
        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when new Leader ID does not exist")
    void shouldThrowExceptionWhenLeaderNotFound() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        UUID invalidLeaderId = UUID.randomUUID();

        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, null, null, invalidLeaderId,
                new ByteArrayInputStream(new byte[]{}), "image/png", "photo.png"
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);
        existingMinistry.setLeaderId(UUID.randomUUID());

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        when(userRepositoryPort.existsById(invalidLeaderId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        // Ensure Fail Fast: Upload should NOT happen
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should throw InvalidImageException when file type is not allowed")
    void shouldThrowExceptionWhenImageIsInvalid() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        InputStream photoStream = new ByteArrayInputStream(new byte[]{});

        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, null, null, null,
                photoStream, "application/pdf", "document.pdf"
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        when(fileStorageUtil.isAllowedImage("document.pdf", "application/pdf")).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should delete NEW file (Compensation) when DB Save fails")
    void shouldCompensateAndDeleteNewFileOnDbFailure() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        String newFileKey = "ministries/new-photo.png";

        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, "Name", "Desc", null,
                new ByteArrayInputStream(new byte[]{}), "image/png", "photo.png"
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);
        existingMinistry.setImageKey("old/key.png");

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(any(), any(), any())).thenReturn(newFileKey);

        // Simulating DB Error
        doThrow(new RuntimeException("DB Connection Error")).when(ministryRepositoryPort).save(any());

        // ACT & ASSERT
        RuntimeException exception = assertThrows(RuntimeException.class, () -> useCase.execute(command));
        assertEquals("DB Connection Error", exception.getMessage());

        // Verify Compensation
        verify(fileStoragePort).upload(eq(newFileKey), any(), any()); // Upload happened
        verify(fileStorageUtil).deleteSilently(fileStoragePort, newFileKey); // New file deleted
        verify(fileStorageUtil, never()).deleteSilently(fileStoragePort, "old/key.png"); // Old file NOT deleted
    }

    @Test
    @DisplayName("Should NOT delete anything when DB Save fails but no image was uploaded")
    void shouldNotCompensateWhenNoImageUploadedOnDbFailure() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, "New Name", null, null,
                null, null, null
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));
        doThrow(new RuntimeException("DB Error")).when(ministryRepositoryPort).save(any());

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        // Verify no deletions occurred
        verify(fileStorageUtil, never()).deleteSilently(any(), any());
    }

    @ParameterizedTest(name = "Should throw InvalidImageException when {2}")
    @MethodSource("missingImageMetadataProvider")
    @DisplayName("Should throw InvalidImageException when image metadata is missing")
    void shouldThrowExceptionWhenImageMetadataIsMissing(String fileName, String contentType, @SuppressWarnings("unused") String scenario) {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        InputStream photoStream = new ByteArrayInputStream(new byte[]{1, 2, 3});

        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId, null, null, null,
                photoStream, contentType, fileName
        );

        Ministry existingMinistry = new Ministry();
        existingMinistry.setId(ministryId);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(existingMinistry));

        // ACT & ASSERT
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(InvalidImageException.class)
                .hasMessageContaining("fileName and contentType are required");

        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(ministryRepositoryPort, never()).save(any());
    }
}