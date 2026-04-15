package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CheckInRegistrationUseCase;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.domain.model.Registration;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CheckInRegistrationImpl implements CheckInRegistrationUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final CryptoUtil cryptoUtil;

    private static final String REGEX = "\\.";

    public CheckInRegistrationImpl(RegistrationRepositoryPort registrationRepositoryPort, CryptoUtil cryptoUtil) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.cryptoUtil = cryptoUtil;
    }

    @Override
    @Transactional
    public Registration execute(String registrationCode) {

        if (registrationCode.isBlank() || !registrationCode.contains(".")) {
            throw new BusinessRuleException("QR Code is invalid or missing");
        }

        String[] parts = registrationCode.split(REGEX);

        if (parts.length != 2) {
            throw new BusinessRuleException("Invalid QR Code");
        }

        String uuidStr = parts[0].trim();
        String signature = parts[1].trim();

        if(!cryptoUtil.isValid(uuidStr, signature)){
            throw new BusinessRuleException("Invalid QR Code");
        }

        UUID registrationId;

        try {
            registrationId = UUID.fromString(uuidStr);
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Invalid registration code");
        }

        Registration registration = registrationRepositoryPort.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration", registrationId));

        registration.performCheckIn();

        return registrationRepositoryPort.save(registration);
    }
}
