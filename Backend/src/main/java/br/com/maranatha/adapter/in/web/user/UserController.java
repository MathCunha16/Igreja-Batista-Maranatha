package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.mapper.UserWebMapper;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.domain.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final UserWebMapper userWebMapper;

    public UserController(CreateUserUseCase createUserUseCase, UserWebMapper userWebMapper) {
        this.createUserUseCase = createUserUseCase;
        this.userWebMapper = userWebMapper;
    }

    @PostMapping
    public ResponseEntity<CreateUserResponse> create(@RequestBody CreateUserRequest request,
                                                     UriComponentsBuilder uriBuilder) {

        CreateUserCommand command = userWebMapper.toCommand(request);
        User createdUser = createUserUseCase.create(command);
        CreateUserResponse response = userWebMapper.toCreateResponse(createdUser);

        URI location = uriBuilder.path("/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);

    }
}
