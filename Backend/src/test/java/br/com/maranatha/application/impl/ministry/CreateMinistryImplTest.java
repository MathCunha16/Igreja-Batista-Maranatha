package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.CreateMinistryCommand;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.MinistryRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class CreateMinistryImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private CreateMinistryImpl useCase;

    @Test
    @DisplayName("Should create ministry successfully and add leader as member")
    void shouldCreateMinistrySuccessfully() {
        // ARRANGE
        UUID leaderId = UUID.randomUUID();
        String name = "Worship Ministry";
        String description = "Music and Arts";
        String fileName = "logo.png";
        String contentType = "image/png";
        InputStream inputStream = new ByteArrayInputStream("content".getBytes());
        String expectedFileKey = "ministries/generated-key.png";

        CreateMinistryCommand command = new CreateMinistryCommand(
                name, description, leaderId, inputStream, contentType, fileName
        );

        User leaderUser = new User();
        leaderUser.setId(leaderId);

        // Mocks
        when(fileStorageUtil.isAllowedImage(fileName, contentType)).thenReturn(true);
        when(ministryRepositoryPort.existsByName(name)).thenReturn(false);
        when(fileStorageUtil.generateUniqueFileKey("ministries", fileName, contentType))
                .thenReturn(expectedFileKey);
        when(userRepositoryPort.findById(leaderId)).thenReturn(Optional.of(leaderUser));

        when(ministryRepositoryPort.save(any(Ministry.class))).thenAnswer(invocation -> {
            Ministry ministry = invocation.getArgument(0);
            ministry.setId(UUID.randomUUID());
            return ministry;
        });

        // ACT
        Ministry result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(name, result.getName());
        assertEquals(expectedFileKey, result.getImageKey());

        ArgumentCaptor<Ministry> ministryCaptor = ArgumentCaptor.forClass(Ministry.class);
        verify(ministryRepositoryPort).save(ministryCaptor.capture());

        Ministry capturedMinistry = ministryCaptor.getValue();
        assertNotNull(capturedMinistry.getMembers());
        assertEquals(1, capturedMinistry.getMembers().size());
        assertEquals(leaderId, capturedMinistry.getMembers().getFirst().getUserId());
        assertEquals(MinistryRole.MINISTRY_LEADER, capturedMinistry.getMembers().getFirst().getRole());

        verify(fileStoragePort).upload(expectedFileKey, inputStream, contentType);
        verify(ministryRepositoryPort).existsByName(name);
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when ministry name is duplicated")
    void shouldThrowExceptionWhenNameExists() {
        // ARRANGE
        CreateMinistryCommand command = createValidCommand();
        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(true);
        when(ministryRepositoryPort.existsByName(command.name())).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));

        verify(ministryRepositoryPort, never()).save(any());
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should throw InvalidImageException when file type is not allowed")
    void shouldThrowInvalidImageException() {
        // ARRANGE
        CreateMinistryCommand command = createValidCommand();
        when(fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(ministryRepositoryPort, never()).save(any());
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when Leader User is not found")
    void shouldThrowExceptionWhenLeaderNotFound() {
        // ARRANGE
        CreateMinistryCommand command = createValidCommand();

        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(true);
        when(ministryRepositoryPort.existsByName(any())).thenReturn(false);
        when(userRepositoryPort.findById(command.leaderId())).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        // Verify Fail Fast
        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should COMPENSATE by deleting file when DB save fails")
    void shouldCompensateWhenDbFails() {
        // ARRANGE
        CreateMinistryCommand command = createValidCommand();
        String expectedFileKey = "ministries/key.jpg";

        when(fileStorageUtil.isAllowedImage(any(), any())).thenReturn(true);
        when(ministryRepositoryPort.existsByName(any())).thenReturn(false);
        when(fileStorageUtil.generateUniqueFileKey(any(), any(), any())).thenReturn(expectedFileKey);
        when(userRepositoryPort.findById(any())).thenReturn(Optional.of(new User()));

        doThrow(new RuntimeException("DB Connection Error"))
                .when(ministryRepositoryPort).save(any(Ministry.class));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        // ASSERT COMPENSATION
        verify(fileStoragePort).upload(eq(expectedFileKey), any(), any());
        verify(fileStorageUtil).deleteSilently(fileStoragePort, expectedFileKey);
    }

    // Helper
    private CreateMinistryCommand createValidCommand() {
        return new CreateMinistryCommand(
                "Ministry Name",
                "Description",
                UUID.randomUUID(),
                new ByteArrayInputStream(new byte[0]),
                "image/jpeg",
                "photo.jpg"
        );
    }
}