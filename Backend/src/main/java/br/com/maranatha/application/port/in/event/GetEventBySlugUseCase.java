package br.com.maranatha.application.port.in.event;

public interface GetEventBySlugUseCase {
    GetSpecificEventOutput execute(String slug);
}
