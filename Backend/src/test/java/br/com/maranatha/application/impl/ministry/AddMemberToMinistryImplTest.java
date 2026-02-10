package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.AddMembersToMinistryCommand;
import br.com.maranatha.application.port.in.ministry.NewMinistryMemberInput;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.MinistryMember;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.MinistryRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddMemberToMinistryImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private AddMemberToMinistryImpl useCase;

    @Test
    @DisplayName("Should add members successfully when all data is valid")
    void shouldAddMembersSuccessfully() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);

        // Ensure the ministry starts with no members relevant to this test
        // (Assuming Ministry has a setMembers or initializes an empty list)

        User user1 = new User();
        user1.setId(userId1);
        User user2 = new User();
        user2.setId(userId2);

        List<NewMinistryMemberInput> inputs = List.of(
                new NewMinistryMemberInput(userId1, MinistryRole.MINISTRY_LEADER),
                new NewMinistryMemberInput(userId2, MinistryRole.MINISTRY_MEMBER)
        );

        AddMembersToMinistryCommand command = new AddMembersToMinistryCommand(ministryId, inputs);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));
        when(userRepositoryPort.findAllById(anyList())).thenReturn(List.of(user1, user2));

        // Act
        useCase.execute(command);

        // Assert
        ArgumentCaptor<Ministry> ministryCaptor = ArgumentCaptor.forClass(Ministry.class);
        verify(ministryRepositoryPort).save(ministryCaptor.capture());

        Ministry savedMinistry = ministryCaptor.getValue();
        assertThat(savedMinistry.getMembers()).hasSize(2);

        // Verify specific details of added members
        assertThat(savedMinistry.getMembers())
                .extracting(MinistryMember::getUserId)
                .containsExactlyInAnyOrder(userId1, userId2);

        assertThat(savedMinistry.getMembers())
                .extracting(MinistryMember::getRole)
                .containsExactlyInAnyOrder(MinistryRole.MINISTRY_LEADER, MinistryRole.MINISTRY_MEMBER);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when Ministry does not exist")
    void shouldThrowWhenMinistryNotFound() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        List<NewMinistryMemberInput> inputs = List.of(
                new NewMinistryMemberInput(UUID.randomUUID(), MinistryRole.MINISTRY_MEMBER)
        );
        AddMembersToMinistryCommand command = new AddMembersToMinistryCommand(ministryId, inputs);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Ministry");

        verify(userRepositoryPort, never()).findAllById(any());
        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when request contains duplicate User IDs")
    void shouldThrowWhenRequestHasDuplicateUserIds() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        // Create input list with same user ID twice
        List<NewMinistryMemberInput> inputs = List.of(
                new NewMinistryMemberInput(userId, MinistryRole.MINISTRY_MEMBER),
                new NewMinistryMemberInput(userId, MinistryRole.MINISTRY_LEADER)
        );
        AddMembersToMinistryCommand command = new AddMembersToMinistryCommand(ministryId, inputs);

        Ministry ministry = new Ministry();
        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate userIds");

        verify(userRepositoryPort, never()).findAllById(any());
        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when one or more Users do not exist")
    void shouldThrowWhenUsersNotFound() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID existingUserId = UUID.randomUUID();
        UUID nonExistingUserId = UUID.randomUUID();

        Ministry ministry = new Ministry();
        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        List<NewMinistryMemberInput> inputs = List.of(
                new NewMinistryMemberInput(existingUserId, MinistryRole.MINISTRY_MEMBER),
                new NewMinistryMemberInput(nonExistingUserId, MinistryRole.MINISTRY_MEMBER)
        );
        AddMembersToMinistryCommand command = new AddMembersToMinistryCommand(ministryId, inputs);

        User existingUser = new User();
        existingUser.setId(existingUserId);

        // Repo returns only one user
        when(userRepositoryPort.findAllById(anyList())).thenReturn(List.of(existingUser));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User"); // Should mention User resource

        verify(ministryRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when User is already a member")
    void shouldThrowWhenUserIsAlreadyMember() {
        // Arrange
        UUID ministryId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Ministry ministry = new Ministry();
        ministry.setId(ministryId);

        // Simulating that the user is already a member in the domain model
        MinistryMember existingMember = new MinistryMember(
                ministryId,
                userId,
                MinistryRole.MINISTRY_MEMBER,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        ministry.addMember(existingMember);

        when(ministryRepositoryPort.findById(ministryId)).thenReturn(Optional.of(ministry));

        List<NewMinistryMemberInput> inputs = List.of(
                new NewMinistryMemberInput(userId, MinistryRole.MINISTRY_LEADER) // Trying to add again
        );
        AddMembersToMinistryCommand command = new AddMembersToMinistryCommand(ministryId, inputs);

        User user = new User();
        user.setId(userId);
        when(userRepositoryPort.findAllById(anyList())).thenReturn(List.of(user));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("Ministry")
                .hasMessageContaining("Member");

        verify(ministryRepositoryPort, never()).save(any());
    }
}