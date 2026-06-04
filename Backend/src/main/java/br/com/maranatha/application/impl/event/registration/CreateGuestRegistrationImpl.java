package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.port.in.event.registration.*;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.application.port.in.user.UpdateUserCommand;
import br.com.maranatha.application.port.in.user.UpdateUserUseCase;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

public class CreateGuestRegistrationImpl implements CreateGuestRegistrationUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final CreateRegistrationUseCase createRegistrationUseCase;

    public CreateGuestRegistrationImpl(RegistrationRepositoryPort registrationRepositoryPort, UserRepositoryPort userRepositoryPort, CreateUserUseCase createUserUseCase, UpdateUserUseCase updateUserUseCase, CreateRegistrationUseCase createRegistrationUseCase) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.createRegistrationUseCase = createRegistrationUseCase;
    }

    @Override
    @Transactional
    public CreateRegistrationOutput execute(CreateGuestRegistrationCommand command) {

        User user = userRepositoryPort.findByEmail(command.email())
                .orElse(null);

        if (user != null) { // Fail fast verification (The main registration creation use case will handle it anyway)
            registrationRepositoryPort.findByUserIdAndEventId(user.getId(), command.eventId())
                    .ifPresent(registration -> {
                        if (registration.getStatus() != BillingStatus.CANCELED
                                && registration.getStatus() != BillingStatus.REFUNDED) {
                            throw new BusinessRuleException("User is already registered for this event");
                        }
                    });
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

        // User does not exist, create a new one (this use case will handle email sending, password-encrypt, etc...)
        User createdUser = createUserUseCase.execute(
                new CreateUserCommand(
                        command.fullName(),
                        command.email(),
                        command.password()
                )
        );

        updateUserUseCase.execute( // Saves the user CPF and Phone number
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

}

