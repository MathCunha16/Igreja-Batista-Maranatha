package br.com.maranatha.adapter.in.web.auth.dto;

public record LoginResponse(String accessToken, Long expiresIn ,String refreshToken) {
}
