package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.application.utils.QRCodeGeneratorUtil;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenerateRegistrationQRCodeImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private QRCodeGeneratorUtil qrCodeGeneratorUtil;
    @Mock
    private CryptoUtil cryptoUtil;

    @InjectMocks
    private GenerateRegistrationQRCodeImpl useCase;

    @Test
    @DisplayName("Should generate QR Code successfully for owner")
    void shouldGenerateQRCodeSuccessfully() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setUserId(userId);
        registration.setStatus(BillingStatus.PAID);

        String signature = "valid-sig";
        byte[] fakeImage = new byte[]{1, 2, 3};

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));
        when(cryptoUtil.generateSignature(regId.toString())).thenReturn(signature);
        when(qrCodeGeneratorUtil.generateQRCode(anyString(), anyInt(), anyInt())).thenReturn(fakeImage);

        // ACT
        byte[] result = useCase.execute(regId, userId);

        // ASSERT
        assertArrayEquals(fakeImage, result);
        verify(qrCodeGeneratorUtil).generateQRCode(contains(regId.toString()), anyInt(), anyInt());
        verify(qrCodeGeneratorUtil).generateQRCode(contains(signature), anyInt(), anyInt());
    }

    @Test
    @DisplayName("Should throw ForbiddenAccessException when requester is not the owner")
    void shouldThrowExceptionWhenNotOwner() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setUserId(userId);
        registration.setStatus(BillingStatus.PAID); // Must be PAID to bypass status check

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));

        // ACT & ASSERT
        assertThrows(ForbiddenAccessException.class, () -> useCase.execute(regId, otherUserId));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when registration is not paid")
    void shouldThrowExceptionWhenNotPaid() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setUserId(userId);
        registration.setStatus(BillingStatus.PENDING);

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(regId, userId));
    }

    @Test
    @DisplayName("Should throw ForbiddenAccessException before billing status check for non-owner")
    void shouldThrowForbiddenBeforeBillingStatusValidationForNonOwner() {
        UUID regId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setUserId(ownerId);
        registration.setStatus(BillingStatus.PENDING);

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));

        assertThrows(ForbiddenAccessException.class, () -> useCase.execute(regId, otherUserId));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when registration not found")
    void shouldThrowExceptionWhenNotFound() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        UUID requesterUserId = UUID.randomUUID();

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class,
                () -> useCase.execute(regId, requesterUserId));
    }
}
