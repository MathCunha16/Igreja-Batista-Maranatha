package br.com.maranatha.application.port.in.album.photo;

import java.util.UUID;

public interface DeletePhotoUseCase {
    void execute(UUID photoId);
}
