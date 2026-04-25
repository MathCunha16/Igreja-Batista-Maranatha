package br.com.maranatha.adapter.in.scheduler;

import br.com.maranatha.adapter.out.persistence.billing.BillingEntity;
import br.com.maranatha.adapter.out.persistence.billing.SpringDataBillingRepository;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import br.com.maranatha.adapter.out.persistence.event.SpringDataEventRepository;
import br.com.maranatha.adapter.out.persistence.event.registration.RegistrationEntity;
import br.com.maranatha.adapter.out.persistence.event.registration.SpringDataRegistrationRepository;
import br.com.maranatha.adapter.out.persistence.event.ticket.EventTicketEntity;
import br.com.maranatha.adapter.out.persistence.event.ticket.SpringDataEventTicketRepository;
import br.com.maranatha.adapter.out.persistence.user.SpringDataUserRepository;
import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@DisplayName("Integration Tests for BillingRefundScheduler")
class BillingRefundSchedulerIT extends BaseIntegrationTest {

    @Autowired
    private BillingRefundScheduler billingRefundScheduler;

    @MockitoBean
    private BillingPort billingPort;

    @Autowired
    private SpringDataBillingRepository billingRepository;

    @Autowired
    private SpringDataRegistrationRepository registrationRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @Autowired
    private SpringDataEventRepository eventRepository;

    @Autowired
    private SpringDataEventTicketRepository ticketRepository;

    @Test
    @DisplayName("Should process pending refunds successfully")
    void shouldProcessPendingRefundsSuccessfully() {
        // ARRANGE
        UserEntity user = createAndSaveUser();
        EventEntity event = createAndSaveEvent();
        EventTicketEntity ticket = createAndSaveTicket(event);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.REFUND_REQUESTED);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.REFUND_REQUESTED, "external-id");

        doNothing().when(billingPort).refundBilling("external-id");

        // ACT
        billingRefundScheduler.processPendingRefunds();

        // ASSERT
        BillingEntity updatedBilling = billingRepository.findById(billing.getId()).orElseThrow();
        RegistrationEntity updatedRegistration = registrationRepository.findById(registration.getId()).orElseThrow();

        assertEquals(BillingStatus.PROCESSING_REFUND, updatedBilling.getStatus());
        assertEquals(BillingStatus.PROCESSING_REFUND, updatedRegistration.getStatus());
        verify(billingPort).refundBilling("external-id");
    }

    @Test
    @DisplayName("Should handle refund event successfully")
    void shouldHandleRefundEventSuccessfully() {
        // ARRANGE
        UserEntity user = createAndSaveUser();
        EventEntity event = createAndSaveEvent();
        EventTicketEntity ticket = createAndSaveTicket(event);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.REFUND_REQUESTED);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.REFUND_REQUESTED, "external-id-event");

        doNothing().when(billingPort).refundBilling("external-id-event");

        // ACT
        billingRefundScheduler.handleRefundEvent(billing.getId());

        // ASSERT
        BillingEntity updatedBilling = billingRepository.findById(billing.getId()).orElseThrow();
        RegistrationEntity updatedRegistration = registrationRepository.findById(registration.getId()).orElseThrow();

        assertEquals(BillingStatus.PROCESSING_REFUND, updatedBilling.getStatus());
        assertEquals(BillingStatus.PROCESSING_REFUND, updatedRegistration.getStatus());
        verify(billingPort).refundBilling("external-id-event");
    }

    @Test
    @DisplayName("Should NOT process billing if status is NOT REFUND_REQUESTED")
    void shouldNotProcessIfStatusIsNotRefundRequested() {
        // ARRANGE
        UserEntity user = createAndSaveUser();
        EventEntity event = createAndSaveEvent();
        EventTicketEntity ticket = createAndSaveTicket(event);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PAID);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PAID, "external-id-paid");

        // ACT
        billingRefundScheduler.processPendingRefunds();

        // ASSERT
        BillingEntity updatedBilling = billingRepository.findById(billing.getId()).orElseThrow();
        assertEquals(BillingStatus.PAID, updatedBilling.getStatus());
        verify(billingPort, never()).refundBilling(anyString());
    }

    @Test
    @DisplayName("Should NOT update status if external refund fails")
    void shouldNotUpdateStatusIfRefundFails() {
        // ARRANGE
        UserEntity user = createAndSaveUser();
        EventEntity event = createAndSaveEvent();
        EventTicketEntity ticket = createAndSaveTicket(event);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.REFUND_REQUESTED);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.REFUND_REQUESTED, "external-id-fail");

        doThrow(new RuntimeException("External error")).when(billingPort).refundBilling("external-id-fail");

        // ACT
        billingRefundScheduler.processPendingRefunds();

        // ASSERT
        BillingEntity updatedBilling = billingRepository.findById(billing.getId()).orElseThrow();
        RegistrationEntity updatedRegistration = registrationRepository.findById(registration.getId()).orElseThrow();

        assertEquals(BillingStatus.REFUND_REQUESTED, updatedBilling.getStatus());
        assertEquals(BillingStatus.REFUND_REQUESTED, updatedRegistration.getStatus());
    }

    // Helper methods
    private UserEntity createAndSaveUser() {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFullName("Test User");
        user.setEmail(UUID.randomUUID() + "@test.com");
        user.setHashedPassword("hash");
        user.setRole(UserRole.MEMBER);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private EventEntity createAndSaveEvent() {
        EventEntity event = new EventEntity();
        event.setId(UUID.randomUUID());
        event.setTitle("Test Event");
        event.setSlug("test-event-" + UUID.randomUUID());
        event.setDescription("Description");
        event.setLocation("Location");
        event.setStartDate(LocalDateTime.now().plusDays(10));
        event.setActive(true);
        event.setCreatedAt(LocalDateTime.now());
        return eventRepository.save(event);
    }

    private EventTicketEntity createAndSaveTicket(EventEntity event) {
        EventTicketEntity ticket = new EventTicketEntity();
        ticket.setId(UUID.randomUUID());
        ticket.setEvent(event);
        ticket.setTitle("Test Ticket");
        ticket.setPrice(BigDecimal.valueOf(50.00));
        ticket.setQuantityTotal(100);
        ticket.setCreatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    private RegistrationEntity createAndSaveRegistration(UserEntity user, EventEntity event, EventTicketEntity ticket, BillingStatus status) {
        RegistrationEntity registration = new RegistrationEntity();
        registration.setId(UUID.randomUUID());
        registration.setUser(user);
        registration.setEvent(event);
        registration.setTicket(ticket);
        registration.setPricePaid(ticket.getPrice());
        registration.setStatus(status);
        registration.setCreatedAt(LocalDateTime.now());
        return registrationRepository.save(registration);
    }

    private BillingEntity createAndSaveBilling(RegistrationEntity registration, BillingStatus status, String externalId) {
        BillingEntity billing = new BillingEntity();
        billing.setId(UUID.randomUUID());
        billing.setRegistration(registration);
        billing.setExternalTransactionId(externalId);
        billing.setBillingMethod(BillingMethod.PIX);
        billing.setAmount(registration.getPricePaid());
        billing.setStatus(status);
        billing.setDueDate(LocalDate.now().plusDays(3));
        billing.setCreatedAt(LocalDateTime.now());
        return billingRepository.save(billing);
    }
}
