package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.port.in.prayer.CreatePrayerCommand;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import br.com.maranatha.domain.model.enums.PrayerStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreatePrayerRequestImplTest {

    @Mock
    private PrayerRequestRepositoryPort repositoryPort;

    @InjectMocks
    private CreatePrayerRequestImpl useCase;

    @Test
    @DisplayName("Should create prayer request for logged-in user with userId set and authorName null")
    void shouldCreatePrayerRequestForLoggedInUser() {
        // ARRANGE
        UUID loggedUserId = UUID.randomUUID();
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Please pray for my family",
                false,
                false,
                null,
                loggedUserId
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertNotNull(savedRequest.getId());
        assertEquals(loggedUserId, savedRequest.getUserId());
        assertNull(savedRequest.getAuthorName());
        assertEquals("Please pray for my family", savedRequest.getRequestText());
        assertEquals(PrayerStatus.RECEIVED, savedRequest.getStatus());
        assertFalse(savedRequest.isAnonymous());
        assertFalse(savedRequest.isPrivate());
        assertNotNull(savedRequest.getCreatedAt());
    }

    @Test
    @DisplayName("Should create prayer request for guest user with authorName set and userId null")
    void shouldCreatePrayerRequestForGuestUserWithName() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Please pray for healing",
                false,
                false,
                "John Doe",
                null
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertNotNull(savedRequest.getId());
        assertNull(savedRequest.getUserId());
        assertEquals("John Doe", savedRequest.getAuthorName());
        assertEquals("Please pray for healing", savedRequest.getRequestText());
        assertEquals(PrayerStatus.RECEIVED, savedRequest.getStatus());
        assertFalse(savedRequest.isAnonymous());
        assertFalse(savedRequest.isPrivate());
        assertNotNull(savedRequest.getCreatedAt());
    }

    @Test
    @DisplayName("Should create anonymous prayer request for guest user with both userId and authorName null")
    void shouldCreateAnonymousPrayerRequestForGuestUser() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Please pray for guidance",
                true,
                false,
                null,
                null
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertNotNull(savedRequest.getId());
        assertNull(savedRequest.getUserId());
        assertNull(savedRequest.getAuthorName());
        assertEquals("Please pray for guidance", savedRequest.getRequestText());
        assertEquals(PrayerStatus.RECEIVED, savedRequest.getStatus());
        assertTrue(savedRequest.isAnonymous());
        assertFalse(savedRequest.isPrivate());
        assertNotNull(savedRequest.getCreatedAt());
    }

    @Test
    @DisplayName("Should create private prayer request with isPrivate flag set correctly")
    void shouldCreatePrivatePrayerRequest() {
        // ARRANGE
        UUID loggedUserId = UUID.randomUUID();
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Private prayer request",
                false,
                true,
                null,
                loggedUserId
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertNotNull(savedRequest.getId());
        assertEquals(loggedUserId, savedRequest.getUserId());
        assertTrue(savedRequest.isPrivate());
        assertFalse(savedRequest.isAnonymous());
    }

    @Test
    @DisplayName("Should create anonymous and private prayer request for logged-in user")
    void shouldCreateAnonymousAndPrivatePrayerRequestForLoggedInUser() {
        // ARRANGE
        UUID loggedUserId = UUID.randomUUID();
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Anonymous private prayer",
                true,
                true,
                null,
                loggedUserId
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertNotNull(savedRequest.getId());
        assertEquals(loggedUserId, savedRequest.getUserId());
        assertNull(savedRequest.getAuthorName());
        assertTrue(savedRequest.isAnonymous());
        assertTrue(savedRequest.isPrivate());
    }

    @Test
    @DisplayName("Should ignore authorName when user is logged in")
    void shouldIgnoreAuthorNameWhenUserIsLoggedIn() {
        // ARRANGE
        UUID loggedUserId = UUID.randomUUID();
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Prayer request text",
                false,
                false,
                "Should Be Ignored",
                loggedUserId
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertEquals(loggedUserId, savedRequest.getUserId());
        assertNull(savedRequest.getAuthorName());
    }

    @Test
    @DisplayName("Should set authorName to null when guest user wants to be anonymous")
    void shouldSetAuthorNameToNullWhenGuestUserIsAnonymous() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Anonymous guest prayer",
                true,
                false,
                "Should Be Ignored",
                null
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort, times(1)).save(captor.capture());

        PrayerRequest savedRequest = captor.getValue();
        assertNull(savedRequest.getUserId());
        assertNull(savedRequest.getAuthorName());
        assertTrue(savedRequest.isAnonymous());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when guest non-anonymous request has null authorName")
    void shouldThrowWhenGuestNonAnonymousHasNullAuthorName() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Guest prayer without name",
                false, // anonymous = false
                false,
                null,  // authorName == null
                null   // guest
        );

        // ACT + ASSERT
        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> useCase.execute(command)
        );

        assertEquals("Author name is required for non-anonymous guest requests.", ex.getMessage());
        verifyNoInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when guest non-anonymous request has blank authorName")
    void shouldThrowWhenGuestNonAnonymousHasBlankAuthorName() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Guest prayer with blank name",
                false,                // anonymous = false
                false,
                "   ",                // authorName blank
                null                  // guest
        );

        // ACT + ASSERT
        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> useCase.execute(command)
        );

        assertEquals("Author name is required for non-anonymous guest requests.", ex.getMessage());
        verifyNoInteractions(repositoryPort);
    }



    @Test
    @DisplayName("Should only call repository save once")
    void shouldOnlyCallSaveOnce() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Simple prayer",
                false,
                false,
                null,
                UUID.randomUUID()
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(repositoryPort, times(1)).save(any(PrayerRequest.class));
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should propagate exception when repository fails")
    void shouldPropagateExceptionWhenRepositoryFails() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Prayer that fails",
                false,
                false,
                null,
                UUID.randomUUID()
        );

        doThrow(new RuntimeException("Database error"))
                .when(repositoryPort)
                .save(any(PrayerRequest.class));

        // ACT + ASSERT
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        assertEquals("Database error", exception.getMessage());
        verify(repositoryPort, times(1)).save(any());
    }

    @Test
    @DisplayName("Should always create prayer request with RECEIVED status")
    void shouldAlwaysCreatePrayerWithReceivedStatus() {
        // ARRANGE
        CreatePrayerCommand command = new CreatePrayerCommand(
                "Any prayer text",
                true,
                true,
                "Ignored",
                UUID.randomUUID()
        );

        // ACT
        useCase.execute(command);

        // ASSERT
        ArgumentCaptor<PrayerRequest> captor = ArgumentCaptor.forClass(PrayerRequest.class);
        verify(repositoryPort).save(captor.capture());

        assertEquals(PrayerStatus.RECEIVED, captor.getValue().getStatus());
    }
}