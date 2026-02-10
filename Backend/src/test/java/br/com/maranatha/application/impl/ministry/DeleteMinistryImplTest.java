package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.DeleteMinistryCommand;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.domain.model.Ministry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteMinistryImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @InjectMocks
    private DeleteMinistryImpl useCase;

    @Test
    @DisplayName("Should delete ministry and associated image successfully")
    void shouldDeleteMinistryAndImageSuccessfully() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        String imageKey = "ministries/logo.png";
        DeleteMinistryCommand command = new DeleteMinistryCommand(ministryId);

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);
        ministry.setImageKey(imageKey);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(ministryRepositoryPort, times(1)).findById(ministryId);
        verify(fileStoragePort, times(1)).delete(imageKey); // Must attempt to delete image
        verify(ministryRepositoryPort, times(1)).deleteById(ministryId); // Must delete from DB
    }

    @Test
    @DisplayName("Should delete ministry successfully when it has no image (null)")
    void shouldDeleteMinistrySuccessfullyWhenNoImage() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        DeleteMinistryCommand command = new DeleteMinistryCommand(ministryId);

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);
        ministry.setImageKey(null); // No image

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(ministryRepositoryPort, times(1)).findById(ministryId);
        verify(fileStoragePort, never()).delete(anyString()); // Should NOT call storage
        verify(ministryRepositoryPort, times(1)).deleteById(ministryId);
    }

    @Test
    @DisplayName("Should delete ministry successfully when image key is blank")
    void shouldDeleteMinistrySuccessfullyWhenImageKeyIsBlank() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        DeleteMinistryCommand command = new DeleteMinistryCommand(ministryId);

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);
        ministry.setImageKey("   "); // Blank string

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(fileStoragePort, never()).delete(anyString());
        verify(ministryRepositoryPort, times(1)).deleteById(ministryId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ministry does not exist")
    void shouldThrowExceptionWhenMinistryNotFound() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        DeleteMinistryCommand command = new DeleteMinistryCommand(ministryId);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(ministryRepositoryPort, times(1)).findById(ministryId);
        verifyNoInteractions(fileStoragePort); // Safety check
        verify(ministryRepositoryPort, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should PROCEED with DB deletion even if storage deletion fails (Resilience)")
    void shouldProceedWithDbDeletionWhenStorageFails() {
        // ARRANGE
        UUID ministryId = UUID.randomUUID();
        String imageKey = "ministries/corrupted.png";
        DeleteMinistryCommand command = new DeleteMinistryCommand(ministryId);

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);
        ministry.setImageKey(imageKey);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // SIMULATE ERROR IN STORAGE (e.g. S3 down)
        doThrow(new RuntimeException("S3 Unavailable")).when(fileStoragePort).delete(imageKey);

        // ACT
        // Should NOT throw exception because the implementation has a try-catch block
        useCase.execute(command);

        // ASSERT
        verify(fileStoragePort, times(1)).delete(imageKey); // Tried to delete file
        verify(ministryRepositoryPort, times(1)).deleteById(ministryId); // SUCCESS: Deleted from DB anyway
    }
}