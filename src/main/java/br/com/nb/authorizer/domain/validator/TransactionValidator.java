package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface TransactionValidator {
    
    Optional<Violation> validate(Account account, Transaction transaction);
}
