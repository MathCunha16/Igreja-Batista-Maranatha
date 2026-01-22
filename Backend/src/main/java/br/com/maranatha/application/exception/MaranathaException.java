package br.com.maranatha.application.exception;

public abstract class MaranathaException extends RuntimeException{
    protected MaranathaException(String message) {
        super(message);
    }

    protected MaranathaException(String message, Throwable cause) {
        super(message, cause);
    }
}
