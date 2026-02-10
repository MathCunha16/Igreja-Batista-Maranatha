package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.UpdateMemberRoleCommand;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.enums.MinistryRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateMemberRoleImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @InjectMocks
    private UpdateMemberRoleImpl useCase;

    @Test
    @DisplayName("Should update member role and save ministry when valid")
    void shouldUpdateMemberRoleAndSave() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        MinistryRole newRole = MinistryRole.MINISTRY_LEADER;
        UpdateMemberRoleCommand command = new UpdateMemberRoleCommand(ministryId, memberId, newRole);

        Ministry ministryMock = mock(Ministry.class);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministryMock));

        // Act
        useCase.execute(command);

        // Assert
        verify(ministryMock, times(1)).updateMemberRole(memberId, newRole);
        verify(ministryRepositoryPort, times(1)).save(ministryMock);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ministry does not exist")
    void shouldThrowExceptionWhenMinistryNotFound() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UpdateMemberRoleCommand command = new UpdateMemberRoleCommand(ministryId, UUID.randomUUID(), MinistryRole.MINISTRY_LEADER);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Ministry")
                .hasMessageContaining(ministryId.toString());

        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should propagate BusinessRuleException and not save when domain logic fails (e.g., removing last leader)")
    void shouldPropagateExceptionWhenDomainRuleFails() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        MinistryRole newRole = MinistryRole.MINISTRY_MEMBER; // Trying to demote
        UpdateMemberRoleCommand command = new UpdateMemberRoleCommand(ministryId, memberId, newRole);

        Ministry ministryMock = mock(Ministry.class);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministryMock));

        // Simulate the Domain Entity throwing the exception
        doThrow(new BusinessRuleException("Ministry must have at least one member with role Leader"))
                .when(ministryMock).updateMemberRole(memberId, newRole);

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Ministry must have at least one member with role Leader");

        verify(ministryRepositoryPort, never()).save(any());
    }
}