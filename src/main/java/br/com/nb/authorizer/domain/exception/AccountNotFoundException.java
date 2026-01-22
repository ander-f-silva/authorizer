package br.com.nb.authorizer.domain.exception;

/**
 * Exception thrown when an account is not found.
 */
public final class AccountNotFoundException extends DomainException {
    public AccountNotFoundException() {
        super("Account not found");
    }
}
