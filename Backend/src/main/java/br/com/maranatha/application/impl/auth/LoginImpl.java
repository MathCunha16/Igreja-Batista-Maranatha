package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.exception.InvalidCredentialsException;
import br.com.maranatha.application.port.in.auth.LoginCommand;
import br.com.maranatha.application.port.in.auth.LoginOutput;
import br.com.maranatha.application.port.in.auth.LoginUseCase;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.security.TokenManagementPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.RefreshToken;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class LoginImpl implements LoginUseCase {

    private static final long REFRESH_TOKEN_EXPIRATION_DAYS = 7;

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenManagementPort tokenManagement;
    private final RefreshTokenRepositoryPort refreshTokenRepository;

    public LoginImpl(UserRepositoryPort userRepository, PasswordEncoderPort passwordEncoder, TokenManagementPort tokenManagement, RefreshTokenRepositoryPort refreshTokenRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenManagement = tokenManagement;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional
    public LoginOutput login(LoginCommand command) {

        User user = userRepository.findByEmail(command.email())
                .orElseThrow(InvalidCredentialsException::new);

        if(!passwordEncoder.matches(command.password(), user.getHashedPassword())){
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenManagement.generateAccessToken(user);
        String refreshTokenString = tokenManagement.generateRefreshToken(user);

        RefreshToken refreshTokenDomain = new RefreshToken();
        refreshTokenDomain.setId(UUID.randomUUID());
        refreshTokenDomain.setUserId(user.getId());
        refreshTokenDomain.setToken(refreshTokenString);
        refreshTokenDomain.setExpiresAt(LocalDateTime.now().plusDays(REFRESH_TOKEN_EXPIRATION_DAYS));
        refreshTokenDomain.setCreatedAt(LocalDateTime.now());

        refreshTokenRepository.save(refreshTokenDomain);

        return new LoginOutput(
                accessToken,
                tokenManagement.getAccessTokenExpirationTime(),
                refreshTokenString
        );
    }
}
