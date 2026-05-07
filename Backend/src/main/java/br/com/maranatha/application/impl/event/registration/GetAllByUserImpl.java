package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.GetAllByUserUseCase;
import br.com.maranatha.application.port.in.event.registration.RegistrationWithBilling;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class GetAllByUserImpl implements GetAllByUserUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final BillingRepositoryPort billingRepositoryPort;

    public GetAllByUserImpl(RegistrationRepositoryPort registrationRepositoryPort, UserRepositoryPort userRepositoryPort, BillingRepositoryPort billingRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.billingRepositoryPort = billingRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistrationWithBilling> execute(UUID userId, int page, int size) {

        if(!userRepositoryPort.existsById(userId)){
            throw new ResourceNotFoundException("User", userId);
        }

        Page<Registration> registrations = registrationRepositoryPort.findAllByUserId(userId, page, size);

        List<UUID> registrationIds = registrations.stream()
                .map(Registration::getId)
                .toList();

        Map<UUID, UUID> billingIdsByRegistrationId = billingRepositoryPort.findAllByRegistrationIds(registrationIds)
                .stream()
                .collect(Collectors.toMap(Billing::getRegistrationId, Billing::getId));

        return registrations.map(registration -> new RegistrationWithBilling(
                registration,
                billingIdsByRegistrationId.get(registration.getId())
        ));
    }
}
