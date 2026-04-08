package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoRequest;
import br.com.maranatha.adapter.in.web.culto.dto.CultoViewResponse;
import br.com.maranatha.adapter.in.web.culto.dto.SetListItemRequest;
import br.com.maranatha.adapter.in.web.culto.dto.UpdateCultoRequest;
import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.in.culto.CreateCultoCommand;
import br.com.maranatha.application.port.in.culto.SetListItemCommand;
import br.com.maranatha.application.port.in.culto.UpdateCultoCommand;
import br.com.maranatha.domain.model.Culto;
import org.mapstruct.Mapper;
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

    CultoViewResponse toResponse(Culto culto);

    default UpdateCultoCommand updateCommand(UpdateCultoRequest request, UUID id, MultipartFile file) {
        try {
            boolean hasFile = file != null && !file.isEmpty();

            List<SetListItemCommand> setList = request.setList() != null
                    ? this.toCommandList(request.setList())
                    : Collections.emptyList();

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
