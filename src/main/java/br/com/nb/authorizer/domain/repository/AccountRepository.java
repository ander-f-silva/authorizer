package br.com.nb.authorizer.domain.repository;

import br.com.nb.authorizer.domain.Account;

import java.util.Optional;

/**
 * Repository interface for Account domain entity.
 * Following Clean Architecture, this is defined in the domain layer.
 */
public interface AccountRepository {
    /**
     * Saves an account.
     * 
     * @param account The account to save
     * @return The saved account
     */
    Account save(Account account);

    /**
     * Checks if an account exists.
     * 
     * @return true if an account exists, false otherwise
     */
    boolean exists();

    /**
     * Finds the account.
     * 
     * @return Optional containing the account if found, empty otherwise
     */
    Optional<Account> find();
}
