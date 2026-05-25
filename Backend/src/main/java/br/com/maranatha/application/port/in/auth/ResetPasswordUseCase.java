package br.com.maranatha.application.port.in.auth;

public interface ResetPasswordUseCase {
    void execute(ResetPasswordCommand command);
}
