package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.RemoveMembersCommand;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.MinistryMember;
import br.com.maranatha.domain.model.enums.MinistryRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoveMembersImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @InjectMocks
    private RemoveMembersImpl useCase;

    @Test
    @DisplayName("Should remove specified members successfully when they exist")
    void shouldRemoveMembersSuccessfully() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID userToRemove1 = UUID.randomUUID();
        UUID userToRemove2 = UUID.randomUUID();
        UUID userToKeep = UUID.randomUUID();

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);

        // Setup initial members
        MinistryMember member1 = new MinistryMember(ministryId, userToRemove1, MinistryRole.MINISTRY_MEMBER, LocalDateTime.now(), LocalDateTime.now());
        MinistryMember member2 = new MinistryMember(ministryId, userToRemove2, MinistryRole.MINISTRY_MEMBER, LocalDateTime.now(), LocalDateTime.now());
        MinistryMember member3 = new MinistryMember(ministryId, userToKeep, MinistryRole.MINISTRY_LEADER, LocalDateTime.now(), LocalDateTime.now());

        ministry.setMembers(new java.util.ArrayList<>(List.of(member1, member2, member3)));

        RemoveMembersCommand command = new RemoveMembersCommand(ministryId, List.of(userToRemove1, userToRemove2));

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // Act
        useCase.execute(command);

        // Assert
        ArgumentCaptor<Ministry> ministryCaptor = ArgumentCaptor.forClass(Ministry.class);
        verify(ministryRepositoryPort).save(ministryCaptor.capture());

        Ministry savedMinistry = ministryCaptor.getValue();

        assertThat(savedMinistry.getMembers()).hasSize(1);
        assertThat(savedMinistry.getMembers())
                .extracting(MinistryMember::getUserId)
                .containsExactly(userToKeep)
                .doesNotContain(userToRemove1, userToRemove2);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when Ministry does not exist")
    void shouldThrowWhenMinistryNotFound() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        RemoveMembersCommand command = new RemoveMembersCommand(ministryId, List.of(UUID.randomUUID()));

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Ministry")
                .hasMessageContaining(ministryId.toString());

        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when removal list is empty")
    void shouldThrowWhenRemovalListIsEmpty() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        RemoveMembersCommand command = new RemoveMembersCommand(ministryId, Collections.emptyList());

        Ministry ministry = new Ministry();
        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("cannot be empty");

        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when removal list is null")
    void shouldThrowWhenRemovalListIsNull() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        RemoveMembersCommand command = new RemoveMembersCommand(ministryId, null);

        Ministry ministry = new Ministry();
        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(BusinessRuleException.class);

        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when trying to remove a user who is not a member")
    void shouldThrowWhenUserIsNotMember() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID existingUserId = UUID.randomUUID();
        UUID nonMemberUserId = UUID.randomUUID();

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);

        MinistryMember member = new MinistryMember(ministryId, existingUserId, MinistryRole.MINISTRY_MEMBER, LocalDateTime.now(), LocalDateTime.now());
        ministry.setMembers(new java.util.ArrayList<>(List.of(member)));

        // Command includes a user that is NOT in the ministry
        RemoveMembersCommand command = new RemoveMembersCommand(ministryId, List.of(existingUserId, nonMemberUserId));

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User/Member")
                .hasMessageContaining(nonMemberUserId.toString());

        // Ensure state was NOT modified and nothing was saved
        verify(ministryRepositoryPort, never()).save(any());
    }
}