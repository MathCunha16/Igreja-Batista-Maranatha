package br.com.maranatha.application.port.in.user;

public interface UploadUserPhotoUseCase {
    UploadUserPhotoResult execute(UploadUserPhotoCommand command);
}
