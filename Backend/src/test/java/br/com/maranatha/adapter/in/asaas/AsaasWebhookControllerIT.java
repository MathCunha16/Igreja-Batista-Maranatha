package br.com.maranatha.adapter.in.asaas;

import br.com.maranatha.adapter.in.asaas.dto.AsaasWebhookPayment;
import br.com.maranatha.adapter.in.asaas.dto.AsaasWebhookRequest;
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
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import br.com.maranatha.infrastructure.configuration.properties.AsaasProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Integration Tests for AsaasWebhookController")
class AsaasWebhookControllerIT extends BaseIntegrationTest {

    private static final String WEBHOOK_SECRET = "test_webhook_secret";

    @DynamicPropertySource
    static void registerWebhookSecret(DynamicPropertyRegistry registry) {
        registry.add("asaas.api-url", () -> "http://localhost");
        registry.add("asaas.api-key", () -> "test-api-key");
        registry.add("asaas.webhook-url", () -> "http://localhost/webhook");
        registry.add("asaas.webhook-secret", () -> WEBHOOK_SECRET);
    }

    @Autowired
    private AsaasProperties asaasProperties;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    @DisplayName("Should load configured webhook secret")
    void shouldLoadConfiguredWebhookSecret() {
        assertEquals(WEBHOOK_SECRET, asaasProperties.getWebhookSecret());
    }

    @Autowired
    private SpringDataBillingRepository jpaBillingRepository;

    @Autowired
    private SpringDataRegistrationRepository jpaRegistrationRepository;

    @Autowired
    private SpringDataEventRepository jpaEventRepository;

    @Autowired
    private SpringDataEventTicketRepository jpaEventTicketRepository;

    @Autowired
    private SpringDataUserRepository jpaUserRepository;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Test
    @DisplayName("Should return 401 when webhook token is invalid")
    void shouldReturn401WhenWebhookTokenIsInvalid() throws Exception {
        AsaasWebhookRequest request = new AsaasWebhookRequest(
                "PAYMENT_DELETED",
                new AsaasWebhookPayment("external-id", LocalDate.now(), null)
        );

        mockMvc.perform(post("/api/v1/asaas/webhooks")
                        .header("asaas-access-token", "invalid-token")
                        .contentType("application/json")
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should ignore unknown webhook event")
    void shouldIgnoreUnknownWebhookEvent() throws Exception {
        UserEntity user = createAndSaveUser("Webhook User", "webhook-unknown@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Webhook Event", "webhook-unknown-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(45.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "asaas-unknown-id");

        AsaasWebhookRequest request = new AsaasWebhookRequest(
                "PAYMENT_SOMETHING_NEW",
                new AsaasWebhookPayment("asaas-unknown-id", LocalDate.now(), null)
        );

        mockMvc.perform(post("/api/v1/asaas/webhooks")
                        .header("asaas-access-token", WEBHOOK_SECRET)
                        .contentType("application/json")
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        BillingEntity unchangedBilling = jpaBillingRepository.findById(billing.getId()).orElseThrow();
        assertEquals(BillingStatus.PENDING, unchangedBilling.getStatus());
    }

    @Test
    @DisplayName("Should cancel billing when receiving PAYMENT_DELETED webhook")
    void shouldCancelBillingWhenReceivingPaymentDeletedWebhook() throws Exception {
        UserEntity user = createAndSaveUser("Webhook User", "webhook-delete@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Webhook Event", "webhook-delete-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(60.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "asaas-delete-id");

        AsaasWebhookRequest request = new AsaasWebhookRequest(
                "PAYMENT_DELETED",
                new AsaasWebhookPayment("asaas-delete-id", LocalDate.now(), null)
        );

        mockMvc.perform(post("/api/v1/asaas/webhooks")
                        .header("asaas-access-token", WEBHOOK_SECRET)
                        .contentType("application/json")
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        BillingEntity updatedBilling = jpaBillingRepository.findById(billing.getId()).orElseThrow();
        RegistrationEntity updatedRegistration = jpaRegistrationRepository.findById(registration.getId()).orElseThrow();
        assertEquals(BillingStatus.CANCELED, updatedBilling.getStatus());
        assertEquals(BillingStatus.CANCELED, updatedRegistration.getStatus());
    }

    private UserEntity createAndSaveUser(String name, String email, UserRole role) {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFullName(name);
        user.setEmail(email);
        user.setHashedPassword(passwordEncoderPort.encode("Password123"));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        return jpaUserRepository.save(user);
    }

    private EventEntity createAndSaveEvent(String title, String slug) {
        EventEntity event = new EventEntity();
        event.setId(UUID.randomUUID());
        event.setTitle(title);
        event.setSlug(slug);
        event.setDescription("Description long enough for testing purposes");
        event.setLocation("Main Sanctuary");
        event.setStartDate(LocalDateTime.now().plusDays(30));
        event.setActive(true);
        event.setBannerUrl("http://storage.com/banner.png");
        event.setCreatedAt(LocalDateTime.now());
        return jpaEventRepository.save(event);
    }

    private EventTicketEntity createAndSaveEventTicket(EventEntity event, String title, BigDecimal price, int quantity) {
        EventTicketEntity ticket = new EventTicketEntity();
        ticket.setId(UUID.randomUUID());
        ticket.setEvent(event);
        ticket.setTitle(title);
        ticket.setDescription("Ticket description");
        ticket.setPrice(price);
        ticket.setQuantityTotal(quantity);
        ticket.setQuantitySold(0);
        ticket.setActive(true);
        ticket.setRequiresAccessCode(false);
        ticket.setCreatedAt(LocalDateTime.now());
        return jpaEventTicketRepository.save(ticket);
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
        return jpaRegistrationRepository.save(registration);
    }

    private BillingEntity createAndSaveBilling(RegistrationEntity registration, BillingStatus status, String externalTransactionId) {
        BillingEntity billing = new BillingEntity();
        billing.setId(UUID.randomUUID());
        billing.setRegistration(registration);
        billing.setExternalTransactionId(externalTransactionId);
        billing.setBillingMethod(BillingMethod.PIX);
        billing.setAmount(registration.getPricePaid());
        billing.setStatus(status);
        billing.setDueDate(LocalDate.now().plusDays(3));
        billing.setCreatedAt(LocalDateTime.now());
        return jpaBillingRepository.save(billing);
    }
}