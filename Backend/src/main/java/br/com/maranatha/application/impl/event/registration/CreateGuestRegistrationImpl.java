package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.port.in.event.registration.*;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.application.port.in.user.UpdateUserCommand;
import br.com.maranatha.application.port.in.user.UpdateUserUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public class CreateGuestRegistrationImpl implements CreateGuestRegistrationUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final CreateRegistrationUseCase createRegistrationUseCase;
    private final BillingRepositoryPort billingRepositoryPort;

    public CreateGuestRegistrationImpl(
            RegistrationRepositoryPort registrationRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            CreateUserUseCase createUserUseCase,
            UpdateUserUseCase updateUserUseCase,
            CreateRegistrationUseCase createRegistrationUseCase,
            BillingRepositoryPort billingRepositoryPort
    ) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.createRegistrationUseCase = createRegistrationUseCase;
        this.billingRepositoryPort = billingRepositoryPort;
    }

    @Override
    @Transactional
    public CreateRegistrationOutput execute(CreateGuestRegistrationCommand command) {
        User user = userRepositoryPort.findByEmail(command.email()).orElse(null);

        Optional<CreateRegistrationOutput> existingOutput = checkExistingRegistration(user, command.eventId());
        if (existingOutput.isPresent()) {
            return existingOutput.get();
        }

        if (user != null) {
            boolean hasCpf = user.getCpf() != null && !user.getCpf().isBlank();
            boolean hasPhone = user.getPhone() != null && !user.getPhone().isBlank();

            return createRegistrationUseCase.execute(
                    new CreateRegistrationCommand(
                            command.eventId(),
                            command.ticketId(),
                            user.getId(),
                            command.accessCode(),
                            hasCpf ? user.getCpf() : command.cpf(),
                            hasPhone ? user.getPhone() : command.phone(),
                            command.billingMethod()
                    ));
        }

        User createdUser = createUserUseCase.execute(
                new CreateUserCommand(
                        command.fullName(),
                        command.email(),
                        command.password()
                )
        );

        updateUserUseCase.execute(
                new UpdateUserCommand(
                        createdUser.getId(),
                        null,
                        null,
                        null,
                        command.phone(),
                        command.cpf()
                ));

        return createRegistrationUseCase.execute(
                new CreateRegistrationCommand(
                        command.eventId(),
                        command.ticketId(),
                        createdUser.getId(),
                        command.accessCode(),
                        command.cpf(),
                        command.phone(),
                        command.billingMethod()
                ));
    }

    private Optional<CreateRegistrationOutput> checkExistingRegistration(User user, UUID eventId) {
        if (user == null) {
            return Optional.empty();
        }

        Optional<Registration> existingOpt = registrationRepositoryPort.findByUserIdAndEventId(user.getId(), eventId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Registration existing = existingOpt.get();
        if (existing.getStatus() == BillingStatus.PENDING) {
            UUID billingId = billingRepositoryPort.findByRegistrationId(existing.getId())
                    .map(Billing::getId)
                    .orElse(null);
            return Optional.of(new CreateRegistrationOutput(existing, billingId));
        }

        if (existing.getStatus() != BillingStatus.CANCELED && existing.getStatus() != BillingStatus.REFUNDED) {
            throw new BusinessRuleException("User is already registered for this event");
        }

        return Optional.empty();
    }
}