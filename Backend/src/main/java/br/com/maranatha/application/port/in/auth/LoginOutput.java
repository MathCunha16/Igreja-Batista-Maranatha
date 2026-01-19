package br.com.maranatha.application.port.in.auth;

public record LoginOutput(String accessToken, Long expiresIn ,String refreshToken){}
