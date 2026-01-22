package br.com.nb.authorizer.domain.exception;

/**
 * Base sealed class for domain exceptions.
 * Using sealed classes (Java 17+) to control which exceptions can extend this.
 */
public sealed class DomainException extends RuntimeException 
    permits AccountNotFoundException, AccountAlreadyInitializedException {
    
    protected DomainException(String message) {
        super(message);
    }
    
    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
