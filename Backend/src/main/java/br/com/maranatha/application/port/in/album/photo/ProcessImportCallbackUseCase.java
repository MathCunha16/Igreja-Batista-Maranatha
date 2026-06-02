package br.com.maranatha.application.port.in.album.photo;

public interface ProcessImportCallbackUseCase {
    void execute(ProcessImportCallbackCommand command);
}
