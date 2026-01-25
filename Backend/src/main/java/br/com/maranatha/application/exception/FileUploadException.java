package br.com.maranatha.application.exception;

public class FileUploadException extends MaranathaException {

    public FileUploadException(String message) {
        super(message);
    }

    public FileUploadException(String message, Throwable cause) {
        super(message, cause);
    }

}
