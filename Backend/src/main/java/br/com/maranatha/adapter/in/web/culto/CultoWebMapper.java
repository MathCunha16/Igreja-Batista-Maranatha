package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.*;
import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.in.culto.CreateCultoCommand;
import br.com.maranatha.application.port.in.culto.GetCultoByIdOutput;
import br.com.maranatha.application.port.in.culto.SetListItemCommand;
import br.com.maranatha.application.port.in.culto.UpdateCultoCommand;
import br.com.maranatha.domain.model.Culto;
import br.com.maranatha.domain.model.CultoSetlistItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface CultoWebMapper {

    SetListItemCommand toCommand(SetListItemRequest request);

    List<SetListItemCommand> toCommandList(List<SetListItemRequest> request);

    @Mapping(target = "setList", expression = "java(toResponseList(culto.getOrderedSetlist()))")
    CultoViewResponse toResponse(Culto culto);

    @Mapping(target = "id", source = "culto.id")
    @Mapping(target = "title", source = "culto.title")
    @Mapping(target = "date", source = "culto.date")
    @Mapping(target = "description", source = "culto.description")
    @Mapping(target = "preacherName", source = "culto.preacherName")
    @Mapping(target = "documentUrl", source = "culto.documentUrl")
    @Mapping(target = "youtubeVideoId", source = "culto.youtubeVideoId")
    @Mapping(target = "thumbnailUrl", source = "culto.thumbnailUrl")
    @Mapping(target = "setList", expression = "java(toResponseList(output.culto().getOrderedSetlist()))")
    @Mapping(target = "createdAt", source = "culto.createdAt")
    @Mapping(target = "hasLinkedAlbum", source = "hasLinkedAlbum")
    GetCultoByIdResponse toResponseById(GetCultoByIdOutput output);

    CultoListResponse toListResponse(Culto culto);

    @Mapping(target = "songId", source = "songId")
    @Mapping(target = "title", source = "song.title")
    @Mapping(target = "artist", source = "song.artist")
    @Mapping(target = "position", source = "position")
    SetListItemResponse toResponse(CultoSetlistItem domain);

    List<SetListItemResponse> toResponseList(List<CultoSetlistItem> domain);

    default List<SetListItemCommand> toCommandListFromWeb(List<SetListItemRequest> requests) {
        return this.toCommandList(requests);
    }

    default UpdateCultoCommand updateCommand(UpdateCultoRequest request, UUID id, MultipartFile file) {
        try {
            boolean hasFile = file != null && !file.isEmpty();

            List<SetListItemCommand> setList = request.setList() != null
                    ? this.toCommandList(request.setList())
                    : null;

            InputStream inputStream = hasFile ? file.getInputStream() : null;
            String contentType = hasFile ? file.getContentType() : null;
            String fileName = hasFile ? file.getOriginalFilename() : null;

            return new UpdateCultoCommand(
                    id,
                    request.title(),
                    request.date(),
                    request.description(),
                    request.preacherName(),
                    request.documentUrl(),
                    request.youtubeVideoUrl(),
                    inputStream,
                    contentType,
                    fileName,
                    setList
            );

        } catch (IOException e) {
            throw new FileUploadException("Error trying to read file:", e);
        }
    }

    default CreateCultoCommand toCommand(CreateCultoRequest request, MultipartFile file) {
        try {
            boolean hasFile = file != null && !file.isEmpty();

            List<SetListItemCommand> setList = request.setList() != null
                    ? this.toCommandList(request.setList())
                    : Collections.emptyList();

            InputStream inputStream = hasFile ? file.getInputStream() : null;
            String contentType = hasFile ? file.getContentType() : null;
            String fileName = hasFile ? file.getOriginalFilename() : null;

            return new CreateCultoCommand(
                    request.title(),
                    request.date(),
                    request.description(),
                    request.preacherName(),
                    request.documentUrl(),
                    request.youtubeVideoUrl(),
                    inputStream,
                    contentType,
                    fileName,
                    setList
            );

        } catch (IOException e) {
            throw new FileUploadException("Error trying to read file:", e);
        }
    }

}
