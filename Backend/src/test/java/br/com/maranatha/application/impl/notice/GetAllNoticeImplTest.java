package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.domain.model.Notice;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllNoticeImplTest {

    @Mock
    private NoticeRepositoryPort noticeRepositoryPort;

    @InjectMocks
    private GetAllNoticeImpl useCase;

    @Test
    @DisplayName("Should return a page of notices successfully")
    void shouldReturnPageOfNotices() {
        // ARRANGE
        int page = 0;
        int size = 10;

        Notice notice = new Notice();
        notice.setId(UUID.randomUUID());
        notice.setTitle("Test Notice");

        List<Notice> noticeList = Collections.singletonList(notice);
        Page<Notice> expectedPage = new PageImpl<>(noticeList, PageRequest.of(page, size), noticeList.size());

        when(noticeRepositoryPort.findAll(page, size)).thenReturn(expectedPage);

        // ACT
        Page<Notice> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(notice.getId(), result.getContent().getFirst().getId());
        assertEquals(page, result.getNumber());
        assertEquals(size, result.getSize());

        verify(noticeRepositoryPort, times(1)).findAll(page, size);
    }

    @Test
    @DisplayName("Should return an empty page when no notices exist")
    void shouldReturnEmptyPageWhenNoNoticesFound() {
        // ARRANGE
        int page = 0;
        int size = 10;

        Page<Notice> emptyPage = Page.empty(PageRequest.of(page, size));

        when(noticeRepositoryPort.findAll(page, size)).thenReturn(emptyPage);

        // ACT
        Page<Notice> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(noticeRepositoryPort, times(1)).findAll(page, size);
    }
}