package br.com.nb.authorizer.domain.exception;

public final class AccountAlreadyInitializedException extends DomainException {
    public AccountAlreadyInitializedException() {
        super("Account already initialized");
    }
}
