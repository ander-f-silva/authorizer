package br.com.nb.authorizer.domain.violation;

/**
 * Violation when the same transaction (same merchant and amount) occurs within 2 minutes.
 */
public record DoubledTransactionViolation() implements Violation {
    public static final String CODE = "doubled-transaction";
    
    @Override
    public String getCode() {
        return CODE;
    }
    
    @Override
    public String getMessage() {
        return "Doubled transaction";
    }
}
