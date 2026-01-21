package br.com.maranatha.application.port.in.user;

import java.io.InputStream;
import java.util.UUID;

public interface UploadUserPhotoUseCase {

    String execute(UUID userId, InputStream photoInputStream, String contentType, String fileName);
}
