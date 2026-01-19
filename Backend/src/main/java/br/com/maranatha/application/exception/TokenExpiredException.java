package br.com.maranatha.application.exception;

public class TokenExpiredException extends BusinessRuleException {
    public TokenExpiredException(String message) {
        super(message);
    }

    public TokenExpiredException() {
        super("Refresh Token has expired");
    }
}
