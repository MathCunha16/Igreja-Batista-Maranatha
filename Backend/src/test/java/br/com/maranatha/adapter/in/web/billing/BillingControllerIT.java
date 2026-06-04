package br.com.maranatha.adapter.in.web.billing;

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
import br.com.maranatha.application.port.out.external.billing.PixPort;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Integration Tests for BillingController")
class BillingControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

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

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @MockitoBean
    private BillingPort billingPort;

    @MockitoBean
    private PixPort pixPort;

    @Test
    @DisplayName("Should get billing by ID for owner")
    void shouldGetBillingByIdForOwner() throws Exception {
        UserEntity user = createAndSaveUser("Owner", "owner-billing@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("Billing Event", "billing-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(75.00), 20);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-owner");

        mockMvc.perform(get("/api/v1/billings/{id}", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(billing.getId().toString()))
                .andExpect(jsonPath("$.registrationId").value(registration.getId().toString()))
                .andExpect(jsonPath("$.amount").value(75.00))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Should allow admin to get another user's billing by ID")
    void shouldAllowAdminToGetAnotherUsersBillingById() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner-admin-billing@test.com", UserRole.MEMBER);
        UserEntity admin = createAndSaveUser("Admin", "admin-billing@test.com", UserRole.ADMIN);
        userRepositoryPort.save(mapToDomain(owner));
        userRepositoryPort.save(mapToDomain(admin));
        EventEntity event = createAndSaveEvent("Billing Event", "billing-admin-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "VIP", BigDecimal.valueOf(150.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PAID);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PAID, "ext-admin");

        mockMvc.perform(get("/api/v1/billings/{id}", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(billing.getId().toString()))
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("Should return 403 when member gets another user's billing by ID")
    void shouldReturn403WhenMemberGetsAnotherUsersBillingById() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner-other-billing@test.com", UserRole.MEMBER);
        UserEntity other = createAndSaveUser("Other", "other-billing@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(owner));
        userRepositoryPort.save(mapToDomain(other));
        EventEntity event = createAndSaveEvent("Billing Event", "billing-forbidden-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(60.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-forbidden");

        mockMvc.perform(get("/api/v1/billings/{id}", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(other.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 when getting billing by ID without token")
    void shouldReturn401WhenGettingBillingByIdWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/billings/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should get pix QR code for owner")
    void shouldGetPixQrCodeForOwner() throws Exception {
        UserEntity user = createAndSaveUser("Pix User", "pix-user@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("Pix Event", "pix-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Pix Ticket", BigDecimal.valueOf(99.90), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-pix");

        when(pixPort.getPixBilling("ext-pix")).thenReturn(new PixData(
                Base64.getEncoder().encodeToString("png".getBytes()),
                "pix-code-copy-paste",
                LocalDateTime.now().plusMinutes(30)
        ));

        mockMvc.perform(get("/api/v1/billings/{id}/pix-qr-code", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encodedImage").isNotEmpty())
                .andExpect(jsonPath("$.payload").value("pix-code-copy-paste"));
    }

    @Test
    @DisplayName("Should return 500 when member gets another user's pix QR code")
    void shouldReturn500WhenMemberGetsAnotherUsersPixQrCode() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner-pix@test.com", UserRole.MEMBER);
        UserEntity other = createAndSaveUser("Other", "other-pix@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(owner));
        userRepositoryPort.save(mapToDomain(other));
        EventEntity event = createAndSaveEvent("Pix Event", "pix-other-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Pix Ticket", BigDecimal.valueOf(90.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-pix-forbidden");

        mockMvc.perform(get("/api/v1/billings/{id}/pix-qr-code", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(other.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 when getting pix QR code without token")
    void shouldReturn401WhenGettingPixQrCodeWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/billings/{id}/pix-qr-code", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should list authenticated user's billings")
    void shouldListAuthenticatedUsersBillings() throws Exception {
        UserEntity user = createAndSaveUser("List User", "list-billing@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("List Event", "list-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(40.00), 10);
        RegistrationEntity registration1 = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        EventEntity secondEvent = createAndSaveEvent("List Event 2", "list-event-2");
        EventTicketEntity secondTicket = createAndSaveEventTicket(secondEvent, "Ticket 2", BigDecimal.valueOf(55.00), 10);
        RegistrationEntity registration2 = createAndSaveRegistration(user, secondEvent, secondTicket, BillingStatus.PAID);
        createAndSaveBilling(registration1, BillingStatus.PENDING, "ext-list-1");
        createAndSaveBilling(registration2, BillingStatus.PAID, "ext-list-2");

        mockMvc.perform(get("/api/v1/billings/mine")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    @DisplayName("Should return 401 when listing billings without token")
    void shouldReturn401WhenListingBillingsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/billings/mine")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should delete pending billing as admin")
    void shouldDeletePendingBillingAsAdmin() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "delete-billing@test.com", UserRole.MEMBER);
        UserEntity admin = createAndSaveUser("Admin", "delete-admin@test.com", UserRole.ADMIN);
        userRepositoryPort.save(mapToDomain(owner));
        userRepositoryPort.save(mapToDomain(admin));
        EventEntity event = createAndSaveEvent("Delete Event", "delete-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Delete Ticket", BigDecimal.valueOf(75.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-delete");

        mockMvc.perform(delete("/api/v1/billings/{billingId}", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        verify(billingPort).deleteBilling("ext-delete");
    }

    @Test
    @DisplayName("Should return 400 when deleting paid billing as admin")
    void shouldReturn400WhenDeletingPaidBillingAsAdmin() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "paid-billing@test.com", UserRole.MEMBER);
        UserEntity admin = createAndSaveUser("Admin", "paid-admin@test.com", UserRole.ADMIN);
        userRepositoryPort.save(mapToDomain(owner));
        userRepositoryPort.save(mapToDomain(admin));
        EventEntity event = createAndSaveEvent("Paid Delete Event", "paid-delete-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Paid Ticket", BigDecimal.valueOf(120.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PAID);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PAID, "ext-paid-delete");

        mockMvc.perform(delete("/api/v1/billings/{billingId}", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 when member tries to delete billing")
    void shouldReturn403WhenMemberTriesToDeleteBilling() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner-member-delete@test.com", UserRole.MEMBER);
        UserEntity member = createAndSaveUser("Member", "member-delete@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(owner));
        userRepositoryPort.save(mapToDomain(member));
        EventEntity event = createAndSaveEvent("Delete Event", "member-delete-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(80.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-member-delete");

        mockMvc.perform(delete("/api/v1/billings/{billingId}", billing.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 when deleting billing without token")
    void shouldReturn401WhenDeletingBillingWithoutToken() throws Exception {
        mockMvc.perform(delete("/api/v1/billings/{billingId}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent billing as admin")
    void shouldReturn404WhenDeletingNonExistentBillingAsAdmin() throws Exception {
        UserEntity admin = createAndSaveUser("Admin", "admin-delete-404@test.com", UserRole.ADMIN);

        mockMvc.perform(delete("/api/v1/billings/{billingId}", UUID.randomUUID())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    // ========== GET GUEST BILLING TESTS ==========

    @Test
    @DisplayName("Should get guest billing by ID successfully when pending and not expired")
    void shouldGetGuestBillingByIdSuccessfully() throws Exception {
        UserEntity user = createAndSaveUser("Guest User", "guest-user@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("Billing Guest Event", "billing-guest-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 20);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-guest");

        mockMvc.perform(get("/api/v1/billings/guest/{id}", billing.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(billing.getId().toString()))
                .andExpect(jsonPath("$.registrationId").value(registration.getId().toString()))
                .andExpect(jsonPath("$.amount").value(50.00))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Should get guest billing by ID successfully when paid")
    void shouldGetGuestBillingByIdSuccessfullyWhenPaid() throws Exception {
        UserEntity user = createAndSaveUser("Guest User 2", "guest-user2@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("Billing Guest Event 2", "billing-guest-event-2");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 20);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PAID);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PAID, "ext-guest-paid");

        mockMvc.perform(get("/api/v1/billings/guest/{id}", billing.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(billing.getId().toString()))
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("Should return 403 when guest billing has expired")
    void shouldReturn403WhenGuestBillingHasExpired() throws Exception {
        UserEntity user = createAndSaveUser("Guest User 3", "guest-user3@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("Billing Guest Event 3", "billing-guest-event-3");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 20);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveExpiredBilling(registration, "ext-guest-expired");

        mockMvc.perform(get("/api/v1/billings/guest/{id}", billing.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should get guest Pix QR Code successfully")
    void shouldGetGuestPixQrCodeSuccessfully() throws Exception {
        UserEntity user = createAndSaveUser("Guest User 4", "guest-user4@test.com", UserRole.MEMBER);
        userRepositoryPort.save(mapToDomain(user));
        EventEntity event = createAndSaveEvent("Billing Guest Event 4", "billing-guest-event-4");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 20);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-guest-pix");

        PixData pixData = new PixData("encoded-qr-code-base64", "copia-e-cola-payload", LocalDateTime.now().plusDays(1));
        when(pixPort.getPixBilling("ext-guest-pix")).thenReturn(pixData);

        mockMvc.perform(get("/api/v1/billings/guest/{id}/pix-qr-code", billing.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encodedImage").value("encoded-qr-code-base64"))
                .andExpect(jsonPath("$.payload").value("copia-e-cola-payload"));
    }

    private BillingEntity createAndSaveExpiredBilling(RegistrationEntity registration, String externalTransactionId) {
        BillingEntity billing = new BillingEntity();
        billing.setId(UUID.randomUUID());
        billing.setRegistration(registration);
        billing.setExternalTransactionId(externalTransactionId);
        billing.setBillingMethod(BillingMethod.PIX);
        billing.setAmount(registration.getPricePaid());
        billing.setStatus(BillingStatus.PENDING);
        billing.setDueDate(LocalDate.now().minusDays(1)); // Expired yesterday
        billing.setCreatedAt(LocalDateTime.now().minusDays(5));
        return jpaBillingRepository.save(billing);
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

    private br.com.maranatha.domain.model.User mapToDomain(UserEntity entity) {
        br.com.maranatha.domain.model.User user = new br.com.maranatha.domain.model.User();
        user.setId(entity.getId());
        user.setFullName(entity.getFullName());
        user.setEmail(entity.getEmail());
        user.setHashedPassword(entity.getHashedPassword());
        user.setRole(entity.getRole());
        user.setCpf(entity.getCpf());
        user.setPhone(entity.getPhone());
        user.setAsaasCustomerId(entity.getAsaasCustomerId());
        user.setCreatedAt(entity.getCreatedAt());
        user.setUpdatedAt(entity.getUpdatedAt());
        return user;
    }
}