package br.com.maranatha.application.port.in.prayer;

public interface CreatePrayerRequestUseCase {
    void execute(CreatePrayerCommand command);
}
