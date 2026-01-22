package br.com.nb.authorizer.application.usecase;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.exception.AccountNotFoundException;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.validator.TransactionValidationChain;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.List;

/**
 * Use case for authorizing a transaction.
 * Contains the application logic for transaction authorization.
 */
public final class AuthorizeTransactionUseCase {
    private final AccountRepository accountRepository;
    private final TransactionValidationChain validationChain;

    public AuthorizeTransactionUseCase(
            AccountRepository accountRepository,
            TransactionValidationChain validationChain) {
        if (accountRepository == null) {
            throw new IllegalArgumentException("AccountRepository cannot be null");
        }
        if (validationChain == null) {
            throw new IllegalArgumentException("TransactionValidationChain cannot be null");
        }
        this.accountRepository = accountRepository;
        this.validationChain = validationChain;
    }

    /**
     * Result of transaction authorization.
     */
    public record AuthorizationResult(Account account, List<Violation> violations) {
        public boolean isAuthorized() {
            return violations.isEmpty();
        }
    }

    /**
     * Authorizes a transaction.
     * 
     * @param transaction The transaction to authorize
     * @return Authorization result containing the account and any violations
     * @throws AccountNotFoundException if no account exists
     */
    public AuthorizationResult execute(Transaction transaction) {
        Account account = accountRepository.find()
            .orElseThrow(AccountNotFoundException::new);

        List<Violation> violations = validationChain.validateAll(account, transaction);

        if (violations.isEmpty()) {
            Account updatedAccount = account.authorizeTransaction(transaction);
            accountRepository.save(updatedAccount);
            return new AuthorizationResult(updatedAccount, violations);
        }

        return new AuthorizationResult(account, violations);
    }
}
