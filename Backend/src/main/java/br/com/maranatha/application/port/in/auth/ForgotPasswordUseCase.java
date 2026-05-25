package br.com.maranatha.application.port.in.auth;

public interface ForgotPasswordUseCase {
    void execute(ForgotPasswordCommand command);
}
