package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.AlbumViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.adapter.in.web.album.dto.CreatePhotoRequest;
import br.com.maranatha.adapter.in.web.album.dto.PhotoViewResponse;
import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.application.port.in.album.photo.CreatePhotoCommand;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Photo;
import org.mapstruct.Mapper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AlbumWebMapper {

    AlbumViewResponse toResponse(Album album);

    PhotoViewResponse toPhotoResponse(Photo photo);

    default CreateAlbumCommand toCommand(CreateAlbumRequest request, MultipartFile file) {
        try {
            InputStream inputStream = (file != null) ? file.getInputStream() : null;
            String contentType = (file != null) ? file.getContentType() : null;
            String fileName = (file != null) ? file.getOriginalFilename() : null;

            return new CreateAlbumCommand(
                    request.title(),
                    request.description(),
                    request.cultoId(),
                    request.eventId(),
                    request.externalLinkUrl(),
                    inputStream,
                    contentType,
                    fileName
            );
        } catch (IOException e){
            throw new FileUploadException("Error trying to read file:", e);
        }
    }

    default CreatePhotoCommand toPhotoCommand(UUID albumId, CreatePhotoRequest request, MultipartFile file) {
        try {
            InputStream photoInputStream = file.getInputStream();
            String contentType = file.getContentType();
            String fileName = file.getOriginalFilename();
            String caption = (request != null) ? request.caption() : null;

            return new CreatePhotoCommand(
                    albumId,
                    caption,
                    photoInputStream,
                    contentType,
                    fileName
            );

        } catch (IOException e) {
            throw new FileUploadException("Error trying to read file:", e);
        }

    }
}
