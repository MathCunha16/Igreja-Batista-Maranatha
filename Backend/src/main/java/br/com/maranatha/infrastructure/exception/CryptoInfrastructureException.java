package br.com.maranatha.infrastructure.exception;

public class CryptoInfrastructureException extends RuntimeException{

    public CryptoInfrastructureException(String message, Throwable cause) {
        super(message, cause);
    }
}
