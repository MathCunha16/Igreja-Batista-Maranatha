package br.com.maranatha.application.exception;

public class ResourceAlreadyExistsException extends MaranathaException {
    public ResourceAlreadyExistsException(String resourceName, String attribute, Object value) {
        super(String.format("%s already exists with %s: %s", resourceName, attribute, value));
    }
}