package br.com.maranatha.application.port.out;

import br.com.maranatha.domain.model.User;

public interface TokenManagementPort {

    String generateAccessToken(User user);

    String generateRefreshToken(User user);

    Long getAccessTokenExpirationTime();
}
