package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ExternalServiceException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationCommand;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationOutput;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationUseCase;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.external.billing.CustomerPort;
import br.com.maranatha.application.port.out.persistence.*;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public class CreateRegistrationImpl implements CreateRegistrationUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final BillingRepositoryPort billingRepositoryPort;
    private final CustomerPort customerPort; // Used for Asaas customer creation
    private final BillingPort billingPort;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(CreateRegistrationImpl.class);

    public CreateRegistrationImpl(RegistrationRepositoryPort registrationRepositoryPort,
                                  EventTicketRepositoryPort eventTicketRepositoryPort,
                                  EventRepositoryPort eventRepositoryPort,
                                  UserRepositoryPort userRepositoryPort,
                                  BillingRepositoryPort billingRepositoryPort,
                                  CustomerPort customerPort,
                                  BillingPort billingPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.billingRepositoryPort = billingRepositoryPort;
        this.customerPort = customerPort;
        this.billingPort = billingPort;
    }

    @Override
    @Transactional
    public CreateRegistrationOutput execute(CreateRegistrationCommand command) {
        validateEventExists(command.eventId());
        User user = getUser(command.userId());
        EventTicket ticket = getTicket(command.ticketId(), command.eventId());

        boolean isPaid = isPaidEvent(ticket.getPrice());
        CustomerContext customerContext = null;

        if (isPaid) {
            customerContext = ensureAsaasCustomer(user, command);
        }

        try {
            Registration registration = handleRegistrationConstraints(user.getId(), ticket, command.accessCode(), isPaid);
            Registration savedRegistration = registrationRepositoryPort.save(registration);

            Billing billing = null;
            String externalTransactionId;

            if (isPaid) {
                billing = buildBilling(command.billingMethod(), savedRegistration.getPricePaid(), savedRegistration.getId());
                externalTransactionId = createExternalBilling(billing, customerContext.asaasCustomerId());
                logger.info("Created Asaas billing '{}' for registration '{}'.", externalTransactionId, savedRegistration.getId());
                billing.setExternalTransactionId(externalTransactionId);

                try {
                    billing = saveBilling(billing);
                } catch (Exception e) {
                    throw new ExternalBillingCreatedException(externalTransactionId, e);
                }
            }

            updateTicketStock(ticket);
            billingRepositoryPort.flush();

            UUID billingId = (billing != null) ? billing.getId() : null;
            return new CreateRegistrationOutput(savedRegistration, billingId);
        } catch (Exception e) {
            if (isPaid) {
                RuntimeException compensatedException = compensatePaidFlow(customerContext, e);
                if (compensatedException != null) {
                    throw compensatedException;
                }
            }

            if (e instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new RuntimeException(e);
        }
    }

    private void validateEventExists(UUID eventId) {
        if (!eventRepositoryPort.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", eventId);
        }
    }

    private Billing buildBilling(BillingMethod billingMethod, BigDecimal amount, UUID registrationId) {

        if (billingMethod == null || !billingMethod.equals(BillingMethod.PIX)) {
            throw new BusinessRuleException("Invalid Payment Method");
        }

        Billing billing = new Billing();
        billing.setId(UUID.randomUUID());
        billing.setStatus(BillingStatus.PENDING);
        billing.setRegistrationId(registrationId);
        billing.setBillingMethod(billingMethod);
        billing.setAmount(amount);
        billing.setDueDate(LocalDate.now().plusDays(7));
        billing.setCreatedAt(LocalDateTime.now());
        return billing;
    }

    private String createExternalBilling(Billing billing, String asaasCustomerId) {
        try {
            return billingPort.createBilling(billing, asaasCustomerId);
        } catch (Exception e) {
            logger.error("Error trying to create billing on Asaas.", e);
            throw new ExternalServiceException("Error trying to create billing on Asaas.");
        }
    }

    private Billing saveBilling(Billing billing) {
        return billingRepositoryPort.save(billing);
    }

    private RuntimeException compensatePaidFlow(CustomerContext customerContext, Exception originalException) {
        if (originalException instanceof ExternalServiceException externalServiceException) {
            return externalServiceException;
        }

        String externalTransactionId = extractExternalTransactionId(originalException);
        if (externalTransactionId != null) {
            logger.error("Error completing local registration flow after creating Asaas billing '{}'. Starting compensation.", externalTransactionId, originalException);
            compensateBillingDeletion(externalTransactionId);
            compensateCustomerDeletion(customerContext);
            return new ExternalServiceException("Error completing registration after creating billing.", originalException);
        }

        logger.error("Error completing paid registration flow before billing persistence finished. Starting customer compensation.", originalException);
        compensateCustomerDeletion(customerContext);
        return null;
    }

    private String extractExternalTransactionId(Exception exception) {
        if (exception instanceof ExternalBillingCreatedException externalBillingCreatedException) {
            return externalBillingCreatedException.externalTransactionId();
        }
        return null;
    }

    private void compensateBillingDeletion(String externalTransactionId) {
        logger.info("Attempting to compensate Asaas billing deletion for '{}'.", externalTransactionId);
        try {
            billingPort.deleteBilling(externalTransactionId);
            logger.info("Compensated Asaas billing deletion for '{}'.", externalTransactionId);
        } catch (Exception compensationException) {
            logger.error("Failed to compensate Asaas billing deletion for '{}'.", externalTransactionId, compensationException);
        }
    }

    private void compensateCustomerDeletion(CustomerContext customerContext) {
        if (customerContext == null || !customerContext.createdNow()) {
            logger.info("Skipping Asaas customer compensation because no new customer was created in this flow.");
            return;
        }

        logger.info("Attempting to compensate Asaas customer deletion for '{}'.", customerContext.asaasCustomerId());
        try {
            customerPort.deleteCustomer(customerContext.asaasCustomerId());
            logger.info("Compensated Asaas customer deletion for '{}'.", customerContext.asaasCustomerId());
        } catch (Exception compensationException) {
            logger.error("Failed to compensate Asaas customer deletion for '{}'.", customerContext.asaasCustomerId(), compensationException);
        }
    }

    private record CustomerContext(String asaasCustomerId, boolean createdNow) {
    }

    private static final class ExternalBillingCreatedException extends RuntimeException {
        private final String externalTransactionId;

        private ExternalBillingCreatedException(String externalTransactionId, Throwable cause) {
            super(cause);
            this.externalTransactionId = externalTransactionId;
        }

        private String externalTransactionId() {
            return externalTransactionId;
        }
    }

    private User getUser(UUID userId) {
        return userRepositoryPort.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private EventTicket getTicket(UUID ticketId, UUID eventId) {
        return eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event Ticket", ticketId));
    }

    private CustomerContext ensureAsaasCustomer(User user, CreateRegistrationCommand command) {
        String finalCpf = (user.getCpf() != null && !user.getCpf().isBlank()) ? user.getCpf() : command.cpf();
        String finalPhone = (user.getPhone() != null && !user.getPhone().isBlank()) ? user.getPhone() : command.phone();

        if (finalCpf == null || finalCpf.isBlank()) {
            throw new BusinessRuleException("CPF is required for paid events");
        }

        boolean shouldValidateCpfOwnership = user.getCpf() == null || user.getCpf().isBlank();
        if (shouldValidateCpfOwnership && userRepositoryPort.existsByCpf(finalCpf)) {
            throw new ResourceAlreadyExistsException("User", "CPF", finalCpf);
        }

        boolean updated = updateProfileIfNecessary(user, finalCpf, finalPhone);
        boolean createdNow = false;

        if (user.getAsaasCustomerId() == null || user.getAsaasCustomerId().isBlank()) {
            user.setAsaasCustomerId(customerPort.createCustomer(user));
            updated = true;
            createdNow = true;
        }

        if (updated) {
            user.setUpdatedAt(LocalDateTime.now());
            userRepositoryPort.save(user);
        }

        return new CustomerContext(user.getAsaasCustomerId(), createdNow);
    }

    private boolean updateProfileIfNecessary(User user, String cpf, String phone) {
        boolean updated = false;
        if (user.getCpf() == null || user.getCpf().isBlank()) {
            user.setCpf(cpf);
            updated = true;
        }
        if (phone != null && (user.getPhone() == null || user.getPhone().isBlank())) {
            user.setPhone(phone);
            updated = true;
        }
        return updated;
    }

    private Registration handleRegistrationConstraints(UUID userId, EventTicket ticket, String accessCode, boolean isPaid) {
        Optional<Registration> existingOpt = registrationRepositoryPort.findByUserIdAndEventId(userId, ticket.getEventId());

        if (existingOpt.isPresent()) {
            Registration existing = existingOpt.get();
            if (existing.getStatus() != BillingStatus.CANCELED && existing.getStatus() != BillingStatus.REFUNDED) {
                throw new BusinessRuleException("User is already registered for this event");
            }

            // Reusing a canceled/refunded registration
            return prepareRegistration(existing, ticket, isPaid);
        }

        if (!ticket.isActive()) {
            throw new BusinessRuleException("This ticket is no longer active");
        }

        if (ticket.getQuantitySold() >= ticket.getQuantityTotal()) {
            throw new BusinessRuleException("This ticket is sold out");
        }

        if (ticket.isRequiresAccessCode() && isInvalidAccessCode(ticket, accessCode)) {
            throw new BusinessRuleException("Invalid or missing access code for this ticket type");
        }

        return createNewRegistration(userId, ticket, isPaid);
    }

    private boolean isInvalidAccessCode(EventTicket ticket, String accessCode) {
        return accessCode == null || !ticket.getAccessCode().equalsIgnoreCase(accessCode.trim());
    }

    private void updateTicketStock(EventTicket ticket) {
        ticket.setQuantitySold(ticket.getQuantitySold() + 1);
        ticket.setUpdatedAt(LocalDateTime.now());
        eventTicketRepositoryPort.save(ticket);
    }

    private Registration prepareRegistration(Registration registration, EventTicket ticket, boolean isPaid) {
        registration.setTicketId(ticket.getId());
        registration.setPricePaid(ticket.getPrice());

        // Use -> setStatus <- directly to bypass state transition guards (canTransitionTo),
        // as we are restarting the lifecycle of a previously canceled or refunded registration.
        registration.setStatus(isPaid ? BillingStatus.PENDING : BillingStatus.PAID);

        registration.setUpdatedAt(LocalDateTime.now());
        registration.setCheckInTime(null);
        return registration;
    }

    private Registration createNewRegistration(UUID userId, EventTicket ticket, boolean isPaid) {
        Registration registration = new Registration();
        registration.setId(UUID.randomUUID());
        registration.setEventId(ticket.getEventId());
        registration.setTicketId(ticket.getId());
        registration.setUserId(userId);
        registration.setPricePaid(ticket.getPrice());
        if (isPaid) {
            registration.changeStatusTo(BillingStatus.PENDING);
        } else {
            // Free registrations start already paid without passing through the payment lifecycle.
            registration.setStatus(BillingStatus.PAID);
        }
        registration.setCreatedAt(LocalDateTime.now());
        return registration;
    }

    private boolean isPaidEvent(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }
}
