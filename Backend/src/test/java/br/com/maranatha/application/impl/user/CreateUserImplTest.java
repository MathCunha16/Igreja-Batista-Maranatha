package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.event.user.UserRegisteredEvent;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    @Mock
    private ApplicationEventPublisher publisher;

    private CreateUserImpl useCase;

    private final String defaultProfileImageKey = "defaults/user-avatar.png";

    @BeforeEach
    void setUp() {
        useCase = new CreateUserImpl(
                userRepositoryPort,
                passwordEncoderPort,
                defaultProfileImageKey,
                publisher
        );
    }

    @Test
    @DisplayName("Must create a new user with a non existent e-mail")
    void shouldCreateANewUserSuccessfully() {
        // ARRANGE
        CreateUserCommand command = new CreateUserCommand(
                "Matheus Prado",
                "matheus@gmail.com",
                "Password123"
        );

        when(userRepositoryPort.existsByEmail(command.email())).thenReturn(false);
        when(passwordEncoderPort.encode(command.password())).thenReturn("hashedPassword");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(UUID.randomUUID());
            return savedUser;
        });

        // ACT
        User result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Matheus Prado", result.getFullName());
        assertEquals("matheus@gmail.com", result.getEmail());
        assertEquals("hashedPassword", result.getHashedPassword());
        assertEquals(defaultProfileImageKey, result.getProfileImageKey());

        verify(userRepositoryPort, times(1)).existsByEmail(command.email());
        verify(passwordEncoderPort, times(1)).encode(command.password());
        verify(userRepositoryPort, times(1)).save(any(User.class));
        verify(publisher, times(1)).publishEvent(any(UserRegisteredEvent.class));
    }

    @Test
    @DisplayName("Should throw a exception when email already exists")
    void shouldThrowExceptionWhenEmailExists(){
        //ARRANGE
        CreateUserCommand command = new CreateUserCommand(
                "Matheus Prado",
                "duplicatedemail@gmail.com",
                "Password123"
        );

        when(userRepositoryPort.existsByEmail(command.email())).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));

        verify(userRepositoryPort, never()).save(any());
        verify(passwordEncoderPort, never()).encode(any());
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("Should call dependencies in the correct order")
    void shouldCallDependenciesInCorrectOrder() {
        // ARRANGE
        CreateUserCommand command = new CreateUserCommand(
                "Matheus Prado",
                "matheus@gmail.com",
                "Password123"
        );

        when(userRepositoryPort.existsByEmail(command.email())).thenReturn(false);
        when(passwordEncoderPort.encode(command.password())).thenReturn("hashedPassword");
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(UUID.randomUUID());
            return savedUser;
        });

        // ACT
        useCase.execute(command);

        // ASSERT
        InOrder inOrder = inOrder(userRepositoryPort, passwordEncoderPort, publisher);

        inOrder.verify(userRepositoryPort).existsByEmail(command.email());
        inOrder.verify(passwordEncoderPort).encode(command.password());
        inOrder.verify(userRepositoryPort).save(any(User.class));
        inOrder.verify(publisher).publishEvent(any(UserRegisteredEvent.class));
    }
}
