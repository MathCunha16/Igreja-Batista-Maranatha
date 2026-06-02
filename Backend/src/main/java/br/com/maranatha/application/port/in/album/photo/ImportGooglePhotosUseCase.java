package br.com.maranatha.application.port.in.album.photo;

public interface ImportGooglePhotosUseCase {
    void execute(ImportGooglePhotosCommand command);
}
