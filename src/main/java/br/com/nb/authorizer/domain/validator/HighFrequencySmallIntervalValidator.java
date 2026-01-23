package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.HighFrequencySmallIntervalViolation;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.Optional;

public final class HighFrequencySmallIntervalValidator implements TransactionValidator {
    @Override
    public Optional<Violation> validate(Account account, Transaction transaction) {
        if (account.hasHighFrequencySmallInterval(transaction)) {
            return Optional.of(new HighFrequencySmallIntervalViolation());
        }
        return Optional.empty();
    }
}
