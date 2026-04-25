package br.com.maranatha.application.exception;

public class ExternalServiceException extends MaranathaException {
    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
