package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UpdateUserCommand;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateUserImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    @InjectMocks
    private UpdateUserImpl useCase;

    @Test
    @DisplayName("Should update user successfully with all editable fields")
    void shouldUpdateUserSuccessfullyWithAllEditableFields() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setFullName("Old Name");
        user.setEmail("old@email.com");
        user.setHashedPassword("old-hash");
        user.setPhone("11999999999");

        UpdateUserCommand command = new UpdateUserCommand(
                userId,
                "New Name",
                "new@email.com",
                "new-password",
                "11888888888",
                "12345678901"
        );

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.existsByEmail("new@email.com")).thenReturn(false);
        when(userRepositoryPort.existsByCpf("12345678901")).thenReturn(false);
        when(passwordEncoderPort.encode("new-password")).thenReturn("encoded-password");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = useCase.execute(command);

        assertSame(user, result);
        assertEquals("New Name", result.getFullName());
        assertEquals("new@email.com", result.getEmail());
        assertEquals("encoded-password", result.getHashedPassword());
        assertEquals("11888888888", result.getPhone());
        assertEquals("12345678901", result.getCpf());
        assertNotNull(result.getUpdatedAt());
        verify(userRepositoryPort).save(user);
    }

    @Test
    @DisplayName("Should throw exception when user is not found")
    void shouldThrowExceptionWhenUserIsNotFound() {
        UUID userId = UUID.randomUUID();
        UpdateUserCommand command = new UpdateUserCommand(userId, "Name", null, null, null, null);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> useCase.execute(command));

        assertEquals(String.format("%s not found with identifier: %s", "User", userId), exception.getMessage());
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists for another user")
    void shouldThrowExceptionWhenEmailAlreadyExistsForAnotherUser() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("old@email.com");

        UpdateUserCommand command = new UpdateUserCommand(userId, null, "new@email.com", null, null, null);

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.existsByEmail("new@email.com")).thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(ResourceAlreadyExistsException.class,
                () -> useCase.execute(command));

        assertEquals("User already exists with email: new@email.com", exception.getMessage());
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when CPF already exists for another user")
    void shouldThrowExceptionWhenCpfAlreadyExistsForAnotherUser() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        UpdateUserCommand command = new UpdateUserCommand(userId, null, null, null, null, "12345678901");

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.existsByCpf("12345678901")).thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(ResourceAlreadyExistsException.class,
                () -> useCase.execute(command));

        assertEquals("User already exists with cpf: 12345678901", exception.getMessage());
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when trying to change an existing CPF")
    void shouldThrowExceptionWhenTryingToChangeAnExistingCpf() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setCpf("12345678901");

        UpdateUserCommand command = new UpdateUserCommand(userId, null, null, null, null, "10987654321");

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> useCase.execute(command));

        assertEquals("CPF cannot be updated once defined.", exception.getMessage());
        verify(userRepositoryPort, never()).existsByCpf(any());
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should keep current email and CPF when same values are provided")
    void shouldKeepCurrentEmailAndCpfWhenSameValuesAreProvided() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("same@email.com");
        user.setCpf("12345678901");

        UpdateUserCommand command = new UpdateUserCommand(userId, null, "same@email.com", null, null, "12345678901");

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = useCase.execute(command);

        assertSame(user, result);
        assertEquals("same@email.com", result.getEmail());
        assertEquals("12345678901", result.getCpf());
        verify(userRepositoryPort, never()).existsByEmail(any());
        verify(userRepositoryPort, never()).existsByCpf(any());
        verify(userRepositoryPort).save(user);
    }
}
