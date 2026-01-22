package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.List;
import java.util.Optional;

/**
 * Strategy interface for transaction validation rules.
 */
@FunctionalInterface
public interface TransactionValidator {
    /**
     * Validates a transaction against an account.
     * 
     * @param account The account to validate against
     * @param transaction The transaction to validate
     * @return Optional violation if validation fails, empty otherwise
     */
    Optional<Violation> validate(Account account, Transaction transaction);
}
