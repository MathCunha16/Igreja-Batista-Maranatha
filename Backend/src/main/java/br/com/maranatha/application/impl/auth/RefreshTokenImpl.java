package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.exception.InvalidTokenException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.exception.TokenExpiredException;
import br.com.maranatha.application.port.in.auth.LoginOutput;
import br.com.maranatha.application.port.in.auth.RefreshTokenUseCase;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.security.TokenManagementPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.RefreshToken;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class RefreshTokenImpl implements RefreshTokenUseCase {

    private static final long REFRESH_TOKEN_EXPIRATION_DAYS = 7;

    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final TokenManagementPort tokenManagement;
    private final UserRepositoryPort userRepository;

    public RefreshTokenImpl(RefreshTokenRepositoryPort refreshTokenRepository, TokenManagementPort tokenManagement, UserRepositoryPort userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenManagement = tokenManagement;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public LoginOutput refreshToken(String oldRefreshToken) {

        RefreshToken refreshTokenDomain = refreshTokenRepository.findByToken(oldRefreshToken)
                .orElseThrow(() -> new InvalidTokenException("Invalid Refresh Token"));

        if(refreshTokenDomain.isExpired()){
            throw new TokenExpiredException("Refresh Token Expired");
        }

       User user = userRepository.findById(refreshTokenDomain.getUserId())
               .orElseThrow(() -> new ResourceNotFoundException("User", refreshTokenDomain.getUserId()));

        refreshTokenRepository.deleteById(refreshTokenDomain.getId());

       String newAccessToken =  tokenManagement.generateAccessToken(user);
       String newRefreshTokenString = tokenManagement.generateRefreshToken(user);

       RefreshToken newRefreshTokenDomain = new RefreshToken();
       newRefreshTokenDomain.setId(UUID.randomUUID());
       newRefreshTokenDomain.setUserId(user.getId());
       newRefreshTokenDomain.setToken(newRefreshTokenString);
       newRefreshTokenDomain.setExpiresAt(LocalDateTime.now().plusDays(REFRESH_TOKEN_EXPIRATION_DAYS));
       newRefreshTokenDomain.setCreatedAt(LocalDateTime.now());

        refreshTokenRepository.save(newRefreshTokenDomain);

        return new LoginOutput(
                newAccessToken,
                tokenManagement.getAccessTokenExpirationTime(),
                newRefreshTokenString
        );
    }
}
