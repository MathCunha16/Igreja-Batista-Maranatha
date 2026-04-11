package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllEventsImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private GetAllEventsImpl useCase;

    @Test
    @DisplayName("Should return a page of events")
    void shouldReturnPageOfEvents() {
        // ARRANGE
        int page = 0;
        int size = 10;
        List<Event> eventList = Collections.singletonList(new Event());
        Page<Event> eventPage = new PageImpl<>(eventList);

        when(eventRepositoryPort.findAll(page, size)).thenReturn(eventPage);

        // ACT
        Page<Event> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(eventRepositoryPort).findAll(page, size);
    }
}
