package br.com.nb.authorizer.domain.exception;

/**
 * Exception thrown when trying to initialize an account that already exists.
 */
public final class AccountAlreadyInitializedException extends DomainException {
    public AccountAlreadyInitializedException() {
        super("Account already initialized");
    }
}
