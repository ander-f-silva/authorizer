package br.com.nb.authorizer.domain.exception;

public final class AccountNotFoundException extends DomainException {
    public AccountNotFoundException() {
        super("Account not found");
    }
}
