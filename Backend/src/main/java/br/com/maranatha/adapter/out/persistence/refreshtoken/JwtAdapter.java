package br.com.maranatha.adapter.out.persistence.refreshtoken;

import br.com.maranatha.application.port.out.TokenManagementPort;
import br.com.maranatha.domain.model.User;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class JwtAdapter implements TokenManagementPort {

    private final JwtEncoder jwtEncoder;

    public JwtAdapter(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    @Override
    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        long expiresIn = 900L; // 15 minutes

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("br.com.maranatha")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .subject(user.getId().toString())
                .claim("role", "ROLE_" + user.getRole().toString())
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    @Override
    public String generateRefreshToken(User user) {
        return UUID.randomUUID().toString();
    }

    @Override
    public Long getAccessTokenExpirationTime() {
        return 900L;
    }
}
