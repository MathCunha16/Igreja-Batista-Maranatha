package br.com.maranatha.adapter.in.web.auth;

import br.com.maranatha.adapter.in.web.auth.dto.LoginRequest;
import br.com.maranatha.adapter.in.web.auth.dto.LoginResponse;
import br.com.maranatha.adapter.in.web.auth.dto.LogoutRequest;
import br.com.maranatha.adapter.in.web.auth.dto.RefreshTokenRequest;
import br.com.maranatha.application.port.in.auth.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController  implements AuthApi{

    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final AuthWebMapper authWebMapper;

    public AuthController(LoginUseCase loginUseCase, RefreshTokenUseCase refreshTokenUseCase, LogoutUseCase logoutUseCase, AuthWebMapper authWebMapper) {
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
        this.authWebMapper = authWebMapper;
    }

    @PostMapping("/login")
    @Override
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {

        LoginCommand command = authWebMapper.toCommand(request);

        LoginOutput output = loginUseCase.login(command);

        LoginResponse response = authWebMapper.toResponse(output);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    @Override
    public ResponseEntity<LoginResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request) {

        LoginOutput output = refreshTokenUseCase.refreshToken(request.refreshToken());

        LoginResponse response = authWebMapper.toResponse(output);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Override
    public ResponseEntity<Void> logout(@RequestBody @Valid LogoutRequest request) {
        logoutUseCase.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
