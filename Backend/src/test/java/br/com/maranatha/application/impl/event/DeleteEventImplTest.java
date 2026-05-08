package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteEventImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private DeleteEventImpl deleteEventUseCase;

    private UUID eventId;
    private Event event;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        event = new Event();
        event.setId(eventId);
        event.setBannerUrl("http://localhost:9000/maranatha/events/image.jpg");
    }

    @Test
    void shouldDeleteEventAndImageSuccessfully() {
        String fileKey = "events/image.jpg";
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(registrationRepositoryPort.existsByEventId(eventId)).thenReturn(false);
        when(fileStorageUtil.extractFileKeyFromUrl(event.getBannerUrl())).thenReturn(fileKey);

        deleteEventUseCase.execute(eventId);

        verify(registrationRepositoryPort).existsByEventId(eventId);
        verify(fileStorageUtil).extractFileKeyFromUrl(event.getBannerUrl());
        verify(fileStorageUtil).deleteSilently(fileStoragePort, fileKey);
        verify(eventTicketRepositoryPort).deleteAllByEventId(eventId);
        verify(eventRepositoryPort).deleteById(eventId);
    }

    @Test
    void shouldDeleteEventSuccessfullyEvenIfBannerUrlIsNull() {
        event.setBannerUrl(null);
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(registrationRepositoryPort.existsByEventId(eventId)).thenReturn(false);

        deleteEventUseCase.execute(eventId);

        verify(registrationRepositoryPort).existsByEventId(eventId);
        verify(fileStorageUtil, never()).extractFileKeyFromUrl(anyString());
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
        verify(eventTicketRepositoryPort).deleteAllByEventId(eventId);
        verify(eventRepositoryPort).deleteById(eventId);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> deleteEventUseCase.execute(eventId));
        verify(registrationRepositoryPort, never()).existsByEventId(any());
        verify(eventTicketRepositoryPort, never()).deleteAllByEventId(any());
        verify(eventRepositoryPort, never()).deleteById(any());
        verify(fileStoragePort, never()).delete(anyString());
    }

    @Test
    void shouldThrowExceptionWhenEventHasRegistrations() {
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(registrationRepositoryPort.existsByEventId(eventId)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> deleteEventUseCase.execute(eventId));

        verify(eventTicketRepositoryPort, never()).deleteAllByEventId(any());
        verify(eventRepositoryPort, never()).deleteById(any());
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
    }
}
