package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetMinistryByIdImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @InjectMocks
    private GetMinistryByIdImpl useCase;

    @Test
    @DisplayName("Should return Ministry when it exists")
    void shouldReturnMinistryWhenFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        Ministry expectedMinistry = new Ministry();
        expectedMinistry.setId(id);
        expectedMinistry.setName("Worship Ministry");

        when(ministryRepositoryPort.findById(id)).thenReturn(Optional.of(expectedMinistry));

        // Act
        Ministry result = useCase.execute(id);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("Worship Ministry");

        verify(ministryRepositoryPort, times(1)).findById(id);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when Ministry does not exist")
    void shouldThrowExceptionWhenNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(ministryRepositoryPort.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Ministry")
                .hasMessageContaining(id.toString());

        verify(ministryRepositoryPort, times(1)).findById(id);
    }
}