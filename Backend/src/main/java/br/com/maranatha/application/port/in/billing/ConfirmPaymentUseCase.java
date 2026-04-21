package br.com.maranatha.application.port.in.billing;

public interface ConfirmPaymentUseCase {
    void execute(ProcessPaymentCommand command);
}
