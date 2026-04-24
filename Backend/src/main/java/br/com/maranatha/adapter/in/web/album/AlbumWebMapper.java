package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.AlbumViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.domain.model.Album;
import org.mapstruct.Mapper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Mapper(componentModel = "spring")
public interface AlbumWebMapper {

    AlbumViewResponse toResponse(Album album);

    default CreateAlbumCommand toCommand(CreateAlbumRequest request, MultipartFile file) {
        try {
            InputStream inputStream = file.getInputStream();
            String contentType = file.getContentType();
            String fileName = file.getOriginalFilename();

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
}
