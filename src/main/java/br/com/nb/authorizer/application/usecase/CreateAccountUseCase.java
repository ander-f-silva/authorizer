package br.com.nb.authorizer.application.usecase;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.exception.AccountAlreadyInitializedException;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.valueobjects.Money;

/**
 * Use case for creating an account.
 * Following Clean Architecture, use cases contain application-specific business logic.
 */
public final class CreateAccountUseCase {
    private final AccountRepository accountRepository;

    public CreateAccountUseCase(AccountRepository accountRepository) {
        if (accountRepository == null) {
            throw new IllegalArgumentException("AccountRepository cannot be null");
        }
        this.accountRepository = accountRepository;
    }

    /**
     * Creates a new account.
     * 
     * @param activeCard Whether the card is active
     * @param availableLimit The available limit
     * @return The created account
     * @throws AccountAlreadyInitializedException if an account already exists
     */
    public Account execute(boolean activeCard, Money availableLimit) {
        if (accountRepository.exists()) {
            throw new AccountAlreadyInitializedException();
        }

        Account account = Account.create(activeCard, availableLimit);
        return accountRepository.save(account);
    }
    
    /**
     * Gets the existing account if it exists.
     * 
     * @return The existing account
     * @throws AccountNotFoundException if no account exists
     */
    public Account getExistingAccount() {
        return accountRepository.find()
            .orElseThrow(() -> new br.com.nb.authorizer.domain.exception.AccountNotFoundException());
    }
}
