package br.com.maranatha.adapter.in.web.auth;

import br.com.maranatha.adapter.in.web.auth.dto.LoginRequest;
import br.com.maranatha.adapter.in.web.auth.dto.LoginResponse;
import br.com.maranatha.application.port.in.auth.LoginCommand;
import br.com.maranatha.application.port.in.auth.LoginOutput;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthWebMapper {

    // Entrada: Request (Web DTO) -> Command (Core Input)
    LoginCommand toCommand(LoginRequest request);

    // Saída: Output (Core Output) -> Response (Web DTO)
    LoginResponse toResponse(LoginOutput output);
}