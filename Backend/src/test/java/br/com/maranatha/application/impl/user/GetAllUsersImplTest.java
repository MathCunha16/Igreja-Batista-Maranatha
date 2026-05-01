package br.com.maranatha.application.impl.user;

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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAllUsersImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private GetAllUsersImpl useCase;

    @Test
    @DisplayName("Should return paginated users successfully")
    void shouldReturnPaginatedUsersSuccessfully() {
        int page = 0;
        int size = 10;
        Page<User> expectedPage = new PageImpl<>(List.of(new User(), new User()));

        when(userRepositoryPort.findAll(page, size)).thenReturn(expectedPage);

        Page<User> result = useCase.execute(page, size);

        assertSame(expectedPage, result);
        assertEquals(2, result.getContent().size());
        verify(userRepositoryPort, times(1)).findAll(page, size);
    }
}
