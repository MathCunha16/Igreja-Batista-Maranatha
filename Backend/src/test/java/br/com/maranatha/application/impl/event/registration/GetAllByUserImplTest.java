package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.RegistrationWithBilling;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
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
class GetAllByUserImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private UserRepositoryPort userRepositoryPort;
    @Mock
    private BillingRepositoryPort billingRepositoryPort;

    @InjectMocks
    private GetAllByUserImpl useCase;

    @Test
    @DisplayName("Should get all registrations by user successfully")
    void shouldGetAllByUserSuccessfully() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        Registration registration = new Registration();
        registration.setId(registrationId);

        Billing billing = new Billing();
        billing.setId(billingId);
        billing.setRegistrationId(registrationId);

        Page<Registration> pageResult = new PageImpl<>(List.of(registration));

        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(registrationRepositoryPort.findAllByUserId(userId, page, size)).thenReturn(pageResult);
        when(billingRepositoryPort.findAllByRegistrationIds(List.of(registrationId))).thenReturn(List.of(billing));

        // ACT
        Page<RegistrationWithBilling> result = useCase.execute(userId, page, size);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(registrationId, result.getContent().getFirst().registration().getId());
        assertEquals(billingId, result.getContent().getFirst().billingId());
        verify(registrationRepositoryPort).findAllByUserId(userId, page, size);
        verify(billingRepositoryPort).findAllByRegistrationIds(List.of(registrationId));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        when(userRepositoryPort.existsById(userId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(userId, 0, 10));
    }
}
