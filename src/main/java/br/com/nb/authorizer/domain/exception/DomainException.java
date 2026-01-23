package br.com.nb.authorizer.domain.exception;

public sealed class DomainException extends RuntimeException 
    permits AccountNotFoundException, AccountAlreadyInitializedException {
    
    protected DomainException(String message) {
        super(message);
    }
    
    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
