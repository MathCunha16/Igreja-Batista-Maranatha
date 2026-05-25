package br.com.maranatha.adapter.in.web.auth;

import br.com.maranatha.adapter.in.web.auth.dto.*;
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
    private final ForgotPasswordUseCase forgotPasswordUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    private final AuthWebMapper authWebMapper;

    public AuthController(LoginUseCase loginUseCase, RefreshTokenUseCase refreshTokenUseCase, LogoutUseCase logoutUseCase, ForgotPasswordUseCase forgotPasswordUseCase, ResetPasswordUseCase resetPasswordUseCase, AuthWebMapper authWebMapper) {
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
        this.forgotPasswordUseCase = forgotPasswordUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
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

    @PostMapping("/forgot-password")
    @Override
    public ResponseEntity<Void>forgotPassword(@RequestBody @Valid ForgotPasswordRequest request){
        forgotPasswordUseCase.execute(new ForgotPasswordCommand(request.email()));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    @Override
    public ResponseEntity<Void>resetPassword(@RequestBody @Valid ResetPasswordRequest request){
        resetPasswordUseCase.execute(new ResetPasswordCommand(
                request.token(),
                request.newPassword()
        ));
        return ResponseEntity.ok().build();
    }
}
