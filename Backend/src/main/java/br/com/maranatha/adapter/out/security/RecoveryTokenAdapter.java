package br.com.maranatha.adapter.out.security;

import br.com.maranatha.application.exception.InvalidTokenException;
import br.com.maranatha.application.port.out.security.RecoveryTokenPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import br.com.maranatha.infrastructure.exception.CryptoInfrastructureException;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Date;
import java.util.UUID;

@Component
public class RecoveryTokenAdapter implements RecoveryTokenPort {

    private final SecurityProperties securityProperties;

    public RecoveryTokenAdapter(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    @Override
    public String generateRecoveryToken(User user) {
        try {

            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer("br.com.maranatha")
                    .issueTime(new Date())
                    .subject(user.getId().toString())
                    .expirationTime(new Date(System.currentTimeMillis() + 600000)) // 10 minutes
                    .build();

            Payload payload = new Payload(claims.toJSONObject());
            JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
            JWSObject jwsObject = new JWSObject(header, payload);

            String dynamicSecret = securityProperties.getJwtRecoverySecret() + user.getHashedPassword();
            jwsObject.sign(new MACSigner(dynamicSecret.getBytes(StandardCharsets.UTF_8)));

            return jwsObject.serialize();

        } catch (JOSEException e) {
            throw new CryptoInfrastructureException("Error generating recovery token", e);
        }
    }

    @Override
    public UUID extractUserId(String token) {
        try {
            JWSObject jwsObject = JWSObject.parse(token);
            Payload payload = jwsObject.getPayload();
            JWTClaimsSet claim = JWTClaimsSet.parse(payload.toJSONObject());
            return UUID.fromString(claim.getSubject());

        } catch (ParseException | IllegalArgumentException e) {
            throw new InvalidTokenException();
        }
    }

    @Override
    public void validateRecoveryToken(String token, User user) {
        JWSObject jwsObject;
        try {
            jwsObject = JWSObject.parse(token);
        } catch (ParseException e) {
            throw new InvalidTokenException("Invalid token format");
        }

        JWSVerifier verifier = getJwsVerifier(user);

        try {
            if (!jwsObject.verify(verifier)) {
                throw new InvalidTokenException("Signature verification failed");
            }

            Payload payload = jwsObject.getPayload();
            JWTClaimsSet claim = JWTClaimsSet.parse(payload.toJSONObject());

            if (claim.getExpirationTime().before(new Date())) {
                throw new InvalidTokenException("Token expired");
            }
        } catch (JOSEException | ParseException e) {
            throw new InvalidTokenException("Invalid token payload or signature");
        }
    }

    private @NonNull JWSVerifier getJwsVerifier(User user) {
        String dynamicSecret = securityProperties.getJwtRecoverySecret() + user.getHashedPassword();
        JWSVerifier verifier;
        try {
            verifier = new MACVerifier(dynamicSecret.getBytes(StandardCharsets.UTF_8));
        } catch (JOSEException e) {
            throw new CryptoInfrastructureException("Error initializing token verifier", e);
        }
        return verifier;
    }
}
