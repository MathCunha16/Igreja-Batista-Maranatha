package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckInRegistrationImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private CryptoUtil cryptoUtil;

    @InjectMocks
    private CheckInRegistrationImpl useCase;

    @Test
    @DisplayName("Should perform check-in successfully")
    void shouldPerformCheckInSuccessfully() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        String signature = "valid-hash";
        String code = regId + "." + signature;

        Registration registration = new Registration();
        registration.setId(regId);
        registration.setStatus(PaymentStatus.PAID);
        registration.setCheckInTime(null);

        when(cryptoUtil.isValid(regId.toString(), signature)).thenReturn(true);
        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Registration result = useCase.execute(code);

        // ASSERT
        assertNotNull(result);
        assertNotNull(result.getCheckInTime());
        verify(registrationRepositoryPort).save(registration);
    }

    @Test
    @DisplayName("Should throw BusinessRuleException for invalid code format")
    void shouldThrowExceptionForInvalidFormat() {
        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute("invalid-code-no-dot"));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException for invalid signature")
    void shouldThrowExceptionForInvalidSignature() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        String code = regId + ".wrong-hash";
        when(cryptoUtil.isValid(anyString(), anyString())).thenReturn(false);

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(code));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException if registration already checked in")
    void shouldThrowExceptionIfAlreadyCheckedIn() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        String signature = "valid-hash";
        String code = regId + "." + signature;

        Registration registration = new Registration();
        registration.setId(regId);
        registration.setStatus(PaymentStatus.PAID);
        registration.setCheckInTime(java.time.LocalDateTime.now()); // Already checked in

        when(cryptoUtil.isValid(regId.toString(), signature)).thenReturn(true);
        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(code));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException if registration not paid")
    void shouldThrowExceptionIfNotPaid() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        String signature = "valid-hash";
        String code = regId + "." + signature;

        Registration registration = new Registration();
        registration.setId(regId);
        registration.setStatus(PaymentStatus.PENDING);

        when(cryptoUtil.isValid(regId.toString(), signature)).thenReturn(true);
        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(code));
    }
}
