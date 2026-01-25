package br.com.maranatha.application.port.in.auth;

public interface RefreshTokenUseCase {

    LoginOutput refreshToken(String oldRefreshToken);
}
