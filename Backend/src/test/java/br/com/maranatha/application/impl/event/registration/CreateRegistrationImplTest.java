package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ExternalServiceException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationCommand;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationOutput;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.external.billing.CustomerPort;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.EventTicket;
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

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateRegistrationImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private UserRepositoryPort userRepositoryPort;
    @Mock
    private BillingRepositoryPort billingRepositoryPort;
    @Mock
    private CustomerPort customerPort;
    @Mock
    private BillingPort billingPort;

    @InjectMocks
    private CreateRegistrationImpl useCase;

    private static final String VALID_CPF = "12345678909";
    private static final String VALID_PHONE = "11999999999";

    @Test
    @DisplayName("Should create a paid registration by saving the registration before billing")
    void shouldCreatePaidRegistrationSuccessfully() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(billingPort.createBilling(any(Billing.class), any())).thenReturn("asaas-billing-id");
        when(billingRepositoryPort.save(any(Billing.class))).thenAnswer(invocation -> {
            Billing billing = invocation.getArgument(0);
            billing.setId(billingId);
            return billing;
        });

        CreateRegistrationOutput output = useCase.execute(command);

        assertNotNull(output);
        assertNotNull(output.registration());
        assertEquals(eventId, output.registration().getEventId());
        assertEquals(BillingStatus.PENDING, output.registration().getStatus());
        assertEquals(billingId, output.billingId());
        assertEquals(51, ticket.getQuantitySold());

        verify(registrationRepositoryPort).save(any(Registration.class));
        verify(billingRepositoryPort).save(any(Billing.class));
        verify(eventTicketRepositoryPort).save(ticket);
    }

    @Test
    @DisplayName("Should create a free registration without billing")
    void shouldCreateFreeRegistrationSuccessfully() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, null, null, null
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.ZERO);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(10);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateRegistrationOutput output = useCase.execute(command);

        assertEquals(BillingStatus.PAID, output.registration().getStatus());
        assertNull(output.billingId());
        verify(billingRepositoryPort, never()).save(any(Billing.class));
        verify(customerPort, never()).createCustomer(any(User.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event does not exist")
    void shouldThrowWhenEventDoesNotExist() {
        UUID eventId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, UUID.randomUUID(), UUID.randomUUID(), null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should compensate billing when local persistence fails after Asaas creation")
    void shouldCompensateBillingWhenBillingSaveFails() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(billingPort.createBilling(any(Billing.class), any())).thenReturn("asaas-billing-id");
        when(billingRepositoryPort.save(any(Billing.class))).thenThrow(new RuntimeException("db error"));

        ExternalServiceException exception = assertThrows(ExternalServiceException.class, () -> useCase.execute(command));

        assertInstanceOf(RuntimeException.class, exception.getCause());
        verify(billingPort).deleteBilling("asaas-billing-id");
        verify(customerPort).deleteCustomer("asaas-customer-id");
        verify(eventTicketRepositoryPort, never()).save(ticket);
        verify(userRepositoryPort).save(user);
    }

    @Test
    @DisplayName("Should not compensate when Asaas billing creation fails")
    void shouldNotCompensateWhenExternalBillingCreationFails() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(billingPort.createBilling(any(Billing.class), any())).thenThrow(new RuntimeException("asaas error"));

        assertThrows(ExternalServiceException.class, () -> useCase.execute(command));

        verify(billingPort, never()).deleteBilling(any());
        verify(customerPort, never()).deleteCustomer(any());
        verify(billingRepositoryPort, never()).save(any(Billing.class));
        verify(eventTicketRepositoryPort, never()).save(ticket);
    }

    @Test
    @DisplayName("Should compensate customer when registration save fails before billing creation")
    void shouldCompensateCustomerWhenRegistrationSaveFailsBeforeBillingCreation() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(registrationRepositoryPort.save(any(Registration.class))).thenThrow(new RuntimeException("registration error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> useCase.execute(command));

        assertEquals("registration error", exception.getMessage());
        verify(customerPort).deleteCustomer("asaas-customer-id");
        verify(billingPort, never()).createBilling(any(Billing.class), any());
        verify(billingPort, never()).deleteBilling(any());
    }

    @Test
    @DisplayName("Should not compensate existing customer when local failure happens")
    void shouldNotCompensateExistingCustomerWhenLocalFailureHappens() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);
        user.setAsaasCustomerId("existing-customer-id");
        user.setCpf(VALID_CPF);
        user.setPhone(VALID_PHONE);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(registrationRepositoryPort.save(any(Registration.class))).thenThrow(new RuntimeException("registration error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> useCase.execute(command));

        assertEquals("registration error", exception.getMessage());
        verify(customerPort, never()).createCustomer(any(User.class));
        verify(customerPort, never()).deleteCustomer(any());
    }

    @Test
    @DisplayName("Should preserve original exception when compensation fails")
    void shouldPreserveOriginalExceptionWhenCompensationFails() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(billingPort.createBilling(any(Billing.class), any())).thenReturn("asaas-billing-id");
        when(billingRepositoryPort.save(any(Billing.class))).thenThrow(new RuntimeException("db error"));
        org.mockito.Mockito.doThrow(new RuntimeException("billing compensation error")).when(billingPort).deleteBilling("asaas-billing-id");
        org.mockito.Mockito.doThrow(new RuntimeException("customer compensation error")).when(customerPort).deleteCustomer("asaas-customer-id");

        ExternalServiceException exception = assertThrows(ExternalServiceException.class, () -> useCase.execute(command));

        assertEquals("Error completing registration after creating billing.", exception.getMessage());
        assertInstanceOf(RuntimeException.class, exception.getCause());
        assertEquals("java.lang.RuntimeException: db error", exception.getCause().getMessage());
        verify(billingPort).deleteBilling("asaas-billing-id");
        verify(customerPort).deleteCustomer("asaas-customer-id");
        verify(userRepositoryPort).save(user);
    }

    @Test
    @DisplayName("Should preserve original exception when customer compensation fails before billing creation")
    void shouldPreserveOriginalExceptionWhenCustomerCompensationFailsBeforeBillingCreation() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(false);
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(registrationRepositoryPort.save(any(Registration.class))).thenThrow(new RuntimeException("registration error"));
        org.mockito.Mockito.doThrow(new RuntimeException("customer compensation error")).when(customerPort).deleteCustomer("asaas-customer-id");

        RuntimeException exception = assertThrows(RuntimeException.class, () -> useCase.execute(command));

        assertEquals("registration error", exception.getMessage());
        verify(customerPort).deleteCustomer("asaas-customer-id");
        verify(billingPort, never()).deleteBilling(any());
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when CPF already exists for another user")
    void shouldThrowWhenCpfAlreadyExists() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));
        verify(registrationRepositoryPort, never()).save(any(Registration.class));
        verify(customerPort, never()).createCustomer(any(User.class));
        verify(billingPort, never()).createBilling(any(Billing.class), any());
        verify(eventTicketRepositoryPort, never()).save(ticket);
    }

    @Test
    @DisplayName("Should allow paid registration when CPF already belongs to the same user")
    void shouldAllowPaidRegistrationWhenUserAlreadyHasSameCpf() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID billingId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, BillingMethod.PIX
        );

        User user = new User();
        user.setId(userId);
        user.setCpf(VALID_CPF);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");
        when(billingPort.createBilling(any(Billing.class), any())).thenReturn("asaas-billing-id");
        when(billingRepositoryPort.save(any(Billing.class))).thenAnswer(invocation -> {
            Billing billing = invocation.getArgument(0);
            billing.setId(billingId);
            return billing;
        });

        CreateRegistrationOutput output = useCase.execute(command);

        assertNotNull(output);
        assertEquals(billingId, output.billingId());
        verify(userRepositoryPort, never()).existsByCpf(VALID_CPF);
        verify(userRepositoryPort).save(user);
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when payment method is invalid for paid events")
    void shouldThrowWhenBillingMethodIsInvalid() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        CreateRegistrationCommand command = new CreateRegistrationCommand(
                eventId, ticketId, userId, null, VALID_CPF, VALID_PHONE, null
        );

        User user = new User();
        user.setId(userId);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.findByUserIdAndEventId(userId, eventId)).thenReturn(Optional.empty());
        when(userRepositoryPort.existsByCpf(VALID_CPF)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerPort.createCustomer(any(User.class))).thenReturn("asaas-customer-id");

        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
        verify(customerPort).deleteCustomer("asaas-customer-id");
        verify(billingPort, never()).deleteBilling(any());
        verify(billingPort, never()).createBilling(any(Billing.class), any());
        verify(userRepositoryPort).save(user);
    }

}
