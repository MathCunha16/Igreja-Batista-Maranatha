package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserDetailResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.util.UriComponentsBuilder;

@Mapper(componentModel = "spring")
public abstract class UserWebMapper {

    @Autowired
    protected StorageProperties storageProperties;

    public abstract CreateUserCommand toCommand(CreateUserRequest request);

    @Mapping(target = "profileImageKey", expression = "java(getFullUrl(user.getProfileImageKey()))")
    public abstract CreateUserResponse toCreateResponse(User user);

    @Mapping(target = "cpf", source = "cpf", qualifiedByName = "maskCpf")
    public abstract UserDetailResponse toDetailResponse(User user);

    public abstract UserSummaryResponse toSummaryResponse(User user);

    @Named("fullUrl")
    protected String getFullUrl(String key) {
        if (key == null) return null;
        if (key.startsWith("http")) return key;

        String baseUrl = storageProperties.getPublicUrl();
        
        // Remove leading slash from key if present to avoid double slashes
        String normalizedKey = key.startsWith("/") ? key.substring(1) : key;
        
        return UriComponentsBuilder.fromUriString(baseUrl)
                .path("/")
                .path(normalizedKey)
                .build()
                .encode()
                .toUriString();
    }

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