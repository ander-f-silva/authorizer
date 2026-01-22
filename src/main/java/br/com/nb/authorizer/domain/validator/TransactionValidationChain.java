package br.com.nb.authorizer.domain.validator;

import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Chain of Responsibility pattern implementation for transaction validation.
 * 
 * <p>This class executes all validators sequentially and collects ALL violations found,
 * not just the first one. This ensures comprehensive validation reporting.
 * 
 * <p>The validators are executed in a specific order:
 * <ol>
 *   <li>Card Not Active Validator</li>
 *   <li>Insufficient Limit Validator</li>
 *   <li>Doubled Transaction Validator</li>
 *   <li>High Frequency Small Interval Validator</li>
 * </ol>
 * 
 * <p><strong>Parallelism Note:</strong> While this could theoretically be parallelized,
 * validation is kept sequential to maintain deterministic behavior and because
 * validation is typically fast enough that parallelization overhead would not provide benefits.
 * 
 * @see TransactionValidator
 * @see Violation
 */
public final class TransactionValidationChain {
    private final List<TransactionValidator> validators;

    private TransactionValidationChain(List<TransactionValidator> validators) {
        this.validators = new ArrayList<>(validators);
    }

    /**
     * Creates a new validation chain with all default validators configured.
     * 
     * @return A configured TransactionValidationChain instance
     */
    public static TransactionValidationChain create() {
        return new TransactionValidationChain(List.of(
            new CardNotActiveValidator(),
            new InsufficientLimitValidator(),
            new DoubledTransactionValidator(),
            new HighFrequencySmallIntervalValidator()
        ));
    }

    /**
     * Validates a transaction against all rules and returns all violations found.
     * 
     * <p>This method executes all validators in sequence and collects all violations.
     * Unlike some validation approaches that stop at the first violation, this method
     * ensures all business rules are checked, providing comprehensive feedback.
     * 
     * <p><strong>Performance:</strong> Uses streams for functional-style processing,
     * which is more readable and maintainable than traditional loops.
     * 
     * @param account The account to validate against
     * @param transaction The transaction to validate
     * @return List of all violations found (empty list if no violations, never null)
     */
    public List<Violation> validateAll(Account account, Transaction transaction) {
        return validators.stream()
            .map(validator -> validator.validate(account, transaction))
            .flatMap(Optional::stream)
            .toList();
    }
}
