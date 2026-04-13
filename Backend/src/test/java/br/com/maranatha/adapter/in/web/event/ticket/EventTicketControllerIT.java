package br.com.maranatha.adapter.in.web.event.ticket;

import br.com.maranatha.adapter.in.web.event.ticket.dto.CreateEventTicketRequest;
import br.com.maranatha.adapter.in.web.event.ticket.dto.UpdateEventTicketRequest;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import br.com.maranatha.adapter.out.persistence.event.SpringDataEventRepository;
import br.com.maranatha.adapter.out.persistence.event.ticket.EventTicketEntity;
import br.com.maranatha.adapter.out.persistence.event.ticket.SpringDataEventTicketRepository;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Integration Tests for EventTicketController")
class EventTicketControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataEventRepository jpaEventRepository;

    @Autowired
    private SpringDataEventTicketRepository jpaEventTicketRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    // ========== CREATE TESTS ==========

    @Test
    @DisplayName("Should create an event ticket successfully (Admin Only)")
    void shouldCreateEventTicketSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin User", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");

        CreateEventTicketRequest request = new CreateEventTicketRequest(
                "Lote 1",
                "Ingresso geral",
                new BigDecimal("50.00"),
                100,
                false,
                null
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/tickets", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/events/[0-9a-fA-F-]{36}/tickets/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Lote 1"))
                .andExpect(jsonPath("$.quantityTotal").value(100))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.isSoldOut").value(false))
                .andExpect(jsonPath("$.isAvailable").value(true));

        assertFalse(jpaEventTicketRepository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Should return 400 when requiresAccessCode is true but code is missing")
    void shouldReturn400WhenAccessCodeIsMissing() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");

        CreateEventTicketRequest request = new CreateEventTicketRequest(
                "VIP",
                "Ingresso VIP",
                BigDecimal.ZERO,
                50,
                true,
                "  " // Blank
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/tickets", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 404 when creating ticket for non-existent event")
    void shouldReturn404WhenEventDoesNotExist() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        CreateEventTicketRequest request = new CreateEventTicketRequest(
                "Lote 1", "Desc", BigDecimal.TEN, 100, false, null
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/tickets", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create ticket")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");

        CreateEventTicketRequest request = new CreateEventTicketRequest(
                "Lote 1", "Desc", BigDecimal.TEN, 100, false, null
        );

        mockMvc.perform(post("/api/v1/events/{eventId}/tickets", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== GET TESTS ==========

    @Test
    @DisplayName("Should list all tickets for an event with pagination")
    void shouldListAllTicketsForEventWithPagination() throws Exception {
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        createAndSaveEventTicketEntity(event, "Ticket 1", BigDecimal.TEN, 50, 0);
        createAndSaveEventTicketEntity(event, "Ticket 2", BigDecimal.ZERO, 20, 0);

        mockMvc.perform(get("/api/v1/events/{eventId}/tickets", event.getId())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    @DisplayName("Should get ticket by ID successfully")
    void shouldGetTicketByIdSuccessfully() throws Exception {
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event, "Special Ticket", BigDecimal.TEN, 100, 0);

        mockMvc.perform(get("/api/v1/events/{eventId}/tickets/{id}", event.getId(), ticket.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ticket.getId().toString()))
                .andExpect(jsonPath("$.title").value("Special Ticket"));
    }

    @Test
    @DisplayName("Should return 404 when getting ticket with mismatched event ID")
    void shouldReturn404OnGetByIdWithMismatchedEvent() throws Exception {
        EventEntity event1 = createAndSaveEventEntity("Event 1", "event-1");
        EventEntity event2 = createAndSaveEventEntity("Event 2", "event-2");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event1, "Ticket 1", BigDecimal.TEN, 100, 0);

        mockMvc.perform(get("/api/v1/events/{eventId}/tickets/{id}", event2.getId(), ticket.getId()))
                .andExpect(status().isNotFound());
    }

    // ========== UPDATE TESTS ==========

    @Test
    @DisplayName("Should update a ticket successfully (Admin Only)")
    void shouldUpdateTicketSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event, "Old Title", BigDecimal.TEN, 100, 0);

        UpdateEventTicketRequest request = new UpdateEventTicketRequest(
                "New Title",
                "New Desc",
                new BigDecimal("20.00"),
                200,
                false,
                null
        );

        mockMvc.perform(patch("/api/v1/events/{eventId}/tickets/{id}", event.getId(), ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.quantityTotal").value(200));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when reducing quantityTotal below quantitySold")
    void shouldReturn400WhenReducingQuantityBelowSold() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event, "Ticket", BigDecimal.TEN, 100, 50); // 50 sold

        UpdateEventTicketRequest request = new UpdateEventTicketRequest(
                "Ticket", "Desc", BigDecimal.TEN, 40, false, null // Trying to set to 40
        );

        mockMvc.perform(patch("/api/v1/events/{eventId}/tickets/{id}", event.getId(), ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update ticket")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event, "Old Title", BigDecimal.TEN, 100, 0);

        UpdateEventTicketRequest request = new UpdateEventTicketRequest(
                "New Title", "New Desc", BigDecimal.TEN, 200, false, null
        );

        mockMvc.perform(patch("/api/v1/events/{eventId}/tickets/{id}", event.getId(), ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== DELETE TESTS ==========

    @Test
    @DisplayName("Should deactivate a ticket successfully (Admin Only)")
    void shouldDeactivateTicketSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event, "Ticket", BigDecimal.TEN, 100, 0);

        mockMvc.perform(delete("/api/v1/events/{eventId}/tickets/{id}", event.getId(), ticket.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        EventTicketEntity updatedTicket = jpaEventTicketRepository.findById(ticket.getId()).orElseThrow();
        assertFalse(updatedTicket.isActive());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to deactivate ticket")
    void shouldReturnForbiddenForNonAdminDeactivate() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventEntity("Main Event", "main-event");
        EventTicketEntity ticket = createAndSaveEventTicketEntity(event, "Ticket", BigDecimal.TEN, 100, 0);

        mockMvc.perform(delete("/api/v1/events/{eventId}/tickets/{id}", event.getId(), ticket.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== HELPER METHODS ==========

    private User createAndSaveUser(String name, String email, UserRole role) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(name);
        user.setEmail(email);
        user.setHashedPassword(passwordEncoderPort.encode("Password123"));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        return userRepositoryPort.save(user);
    }

    private EventEntity createAndSaveEventEntity(String title, String slug) {
        EventEntity entity = new EventEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setSlug(slug);
        entity.setDescription("Description long enough");
        entity.setLocation("Main Hall");
        entity.setStartDate(LocalDateTime.now().plusDays(1));
        entity.setActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        return jpaEventRepository.save(entity);
    }

    private EventTicketEntity createAndSaveEventTicketEntity(EventEntity event, String title, BigDecimal price, int qtyTotal, int qtySold) {
        EventTicketEntity entity = new EventTicketEntity();
        entity.setId(UUID.randomUUID());
        entity.setEvent(event);
        entity.setTitle(title);
        entity.setDescription("Description");
        entity.setPrice(price);
        entity.setQuantityTotal(qtyTotal);
        entity.setQuantitySold(qtySold);
        entity.setRequiresAccessCode(false);
        entity.setActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        return jpaEventTicketRepository.save(entity);
    }
}
