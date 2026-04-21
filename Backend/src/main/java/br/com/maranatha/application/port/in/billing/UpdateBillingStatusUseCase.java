package br.com.maranatha.application.port.in.billing;

public interface UpdateBillingStatusUseCase {
    void execute(UpdateBillingStatusCommand command);
}
