package br.com.maranatha.application.exception;

public class InvalidTokenException extends BusinessRuleException {
    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException() {
        super("Invalid Refresh Token");
    }
}