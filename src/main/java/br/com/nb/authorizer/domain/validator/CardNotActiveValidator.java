package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.CardNotActiveViolation;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.Optional;

/**
 * Validator for card not active violation.
 */
public final class CardNotActiveValidator implements TransactionValidator {
    @Override
    public Optional<Violation> validate(Account account, Transaction transaction) {
        if (!account.isActiveCard()) {
            return Optional.of(new CardNotActiveViolation());
        }
        return Optional.empty();
    }
}
