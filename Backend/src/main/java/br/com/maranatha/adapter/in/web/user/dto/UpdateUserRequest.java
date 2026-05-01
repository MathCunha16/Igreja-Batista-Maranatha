package br.com.maranatha.adapter.in.web.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record UpdateUserRequest(
        @Size(min = 3, max = 100, message = "Full name must be between 3 and 100 characters")
        String fullName,

        @Email(message = "Invalid email format")
        String email,

        @Size(min = 6, message = "Password too short, min 6 characters")
        @Size(max = 128, message = "Password too long, max 128 characters")
        String password,

        @Pattern(regexp = "\\d{11}", message = "Phone must contain exactly 11 digits")
        String phone,

        @CPF(message = "Invalid CPF format")
        String cpf
) {
}
