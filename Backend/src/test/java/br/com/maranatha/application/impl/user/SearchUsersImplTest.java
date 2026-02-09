package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.port.in.user.SearchUsersQuery;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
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
class SearchUsersImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private SearchUsersImpl useCase;

    @Test
    @DisplayName("Should return a paged list of users when search term is provided")
    void shouldReturnPagedUsersWhenSearchTermIsProvided() {
        // ARRANGE
        String searchTerm = "Matheus";
        int page = 0;
        int size = 10;
        SearchUsersQuery query = new SearchUsersQuery(searchTerm, page, size);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName("Matheus Cunha");
        user.setEmail("matheus@email.com");

        Page<User> expectedPage = new PageImpl<>(List.of(user), PageRequest.of(page, size), 1);

        when(userRepositoryPort.search(searchTerm, page, size)).thenReturn(expectedPage);

        // ACT
        Page<User> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());
        assertEquals(user.getId(), result.getContent().getFirst().getId());
        assertEquals(user.getFullName(), result.getContent().getFirst().getFullName());

        verify(userRepositoryPort, times(1)).search(searchTerm, page, size);
    }

    @Test
    @DisplayName("Should return a paged list of all users when search term is null")
    void shouldReturnPagedUsersWhenSearchTermIsNull() {
        // ARRANGE
        String searchTerm = null;
        int page = 0;
        int size = 20;
        SearchUsersQuery query = new SearchUsersQuery(searchTerm, page, size);

        User user1 = new User();
        user1.setFullName("User One");
        User user2 = new User();
        user2.setFullName("User Two");

        Page<User> expectedPage = new PageImpl<>(List.of(user1, user2), PageRequest.of(page, size), 2);

        when(userRepositoryPort.search(searchTerm, page, size)).thenReturn(expectedPage);

        // ACT
        Page<User> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        verify(userRepositoryPort, times(1)).search(searchTerm, page, size);
    }

    @Test
    @DisplayName("Should return an empty page when no users match the criteria")
    void shouldReturnEmptyPageWhenNoMatchFound() {
        // ARRANGE
        String searchTerm = "NonExistentUser";
        int page = 0;
        int size = 10;
        SearchUsersQuery query = new SearchUsersQuery(searchTerm, page, size);

        Page<User> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 0);

        when(userRepositoryPort.search(searchTerm, page, size)).thenReturn(emptyPage);

        // ACT
        Page<User> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(userRepositoryPort, times(1)).search(searchTerm, page, size);
    }
}