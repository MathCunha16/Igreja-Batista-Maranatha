package br.com.maranatha.application.exception;

public class ForbiddenAccessException extends MaranathaException{
    public ForbiddenAccessException(String message) {
        super(message);
    }
}
