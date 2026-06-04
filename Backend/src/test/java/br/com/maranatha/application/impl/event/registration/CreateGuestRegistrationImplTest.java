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
import br.com.maranatha.domain.model.enums.BillingMethod;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateGuestRegistrationImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private CreateUserUseCase createUserUseCase;

    @Mock
    private UpdateUserUseCase updateUserUseCase;

    @Mock
    private CreateRegistrationUseCase createRegistrationUseCase;

    @Mock
    private BillingRepositoryPort billingRepositoryPort;

    @InjectMocks
    private CreateGuestRegistrationImpl useCase;

    private static final String EMAIL = "guest@example.com";
    private static final String FULL_NAME = "John Doe";
    private static final String PASSWORD = "password123";
    private static final String CPF = "12345678909";
    private static final String PHONE = "11999999999";

    @Test
    @DisplayName("Should throw BusinessRuleException when user already has an active registration for the event")
    void shouldThrowExceptionWhenUserAlreadyHasActiveRegistration() {
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        CreateGuestRegistrationCommand command = new CreateGuestRegistrationCommand(
                eventId, ticketId, FULL_NAME, EMAIL, PASSWORD, CPF, PHONE, null, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);
        user.setEmail(EMAIL);

        Registration activeRegistration = new Registration();
        activeRegistration.setStatus(BillingStatus.PAID); // Active registration (PAID)

        when(userRepositoryPort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.of(activeRegistration));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
        assertEquals("User is already registered for this event", exception.getMessage());

        verify(createRegistrationUseCase, never()).execute(any());
        verify(createUserUseCase, never()).execute(any());
        verify(updateUserUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("Should return existing registration output when user already has a pending registration")
    void shouldReturnExistingBillingWhenUserHasPendingRegistration() {
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        CreateGuestRegistrationCommand command = new CreateGuestRegistrationCommand(
                eventId, ticketId, FULL_NAME, EMAIL, PASSWORD, CPF, PHONE, null, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);
        user.setEmail(EMAIL);

        Registration pendingRegistration = new Registration();
        pendingRegistration.setId(registrationId);
        pendingRegistration.setStatus(BillingStatus.PENDING); // Pending registration

        Billing billing = new Billing();
        billing.setId(billingId);

        when(userRepositoryPort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.of(pendingRegistration));
        when(billingRepositoryPort.findByRegistrationId(registrationId)).thenReturn(Optional.of(billing));

        CreateRegistrationOutput result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(pendingRegistration, result.registration());
        assertEquals(billingId, result.billingId());

        verify(createRegistrationUseCase, never()).execute(any());
        verify(createUserUseCase, never()).execute(any());
        verify(updateUserUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("Should successfully register when user has a canceled registration for the event")
    void shouldRegisterSuccessfullyWhenPreviousRegistrationIsCanceled() {
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        CreateGuestRegistrationCommand command = new CreateGuestRegistrationCommand(
                eventId, ticketId, FULL_NAME, EMAIL, PASSWORD, CPF, PHONE, null, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);
        user.setEmail(EMAIL);

        Registration canceledRegistration = new Registration();
        canceledRegistration.setStatus(BillingStatus.CANCELED); // Canceled registration

        Registration registration = new Registration();
        registration.setId(registrationId);

        CreateRegistrationOutput expectedOutput = new CreateRegistrationOutput(registration, billingId);

        when(userRepositoryPort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.of(canceledRegistration));
        when(createRegistrationUseCase.execute(any(CreateRegistrationCommand.class))).thenReturn(expectedOutput);

        CreateRegistrationOutput result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(registrationId, result.registration().getId());
        assertEquals(billingId, result.billingId());

        verify(createUserUseCase, never()).execute(any());
        verify(updateUserUseCase, never()).execute(any());
        verify(createRegistrationUseCase).execute(any(CreateRegistrationCommand.class));
    }

    @Test
    @DisplayName("Should successfully register when user already exists but does not have a registration for the event")
    void shouldRegisterSuccessfullyWhenUserExistsWithoutRegistration() {
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        CreateGuestRegistrationCommand command = new CreateGuestRegistrationCommand(
                eventId, ticketId, FULL_NAME, EMAIL, PASSWORD, CPF, PHONE, null, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);
        user.setEmail(EMAIL);

        Registration registration = new Registration();
        registration.setId(registrationId);

        CreateRegistrationOutput expectedOutput = new CreateRegistrationOutput(registration, billingId);

        when(userRepositoryPort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(createRegistrationUseCase.execute(any(CreateRegistrationCommand.class))).thenReturn(expectedOutput);

        CreateRegistrationOutput result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(registrationId, result.registration().getId());
        assertEquals(billingId, result.billingId());

        verify(createUserUseCase, never()).execute(any());
        verify(updateUserUseCase, never()).execute(any());
        verify(createRegistrationUseCase).execute(any(CreateRegistrationCommand.class));
    }

    @Test
    @DisplayName("Should create user and register successfully when user does not exist")
    void shouldCreateUserAndRegisterSuccessfullyWhenUserDoesNotExist() {
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        CreateGuestRegistrationCommand command = new CreateGuestRegistrationCommand(
                eventId, ticketId, FULL_NAME, EMAIL, PASSWORD, CPF, PHONE, null, BillingMethod.PIX
        );

        User createdUser = new User();
        createdUser.setId(userId);
        createdUser.setEmail(EMAIL);

        Registration registration = new Registration();
        registration.setId(registrationId);

        CreateRegistrationOutput expectedOutput = new CreateRegistrationOutput(registration, billingId);

        when(userRepositoryPort.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(createUserUseCase.execute(any(CreateUserCommand.class))).thenReturn(createdUser);
        when(updateUserUseCase.execute(any(UpdateUserCommand.class))).thenReturn(createdUser);
        when(createRegistrationUseCase.execute(any(CreateRegistrationCommand.class))).thenReturn(expectedOutput);

        CreateRegistrationOutput result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(registrationId, result.registration().getId());
        assertEquals(billingId, result.billingId());

        verify(createUserUseCase).execute(argThat(cmd ->
                cmd.fullName().equals(FULL_NAME) &&
                cmd.email().equals(EMAIL) &&
                cmd.password().equals(PASSWORD)
        ));

        verify(updateUserUseCase).execute(argThat(cmd ->
                cmd.requesterId().equals(userId) &&
                cmd.phone().equals(PHONE) &&
                cmd.cpf().equals(CPF)
        ));

        verify(createRegistrationUseCase).execute(argThat(cmd ->
                cmd.eventId().equals(eventId) &&
                cmd.ticketId().equals(ticketId) &&
                cmd.userId().equals(userId) &&
                cmd.cpf().equals(CPF) &&
                cmd.phone().equals(PHONE) &&
                cmd.billingMethod().equals(BillingMethod.PIX)
        ));
    }

    @Test
    @DisplayName("Should successfully register and reuse existing user's CPF and phone as truth source")
    void shouldRegisterSuccessfullyAndReuseExistingUserCpfAndPhone() {
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        // Guest form sends different CPF and Phone
        CreateGuestRegistrationCommand command = new CreateGuestRegistrationCommand(
                eventId, ticketId, FULL_NAME, EMAIL, PASSWORD, "99999999999", "99999999999", null, BillingMethod.PIX
        );

        // User already has a valid CPF and Phone in DB
        User user = new User();
        user.setId(userId);
        user.setEmail(EMAIL);
        user.setCpf(CPF);
        user.setPhone(PHONE);

        Registration registration = new Registration();
        registration.setId(registrationId);

        CreateRegistrationOutput expectedOutput = new CreateRegistrationOutput(registration, billingId);

        when(userRepositoryPort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(createRegistrationUseCase.execute(any(CreateRegistrationCommand.class))).thenReturn(expectedOutput);

        CreateRegistrationOutput result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(registrationId, result.registration().getId());

        // Verify that the repository data (CPF and PHONE) was sent to the UseCase, not the command inputs
        verify(createRegistrationUseCase).execute(argThat(cmd ->
                cmd.eventId().equals(eventId) &&
                cmd.ticketId().equals(ticketId) &&
                cmd.userId().equals(userId) &&
                cmd.cpf().equals(CPF) &&
                cmd.phone().equals(PHONE) &&
                cmd.billingMethod().equals(BillingMethod.PIX)
        ));
    }
}
