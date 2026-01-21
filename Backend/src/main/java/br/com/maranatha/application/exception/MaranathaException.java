package br.com.maranatha.application.exception;

public abstract class MaranathaException extends RuntimeException{
    public MaranathaException(String message) {
        super(message);
    }

    public MaranathaException(String message, Throwable cause) {
        super(message, cause);
    }
}
