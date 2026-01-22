package br.com.nb.authorizer.infrastructure.persistence;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.repository.AccountRepository;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * In-memory implementation of AccountRepository.
 * Thread-safe using AtomicReference for single account storage.
 */
public final class InMemoryAccountRepository implements AccountRepository {
    private final AtomicReference<Account> accountRef = new AtomicReference<>();

    @Override
    public Account save(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }
        accountRef.set(account);
        return account;
    }

    @Override
    public boolean exists() {
        return accountRef.get() != null;
    }

    @Override
    public Optional<Account> find() {
        return Optional.ofNullable(accountRef.get());
    }
}
