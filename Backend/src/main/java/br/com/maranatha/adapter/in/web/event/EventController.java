package br.com.maranatha.adapter.in.web.event;

import br.com.maranatha.adapter.in.web.event.dto.CreateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.EventViewResponse;
import br.com.maranatha.adapter.in.web.event.dto.UpdateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.UpdateEventStatusRequest;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.event.*;
import br.com.maranatha.domain.model.Event;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventController implements EventApi {

    private final GetAllEventsUseCase getAllEventsUseCase;
    private final CreateEventUseCase createEventUseCase;
    private final GetEventBySlugUseCase getEventBySlugUseCase;
    private final GetEventByIdUseCase getEventByIdUseCase;
    private final UpdateEventUseCase updateEventUseCase;
    private final UpdateEventStatusUseCase updateEventStatusUseCase;
    private final DeleteEventUseCase deleteEventUseCase;
    private final CancelEventUseCase cancelEventUseCase;
    private final EventWebMapper eventWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public EventController(GetAllEventsUseCase getAllEventsUseCase, CreateEventUseCase createEventUseCase, GetEventBySlugUseCase getEventBySlugUseCase, GetEventByIdUseCase getEventByIdUseCase, UpdateEventUseCase updateEventUseCase, UpdateEventStatusUseCase updateEventStatusUseCase, DeleteEventUseCase deleteEventUseCase, CancelEventUseCase cancelEventUseCase, EventWebMapper eventWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.getAllEventsUseCase = getAllEventsUseCase;
        this.createEventUseCase = createEventUseCase;
        this.getEventBySlugUseCase = getEventBySlugUseCase;
        this.getEventByIdUseCase = getEventByIdUseCase;
        this.updateEventUseCase = updateEventUseCase;
        this.updateEventStatusUseCase = updateEventStatusUseCase;
        this.deleteEventUseCase = deleteEventUseCase;
        this.cancelEventUseCase = cancelEventUseCase;
        this.eventWebMapper = eventWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @Override
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<EventViewResponse> create(
            @RequestPart("request") @Valid CreateEventRequest request,
            @RequestPart("file") MultipartFile file
    ) {
        CreateEventCommand command = eventWebMapper.toCommand(request, file);
        Event event = createEventUseCase.execute(command);
        EventViewResponse response = eventWebMapper.toResponse(event);
        URI location = uriLocationBuilderHelper.buildLocationUri(event.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Override
    @GetMapping
    public ResponseEntity<Page<EventViewResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<Event> events = getAllEventsUseCase.execute(page, size);
        return ResponseEntity.ok(events.map(eventWebMapper::toResponse));
    }

    @Override
    @GetMapping(value = "/slug/{slug}")
    public ResponseEntity<EventViewResponse> getBySlug(@PathVariable String slug) {
        Event event = getEventBySlugUseCase.execute(slug);
        return ResponseEntity.ok(eventWebMapper.toResponse(event));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<EventViewResponse> getById(@PathVariable UUID id) {
        Event event = getEventByIdUseCase.execute(id);
        return ResponseEntity.ok(eventWebMapper.toResponse(event));
    }

    @Override
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<EventViewResponse> update(
            @PathVariable UUID id,
            @RequestPart("request") @Valid UpdateEventRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        UpdateEventCommand command = eventWebMapper.updateCommand(request, id, file);
        Event updatedEvent = updateEventUseCase.execute(command);
        return ResponseEntity.ok(eventWebMapper.toResponse(updatedEvent));
    }

    @Override
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<EventViewResponse> updateStatus(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateEventStatusRequest request
    ) {
        UpdateEventStatusCommand command = eventWebMapper.toUpdateStatusCommand(id, request);
        Event updatedEvent = updateEventStatusUseCase.execute(command);
        return ResponseEntity.ok(eventWebMapper.toResponse(updatedEvent));
    }

    @Override
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteEventUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {
        cancelEventUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
