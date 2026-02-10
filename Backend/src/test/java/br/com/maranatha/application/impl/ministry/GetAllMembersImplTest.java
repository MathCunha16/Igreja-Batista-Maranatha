package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.MinistryMemberOutput;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllMembersImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @InjectMocks
    private GetAllMembersImpl useCase;

    @Test
    @DisplayName("Should return a page of members when ministry exists")
    void shouldReturnMembersPageWhenMinistryExists() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        Page<MinistryMemberOutput> expectedPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 0);

        when(ministryRepositoryPort.existsById(ministryId)).thenReturn(true);
        when(ministryRepositoryPort.findMembersByMinistryId(ministryId, page, size)).thenReturn(expectedPage);

        // Act
        Page<MinistryMemberOutput> result = useCase.execute(ministryId, page, size);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEqualTo(expectedPage);

        verify(ministryRepositoryPort, times(1)).existsById(ministryId);
        verify(ministryRepositoryPort, times(1)).findMembersByMinistryId(ministryId, page, size);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ministry does not exist")
    void shouldThrowExceptionWhenMinistryDoesNotExist() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        when(ministryRepositoryPort.existsById(ministryId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(ministryId, page, size))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Ministry")
                .hasMessageContaining(ministryId.toString());

        verify(ministryRepositoryPort, times(1)).existsById(ministryId);
        verify(ministryRepositoryPort, never()).findMembersByMinistryId(any(), anyInt(), anyInt());
    }
}