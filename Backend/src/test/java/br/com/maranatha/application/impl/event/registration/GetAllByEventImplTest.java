package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.RegistrationWithUserDetails;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllByEventImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private UserRepositoryPort userRepositoryPort;
    @Mock
    private BillingRepositoryPort billingRepositoryPort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private GetAllByEventImpl useCase;

    @Test
    @DisplayName("Should get all registrations by event successfully")
    void shouldGetAllByEventSuccessfully() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        Registration registration = new Registration();
        registration.setId(registrationId);
        registration.setUserId(userId);

        User user = new User();
        user.setId(userId);
        user.setFullName("John Doe");
        user.setProfileImageKey("users/john.png");

        Billing billing = new Billing();
        billing.setId(billingId);
        billing.setRegistrationId(registrationId);

        Page<Registration> pageResult = new PageImpl<>(List.of(registration));

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(registrationRepositoryPort.findAllByEventId(eventId, page, size)).thenReturn(pageResult);
        when(userRepositoryPort.findAllById(List.of(userId))).thenReturn(List.of(user));
        when(fileStorageUtil.buildPublicUrl("users/john.png")).thenReturn("https://cdn.test/users/john.png");
        when(billingRepositoryPort.findAllByRegistrationIds(List.of(registrationId))).thenReturn(List.of(billing));

        Page<RegistrationWithUserDetails> result = useCase.execute(eventId, page, size);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("John Doe", result.getContent().getFirst().fullName());
        assertEquals("https://cdn.test/users/john.png", result.getContent().getFirst().profileImageUrl());
        assertEquals(billingId, result.getContent().getFirst().billingId());
        verify(registrationRepositoryPort).findAllByEventId(eventId, page, size);
        verify(userRepositoryPort).findAllById(List.of(userId));
        verify(fileStorageUtil).buildPublicUrl("users/john.png");
        verify(billingRepositoryPort).findAllByRegistrationIds(List.of(registrationId));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event not found")
    void shouldThrowExceptionWhenEventNotFound() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(eventId, 0, 10));
    }
}
