package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.CheckInRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.CreateRegistrationRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.CreateGuestRegistrationRequest;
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
import br.com.maranatha.application.port.out.external.billing.CustomerPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Integration Tests for RegistrationController")
class RegistrationControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataRegistrationRepository jpaRegistrationRepository;

    @Autowired
    private SpringDataBillingRepository jpaBillingRepository;

    @Autowired
    private SpringDataEventRepository jpaEventRepository;

    @Autowired
    private SpringDataEventTicketRepository jpaEventTicketRepository;

    @Autowired
    private SpringDataUserRepository jpaUserRepository;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Autowired
    private CryptoUtil cryptoUtil;

    @MockitoBean
    private CustomerPort customerPort;

    @MockitoBean
    private BillingPort billingPort;

    @BeforeEach
    void setup() {
        when(customerPort.createCustomer(any())).thenReturn(UUID.randomUUID().toString());
        when(billingPort.createBilling(any(Billing.class), any())).thenReturn("asaas-billing-id");
    }

    // ========== CREATE REGISTRATION TESTS ==========

    @Test
    @DisplayName("Should create a registration successfully")
    void shouldCreateRegistrationSuccessfully() throws Exception {
        UserEntity user = createAndSaveUser("John Doe", "john@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Summer Retreat", "summer-retreat");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "VIP Ticket", BigDecimal.valueOf(150.00), 100);

        CreateRegistrationRequest request = new CreateRegistrationRequest(ticket.getId(), null, "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/events/[0-9a-fA-F-]{36}/registrations/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.eventId").value(event.getId().toString()))
                .andExpect(jsonPath("$.ticketId").value(ticket.getId().toString()))
                .andExpect(jsonPath("$.pricePaid").value(150.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.billingId").exists())
                .andExpect(jsonPath("$.checkInTime").isEmpty());
    }

    @Test
    @DisplayName("Should return 401 when creating registration without token")
    void shouldReturn401WhenCreatingWithoutToken() throws Exception {
        EventEntity event = createAndSaveEvent("Event", "event-unauth");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.TEN, 10);

        CreateRegistrationRequest request = new CreateRegistrationRequest(ticket.getId(), null, "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 409 when CPF already exists for another user")
    void shouldReturn409WhenCpfAlreadyExistsForAnotherUser() throws Exception {
        UserEntity ownerOfCpf = createAndSaveUser("Owner CPF", "cpf-owner@test.com", UserRole.MEMBER);
        ownerOfCpf.setCpf("12345678909");
        jpaUserRepository.save(ownerOfCpf);

        UserEntity requester = createAndSaveUser("Requester", "requester@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Conference CPF", "conference-cpf");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 10);

        CreateRegistrationRequest request = new CreateRegistrationRequest(ticket.getId(), null, "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(requester.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 400 when user already registered for the event")
    void shouldReturn400WhenUserAlreadyRegistered() throws Exception {
        UserEntity user = createAndSaveUser("Jane Doe", "jane@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Conference", "conference");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 10);

        CreateRegistrationRequest request = new CreateRegistrationRequest(ticket.getId(), null, "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when ticketId is null")
    void shouldReturn400WhenTicketIdIsNull() throws Exception {
        UserEntity user = createAndSaveUser("User", "null-ticket@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-null-ticket");

        CreateRegistrationRequest request = new CreateRegistrationRequest(null, null, "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when access code is invalid")
    void shouldReturn400WhenAccessCodeIsInvalid() throws Exception {
        UserEntity user = createAndSaveUser("User", "access@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-access-code");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "VIP", BigDecimal.valueOf(200.00), 10);
        ticket.setRequiresAccessCode(true);
        ticket.setAccessCode("SECRET2024");
        jpaEventTicketRepository.save(ticket);

        CreateRegistrationRequest request = new CreateRegistrationRequest(ticket.getId(), "WRONG", "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should create registration successfully with valid access code")
    void shouldCreateRegistrationWithValidAccessCode() throws Exception {
        UserEntity user = createAndSaveUser("User", "access-valid@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-access-valid");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "VIP", BigDecimal.valueOf(200.00), 10);
        ticket.setRequiresAccessCode(true);
        ticket.setAccessCode("SECRET2024");
        jpaEventTicketRepository.save(ticket);

        CreateRegistrationRequest request = new CreateRegistrationRequest(ticket.getId(), "SECRET2024", "12345678909", "11999999999", BillingMethod.PIX);

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }

    // ========== GET ALL BY EVENT TESTS ==========

    @Test
    @DisplayName("Should list all registrations by event (Admin only)")
    void shouldListAllRegistrationsByEvent() throws Exception {
        UserEntity user1 = createAndSaveUser("User 1", "user1@test.com", UserRole.MEMBER);
        user1.setProfileImageKey("profiles/user1.png");
        jpaUserRepository.save(user1);

        UserEntity user2 = createAndSaveUser("User 2", "user2@test.com", UserRole.MEMBER);
        user2.setProfileImageKey("profiles/user2.png");
        jpaUserRepository.save(user2);
        EventEntity event = createAndSaveEvent("Big Event", "big-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "General", BigDecimal.valueOf(50.00), 50);

        RegistrationEntity reg1 = createAndSaveRegistration(user1, event, ticket, BillingStatus.PENDING);
        RegistrationEntity reg2 = createAndSaveRegistration(user2, event, ticket, BillingStatus.PAID);
        
        createAndSaveBilling(reg1, BillingStatus.PENDING, "ext-1");
        createAndSaveBilling(reg2, BillingStatus.PAID, "ext-2");

        UserEntity admin = createAndSaveUser("Admin", "admin-reg@test.com", UserRole.ADMIN);

        mockMvc.perform(get("/api/v1/events/{eventId}/registrations", event.getId())
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].eventId").value(event.getId().toString()))
                .andExpect(jsonPath("$.content[0].fullName").exists())
                .andExpect(jsonPath("$.content[0].profileImageUrl").exists())
                .andExpect(jsonPath("$.content[0].billingId").exists());
    }

    @Test
    @DisplayName("Should return 403 when non-admin tries to list registrations by event")
    void shouldReturn403WhenNonAdminListsRegistrationsByEvent() throws Exception {
        UserEntity member = createAndSaveUser("Member", "member-reg@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-403");

        mockMvc.perform(get("/api/v1/events/{eventId}/registrations", event.getId())
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 when listing registrations without token")
    void shouldReturn403WhenListingRegistrationsWithoutToken() throws Exception {
        EventEntity event = createAndSaveEvent("Event", "event-unauth-list");

        mockMvc.perform(get("/api/v1/events/{eventId}/registrations", event.getId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isForbidden());
    }

    // ========== GET REGISTRATION BY ID TESTS ==========

    @Test
    @DisplayName("Should get registration by ID successfully")
    void shouldGetRegistrationByIdSuccessfully() throws Exception {
        UserEntity user = createAndSaveUser("User", "user-get@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-get");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(75.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);

        mockMvc.perform(get("/api/v1/registrations/{id}", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(registration.getId().toString()))
                .andExpect(jsonPath("$.eventId").value(event.getId().toString()))
                .andExpect(jsonPath("$.ticketId").value(ticket.getId().toString()))
                .andExpect(jsonPath("$.userId").value(user.getId().toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Should return 403 when member tries to get another user's registration by ID")
    void shouldReturn403WhenGettingAnotherUsersRegistrationById() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner-get@test.com", UserRole.MEMBER);
        UserEntity other = createAndSaveUser("Other", "other-get@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-get-forbidden");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(75.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);

        mockMvc.perform(get("/api/v1/registrations/{id}", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(other.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should allow admin to get another user's registration by ID")
    void shouldAllowAdminToGetAnotherUsersRegistrationById() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner-get-admin@test.com", UserRole.MEMBER);
        UserEntity admin = createAndSaveUser("Admin", "admin-get@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEvent("Event", "event-get-admin");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(75.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);

        mockMvc.perform(get("/api/v1/registrations/{id}", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(registration.getId().toString()))
                .andExpect(jsonPath("$.userId").value(owner.getId().toString()));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent registration by ID")
    void shouldReturnNotFoundOnGetRegistrationById() throws Exception {
        UserEntity user = createAndSaveUser("User", "user-404-get@test.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/registrations/{id}", UUID.randomUUID())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 when getting registration without token")
    void shouldReturn401WhenGettingRegistrationWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/registrations/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    // ========== GET USER REGISTRATIONS (ME) TESTS ==========

    @Test
    @DisplayName("Should get user's own registrations")
    void shouldGetUserOwnRegistrations() throws Exception {
        UserEntity user = createAndSaveUser("User", "user-me@test.com", UserRole.MEMBER);
        EventEntity event1 = createAndSaveEvent("Event", "event-me");
        EventTicketEntity ticket1 = createAndSaveEventTicket(event1, "Ticket", BigDecimal.valueOf(30.00), 10);
        EventEntity event2 = createAndSaveEvent("Event Two", "event-me-two");
        EventTicketEntity ticket2 = createAndSaveEventTicket(event2, "Ticket Two", BigDecimal.valueOf(50.00), 5);

        createAndSaveRegistration(user, event1, ticket1, BillingStatus.PENDING);
        createAndSaveRegistration(user, event2, ticket2, BillingStatus.PAID);

        mockMvc.perform(get("/api/v1/registrations/me")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].userId").value(user.getId().toString()));
    }

    @Test
    @DisplayName("Should return empty page when user has no registrations")
    void shouldReturnEmptyPageWhenUserHasNoRegistrations() throws Exception {
        UserEntity user = createAndSaveUser("New User", "new-user@test.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/registrations/me")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    @DisplayName("Should return 401 when getting own registrations without token")
    void shouldReturn401WhenGettingOwnRegistrationsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/registrations/me")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should cancel pending registration for owner")
    void shouldCancelPendingRegistrationForOwner() throws Exception {
        UserEntity user = createAndSaveUser("User", "cancel-owner@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Cancelable Event", "cancelable-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(90.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "ext-cancel-owner");
        ticket.setQuantitySold(1);
        jpaEventTicketRepository.save(ticket);

        mockMvc.perform(patch("/api/v1/registrations/{registrationId}/cancel", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(registration.getId().toString()))
                .andExpect(jsonPath("$.status").value("CANCELED"));

        RegistrationEntity updatedRegistration = jpaRegistrationRepository.findById(registration.getId()).orElseThrow();
        EventTicketEntity updatedTicket = jpaEventTicketRepository.findById(ticket.getId()).orElseThrow();
        assertNotNull(updatedRegistration);
        verify(billingPort).deleteBilling("ext-cancel-owner");
        org.junit.jupiter.api.Assertions.assertEquals(BillingStatus.CANCELED, updatedRegistration.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(0, updatedTicket.getQuantitySold());
        org.junit.jupiter.api.Assertions.assertEquals(BillingStatus.CANCELED, jpaBillingRepository.findById(billing.getId()).orElseThrow().getStatus());
    }

    @Test
    @DisplayName("Should allow admin to cancel another user's pending registration")
    void shouldAllowAdminToCancelAnotherUsersPendingRegistration() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "cancel-owner-admin@test.com", UserRole.MEMBER);
        UserEntity admin = createAndSaveUser("Admin", "cancel-admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEvent("Admin Cancel Event", "admin-cancel-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(55.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);
        createAndSaveBilling(registration, BillingStatus.PENDING, "ext-cancel-admin");
        ticket.setQuantitySold(1);
        jpaEventTicketRepository.save(ticket);

        mockMvc.perform(patch("/api/v1/registrations/{registrationId}/cancel", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"));
    }

    @Test
    @DisplayName("Should return 404 when member cancels another user's registration")
    void shouldReturn404WhenMemberCancelsAnotherUsersRegistration() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "cancel-owner-other@test.com", UserRole.MEMBER);
        UserEntity other = createAndSaveUser("Other", "cancel-other@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Forbidden Cancel Event", "forbidden-cancel-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(33.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PENDING);
        createAndSaveBilling(registration, BillingStatus.PENDING, "ext-cancel-forbidden");

        mockMvc.perform(patch("/api/v1/registrations/{registrationId}/cancel", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(other.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 400 when canceling registration after cancellation deadline")
    void shouldReturn400WhenCancelingRegistrationAfterDeadline() throws Exception {
        UserEntity user = createAndSaveUser("User", "cancel-deadline@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventStartedSoon("Deadline Event", "deadline-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(70.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);
        createAndSaveBilling(registration, BillingStatus.PENDING, "ext-cancel-deadline");

        mockMvc.perform(patch("/api/v1/registrations/{registrationId}/cancel", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when canceling registration after check-in")
    void shouldReturn400WhenCancelingRegistrationAfterCheckIn() throws Exception {
        UserEntity user = createAndSaveUser("User", "cancel-checkin@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Checked In Event", "checked-in-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(70.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PAID);
        registration.setCheckInTime(LocalDateTime.now().minusHours(1));
        jpaRegistrationRepository.save(registration);
        createAndSaveBilling(registration, BillingStatus.PAID, "ext-cancel-checkin");

        mockMvc.perform(patch("/api/v1/registrations/{registrationId}/cancel", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 401 when canceling registration without token")
    void shouldReturn401WhenCancelingRegistrationWithoutToken() throws Exception {
        mockMvc.perform(patch("/api/v1/registrations/{registrationId}/cancel", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    // ========== QR CODE GENERATION TESTS ==========

    @Test
    @DisplayName("Should generate QR code for a paid registration")
    void shouldGenerateQrCodeForPaidRegistration() throws Exception {
        UserEntity user = createAndSaveUser("User", "user-qr@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-qr");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(100.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PAID);

        mockMvc.perform(get("/api/v1/registrations/{id}/qrcode", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"));
    }

    @Test
    @DisplayName("Should return 400 when generating QR code for unpaid registration")
    void shouldReturn400WhenGeneratingQrCodeForUnpaidRegistration() throws Exception {
        UserEntity user = createAndSaveUser("User", "user-qr-unpaid@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-qr-unpaid");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(50.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PENDING);

        mockMvc.perform(get("/api/v1/registrations/{id}/qrcode", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 when trying to get QR code of another user's registration")
    void shouldReturn403WhenGettingQrCodeOfAnotherUser() throws Exception {
        UserEntity owner = createAndSaveUser("Owner", "owner@test.com", UserRole.MEMBER);
        UserEntity other = createAndSaveUser("Other", "other@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-qr-other");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(80.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(owner, event, ticket, BillingStatus.PAID);

        mockMvc.perform(get("/api/v1/registrations/{id}/qrcode", registration.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(other.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when generating QR code for non-existent registration")
    void shouldReturn404WhenGeneratingQrCodeForNonExistentRegistration() throws Exception {
        UserEntity user = createAndSaveUser("User", "user-qr-404@test.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/registrations/{id}/qrcode", UUID.randomUUID())
                        .with(jwt().jwt(builder -> builder
                                .subject(user.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 when generating QR code without token")
    void shouldReturn401WhenGeneratingQrCodeWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/registrations/{id}/qrcode", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    // ========== CHECK-IN TESTS ==========

    @Test
    @DisplayName("Should check in a registration with valid QR code payload")
    void shouldCheckInRegistrationWithValidQrCodePayload() throws Exception {
        UserEntity admin = createAndSaveUser("Admin", "admin-checkin@test.com", UserRole.ADMIN);
        UserEntity user = createAndSaveUser("User", "user-checkin@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Event", "event-checkin");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Ticket", BigDecimal.valueOf(120.00), 10);
        RegistrationEntity registration = createAndSaveRegistration(user, event, ticket, BillingStatus.PAID);

        String signature = cryptoUtil.generateSignature(registration.getId().toString());
        String qrCodePayload = registration.getId() + "." + signature;

        CheckInRequest request = new CheckInRequest(qrCodePayload);

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(registration.getId().toString()))
                .andExpect(jsonPath("$.checkInTime").exists());

        // ASSERT DATABASE
        RegistrationEntity updated = jpaRegistrationRepository.findById(registration.getId()).orElseThrow();
        assertNotNull(updated.getCheckInTime());
    }

    @Test
    @DisplayName("Should return 400 when checking in with invalid QR code payload")
    void shouldReturn400WhenCheckingInWithInvalidQrCodePayload() throws Exception {
        UserEntity admin = createAndSaveUser("Admin", "admin-checkin-invalid@test.com", UserRole.ADMIN);

        CheckInRequest request = new CheckInRequest("invalid-payload");

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when checking in with forged QR code signature")
    void shouldReturn400WhenCheckingInWithForgedSignature() throws Exception {
        UserEntity admin = createAndSaveUser("Admin", "admin-checkin-forged@test.com", UserRole.ADMIN);

        CheckInRequest request = new CheckInRequest(UUID.randomUUID() + ".forged-signature");

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when checking in with blank QR code payload")
    void shouldReturn400WhenCheckingInWithBlankQrCodePayload() throws Exception {
        UserEntity admin = createAndSaveUser("Admin", "admin-checkin-blank@test.com", UserRole.ADMIN);

        CheckInRequest request = new CheckInRequest("   ");

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 when non-admin tries to check in a registration")
    void shouldReturn403WhenNonAdminChecksIn() throws Exception {
        UserEntity member = createAndSaveUser("Member", "member-checkin@test.com", UserRole.MEMBER);

        CheckInRequest request = new CheckInRequest("some.payload");

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 when checking in without token")
    void shouldReturn401WhenCheckingInWithoutToken() throws Exception {
        CheckInRequest request = new CheckInRequest("some.payload");

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 404 when checking in a non-existent registration")
    void shouldReturn404WhenCheckingInNonExistentRegistration() throws Exception {
        UserEntity admin = createAndSaveUser("Admin", "admin-checkin-404@test.com", UserRole.ADMIN);

        UUID nonExistentId = UUID.randomUUID();
        String signature = cryptoUtil.generateSignature(nonExistentId.toString());
        String qrCodePayload = nonExistentId + "." + signature;

        CheckInRequest request = new CheckInRequest(qrCodePayload);

        mockMvc.perform(patch("/api/v1/registrations/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    // ========== CREATE GUEST REGISTRATION TESTS ==========

    @Test
    @DisplayName("Should create guest registration and user successfully")
    void shouldCreateGuestRegistrationAndUserSuccessfully() throws Exception {
        EventEntity event = createAndSaveEvent("Guest Camp", "guest-camp");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Standard", BigDecimal.valueOf(50.00), 50);

        CreateGuestRegistrationRequest request = new CreateGuestRegistrationRequest(
                ticket.getId(),
                "Guest User",
                "guest_new@test.com",
                "Password123",
                "12345678909",
                "11999999999",
                null,
                BillingMethod.PIX
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations/guest", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.eventId").value(event.getId().toString()))
                .andExpect(jsonPath("$.ticketId").value(ticket.getId().toString()))
                .andExpect(jsonPath("$.pricePaid").value(50.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.billingId").exists());
        
        assertNotNull(jpaUserRepository.findByEmail("guest_new@test.com").orElse(null));
    }

    @Test
    @DisplayName("Should create guest registration and reuse existing user")
    void shouldCreateGuestRegistrationAndReuseExistingUser() throws Exception {
        UserEntity existingUser = createAndSaveUser("Existing Guest", "existing_guest@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Guest Festival", "guest-festival");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Standard", BigDecimal.valueOf(30.00), 50);

        CreateGuestRegistrationRequest request = new CreateGuestRegistrationRequest(
                ticket.getId(),
                "Existing Guest",
                "existing_guest@test.com",
                "Password123",
                "12345678909",
                "11999999999",
                null,
                BillingMethod.PIX
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations/guest", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(existingUser.getId().toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Should return 400 when guest already has active confirmed registration")
    void shouldReturn400WhenGuestAlreadyHasActiveConfirmedRegistration() throws Exception {
        UserEntity existingUser = createAndSaveUser("Registered Guest", "registered_guest@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Guest Seminar", "guest-seminar");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Standard", BigDecimal.valueOf(30.00), 50);
        createAndSaveRegistration(existingUser, event, ticket, BillingStatus.PAID);

        CreateGuestRegistrationRequest request = new CreateGuestRegistrationRequest(
                ticket.getId(),
                "Registered Guest",
                "registered_guest@test.com",
                "Password123",
                "12345678909",
                "11999999999",
                null,
                BillingMethod.PIX
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations/guest", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should retrieve existing pending registration and billing instead of duplicating")
    void shouldRetrieveExistingPendingRegistrationInsteadOfDuplicating() throws Exception {
        UserEntity existingUser = createAndSaveUser("Pending Guest", "pending_guest@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEvent("Guest Conference", "guest-conference");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Standard", BigDecimal.valueOf(30.00), 50);
        RegistrationEntity registration = createAndSaveRegistration(existingUser, event, ticket, BillingStatus.PENDING);
        BillingEntity billing = createAndSaveBilling(registration, BillingStatus.PENDING, "existing-external-transaction");

        CreateGuestRegistrationRequest request = new CreateGuestRegistrationRequest(
                ticket.getId(),
                "Pending Guest",
                "pending_guest@test.com",
                "Password123",
                "12345678909",
                "11999999999",
                null,
                BillingMethod.PIX
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations/guest", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(registration.getId().toString()))
                .andExpect(jsonPath("$.billingId").value(billing.getId().toString()))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Should return 400 when guest request is invalid")
    void shouldReturn400WhenGuestRequestIsInvalid() throws Exception {
        EventEntity event = createAndSaveEvent("Bad Event", "bad-event");
        EventTicketEntity ticket = createAndSaveEventTicket(event, "Standard", BigDecimal.valueOf(30.00), 50);

        // Blank name and invalid email
        CreateGuestRegistrationRequest request = new CreateGuestRegistrationRequest(
                ticket.getId(),
                "",
                "invalid-email",
                "Password123",
                "12345678909",
                "11999999999",
                null,
                BillingMethod.PIX
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/registrations/guest", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ========== HELPER METHODS ==========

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

    private EventEntity createAndSaveEventStartedSoon(String title, String slug) {
        EventEntity event = new EventEntity();
        event.setId(UUID.randomUUID());
        event.setTitle(title);
        event.setSlug(slug);
        event.setDescription("Description long enough for testing purposes");
        event.setLocation("Main Sanctuary");
        event.setStartDate(LocalDateTime.now().plusHours(24));
        event.setActive(true);
        event.setBannerUrl("http://storage.com/banner.png");
        event.setCreatedAt(LocalDateTime.now());
        return jpaEventRepository.save(event);
    }

    private BillingEntity createAndSaveBilling(RegistrationEntity registration, BillingStatus status, String externalTransactionId) {
        BillingEntity billing = new BillingEntity();
        billing.setId(UUID.randomUUID());
        billing.setRegistration(registration);
        billing.setExternalTransactionId(externalTransactionId);
        billing.setBillingMethod(BillingMethod.PIX);
        billing.setAmount(registration.getPricePaid());
        billing.setStatus(status);
        billing.setDueDate(java.time.LocalDate.now().plusDays(3));
        billing.setCreatedAt(LocalDateTime.now());
        return jpaBillingRepository.save(billing);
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
}
