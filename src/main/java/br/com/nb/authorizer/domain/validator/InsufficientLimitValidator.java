package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.InsufficientLimitViolation;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.Optional;

/**
 * Validator for insufficient limit violation.
 */
public final class InsufficientLimitValidator implements TransactionValidator {
    @Override
    public Optional<Violation> validate(Account account, Transaction transaction) {
        if (!account.hasSufficientLimit(transaction.getAmount())) {
            return Optional.of(new InsufficientLimitViolation());
        }
        return Optional.empty();
    }
}
