package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class TransactionValidationChain {
    private final List<TransactionValidator> validators;

    private TransactionValidationChain(List<TransactionValidator> validators) {
        this.validators = new ArrayList<>(validators);
    }

    
    public static TransactionValidationChain create() {
        return new TransactionValidationChain(List.of(
            new CardNotActiveValidator(),
            new InsufficientLimitValidator(),
            new DoubledTransactionValidator(),
            new HighFrequencySmallIntervalValidator()
        ));
    }

    
    public List<Violation> validateAll(Account account, Transaction transaction) {
        return validators.stream()
            .map(validator -> validator.validate(account, transaction))
            .flatMap(Optional::stream)
            .toList();
    }
}
