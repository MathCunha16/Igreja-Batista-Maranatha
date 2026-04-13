package br.com.maranatha.adapter.in.web.event.ticket;

import br.com.maranatha.adapter.in.web.event.ticket.dto.CreateEventTicketRequest;
import br.com.maranatha.adapter.in.web.event.ticket.dto.EventTicketViewResponse;
import br.com.maranatha.adapter.in.web.event.ticket.dto.UpdateEventTicketRequest;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.event.ticket.*;
import br.com.maranatha.domain.model.EventTicket;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events/{eventId}/tickets")
public class EventTicketController implements EventTicketApi {

    private final CreateEventTicketUseCase createEventTicketUseCase;
    private final GetAllTicketsByEventUseCase getAllTicketsByEventUseCase;
    private final GetTicketByIdAndEventIdUseCase getTicketByIdAndEventIdUseCase;
    private final UpdateEventTicketUseCase updateEventTicketUseCase;
    private final DeactivateEventTicketUseCase deactivateEventTicketUseCase;
    private final EventTicketWebMapper eventTicketWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public EventTicketController(CreateEventTicketUseCase createEventTicketUseCase, GetAllTicketsByEventUseCase getAllTicketsByEventUseCase, GetTicketByIdAndEventIdUseCase getTicketByIdAndEventIdUseCase, UpdateEventTicketUseCase updateEventTicketUseCase, DeactivateEventTicketUseCase deactivateEventTicketUseCase, EventTicketWebMapper eventTicketWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createEventTicketUseCase = createEventTicketUseCase;
        this.getAllTicketsByEventUseCase = getAllTicketsByEventUseCase;
        this.getTicketByIdAndEventIdUseCase = getTicketByIdAndEventIdUseCase;
        this.updateEventTicketUseCase = updateEventTicketUseCase;
        this.deactivateEventTicketUseCase = deactivateEventTicketUseCase;
        this.eventTicketWebMapper = eventTicketWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<EventTicketViewResponse> create(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateEventTicketRequest request
    ){
        CreateEventTicketCommand command = eventTicketWebMapper.toCommand(request, eventId);
        EventTicket eventTicket = createEventTicketUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(eventTicket.getId());
        return ResponseEntity.created(location).body(eventTicketWebMapper.toResponse(eventTicket));
    }

    @GetMapping("/{id}")
    @Override
    public ResponseEntity<EventTicketViewResponse> getByIdAndEventId(
            @PathVariable UUID eventId,
            @PathVariable UUID id
    ){
        EventTicket eventTicket = getTicketByIdAndEventIdUseCase.execute(id, eventId);
        return ResponseEntity.ok(eventTicketWebMapper.toResponse(eventTicket));
    }

    @GetMapping
    @Override
    public ResponseEntity<Page<EventTicketViewResponse>> getAllByEvent(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Page<EventTicket> tickets = getAllTicketsByEventUseCase.execute(eventId, page, size);
        return ResponseEntity.ok(tickets.map(eventTicketWebMapper::toResponse));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<EventTicketViewResponse> update(
            @PathVariable UUID eventId,
            @PathVariable UUID id,
            @RequestBody @Valid UpdateEventTicketRequest request
    ){
        UpdateEventTicketCommand command = eventTicketWebMapper.toUpdateCommand(request, eventId, id);
        EventTicket updatedTicket = updateEventTicketUseCase.execute(command);
        return ResponseEntity.ok(eventTicketWebMapper.toResponse(updatedTicket));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> deactivateEventTicket(
            @PathVariable UUID eventId,
            @PathVariable UUID id
    ){
        deactivateEventTicketUseCase.execute(id, eventId);
        return ResponseEntity.noContent().build();
    }
}
