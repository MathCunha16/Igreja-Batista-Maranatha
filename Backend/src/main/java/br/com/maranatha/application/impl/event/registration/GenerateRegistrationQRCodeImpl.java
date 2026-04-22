package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.GenerateRegistrationQRCodeUseCase;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.application.utils.QRCodeGeneratorUtil;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GenerateRegistrationQRCodeImpl implements GenerateRegistrationQRCodeUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final QRCodeGeneratorUtil qrCodeGeneratorUtil;
    private final CryptoUtil cryptoUtil;

    private static final int QR_CODE_WIDTH_SIZE = 300;
    private static final int QR_CODE_HEIGHT_SIZE = 300;

    public GenerateRegistrationQRCodeImpl(RegistrationRepositoryPort registrationRepositoryPort, QRCodeGeneratorUtil qrCodeGeneratorUtil, CryptoUtil cryptoUtil) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.qrCodeGeneratorUtil = qrCodeGeneratorUtil;
        this.cryptoUtil = cryptoUtil;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] execute(UUID registrationId, UUID requesterUserId) {

        Registration registration = registrationRepositoryPort.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration", registrationId));

        if (!requesterUserId.equals(registration.getUserId())){
            throw new ForbiddenAccessException("You are not allowed to access this resource");
        }

        if(registration.getStatus() != BillingStatus.PAID){
            throw new BusinessRuleException("Registration not paid");
        }

        String signature = cryptoUtil.generateSignature(registrationId.toString());
        String qrCodeData = registrationId.toString() + "." + signature;

        return qrCodeGeneratorUtil.generateQRCode(qrCodeData, QR_CODE_WIDTH_SIZE, QR_CODE_HEIGHT_SIZE);
    }
}
