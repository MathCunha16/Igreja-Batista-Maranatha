package br.com.maranatha.application.exception;

public class InvalidCredentialsException extends MaranathaException{
    public InvalidCredentialsException() {
        super("Invalid email or password.");
    }
}
