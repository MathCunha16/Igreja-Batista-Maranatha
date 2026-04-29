package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.UrlMapperConfig;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.dto.UploadPhotoResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserDetailResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.in.user.UploadUserPhotoResult;
import br.com.maranatha.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = UrlMapperConfig.class)
public abstract class UserWebMapper {

    public abstract CreateUserCommand toCommand(CreateUserRequest request);

    @Mapping(target = "profileImageUrl", source = "profileImageKey", qualifiedByName = "fullUrl")
    public abstract CreateUserResponse toCreateResponse(User user);

    @Mapping(target = "cpf", source = "cpf", qualifiedByName = "maskCpf")
    @Mapping(target = "profileImageUrl", source = "profileImageKey", qualifiedByName = "fullUrl")
    public abstract UserDetailResponse toDetailResponse(User user);

    @Mapping(target = "profileImageUrl", source = "profileImageKey", qualifiedByName = "fullUrl")
    public abstract UserSummaryResponse toSummaryResponse(User user);

    @Mapping(target = "profilePictureUrl", source = "photoUrl", qualifiedByName = "fullUrl")
    public abstract UploadPhotoResponse toUploadPhotoResponse(UploadUserPhotoResult result);

    // ---- Mask CPF ----
    @Named("maskCpf")
    protected String maskCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return null;
        }
        if (cpf.length() < 11) {
            return "N/A";
        }
        return "***.***." + cpf.substring(6, 9) + "-**";
    }
}
