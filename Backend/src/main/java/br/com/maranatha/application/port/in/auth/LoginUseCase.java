package br.com.maranatha.application.port.in.auth;

public interface LoginUseCase {

    LoginOutput login(LoginCommand command);
}
