package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.DoubledTransactionViolation;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.Optional;

/**
 * Validator for doubled transaction violation.
 */
public final class DoubledTransactionValidator implements TransactionValidator {
    @Override
    public Optional<Violation> validate(Account account, Transaction transaction) {
        if (account.hasDoubledTransaction(transaction)) {
            return Optional.of(new DoubledTransactionViolation());
        }
        return Optional.empty();
    }
}
