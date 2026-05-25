package br.com.maranatha.application.port.out.security;

import br.com.maranatha.domain.model.User;

import java.util.UUID;

public interface RecoveryTokenPort {

    String generateRecoveryToken(User user);

    UUID extractUserId(String token);

    void validateRecoveryToken(String token, User user);
}