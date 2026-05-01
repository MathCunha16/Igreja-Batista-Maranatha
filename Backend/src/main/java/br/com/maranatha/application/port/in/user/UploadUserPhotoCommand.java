package br.com.maranatha.application.port.in.user;

import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public record UploadUserPhotoCommand(
        UUID userId,
        MultipartFile file
) {
}