package br.com.maranatha.adapter.in.web.user.mapper;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserDetailResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserWebMapper {

    // Input: Request (Web) to -> Command (Application/Core)
    CreateUserCommand toCommand(CreateUserRequest request);

    // Output: User (Domain) -> CreateResponse (just id)
    CreateUserResponse toCreateResponse(User user);

    @Mapping(target = "cpf", source = "cpf", qualifiedByName = "maskCpf")
    UserDetailResponse toDetailResponse(User user);

    UserSummaryResponse toSummaryResponse(User user);

    // ---- Method to mask CPF for safety (e.g., 123.456.789-00 -> ***.***.789-**) ----
    @Named(("maskCpf"))
    default String maskCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return null;
        }
        if (cpf.length() < 11) {
            return "N/A";
        }

        return "***.***." + cpf.substring(6, 9) + "-**";
    }
}
