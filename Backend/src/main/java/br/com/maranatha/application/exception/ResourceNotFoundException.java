package br.com.maranatha.application.exception;

public class ResourceNotFoundException extends MaranathaException {
    public ResourceNotFoundException(String resourceName, Object identifier) {
        super(String.format("%s not found with identifier: %s", resourceName, identifier));
    }
}
