package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.application.port.in.user.GetUserSummaryUseCase;
import br.com.maranatha.domain.model.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserSummaryUseCase getUserSummaryUseCase;
    private final UserWebMapper userWebMapper;

    public UserController(CreateUserUseCase createUserUseCase, GetUserSummaryUseCase getUserSummaryUseCase, UserWebMapper userWebMapper) {
        this.createUserUseCase = createUserUseCase;
        this.getUserSummaryUseCase = getUserSummaryUseCase;
        this.userWebMapper = userWebMapper;
    }

    @PostMapping
    public ResponseEntity<CreateUserResponse> create(@RequestBody @Valid CreateUserRequest request,
                                                     UriComponentsBuilder uriBuilder) {

        CreateUserCommand command = userWebMapper.toCommand(request);
        User createdUser = createUserUseCase.create(command);
        CreateUserResponse response = userWebMapper.toCreateResponse(createdUser);

        URI location = uriBuilder.path("/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserSummaryResponse> getMe(@AuthenticationPrincipal Jwt jwt){
        UUID userId = UUID.fromString(jwt.getSubject());

        UserSummaryResponse response = getUserSummaryUseCase.execute(userId);

        return ResponseEntity.ok(response);
    }
}
