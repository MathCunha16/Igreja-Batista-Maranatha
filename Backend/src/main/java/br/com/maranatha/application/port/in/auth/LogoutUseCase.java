package br.com.maranatha.application.port.in.auth;

public interface LogoutUseCase {

    void logout(String refreshToken);
}
