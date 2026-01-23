package br.com.nb.authorizer.domain.violation;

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
