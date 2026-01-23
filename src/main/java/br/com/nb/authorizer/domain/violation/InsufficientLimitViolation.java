package br.com.nb.authorizer.domain.violation;

public record InsufficientLimitViolation() implements Violation {
    public static final String CODE = "insufficient-limit";
    
    @Override
    public String getCode() {
        return CODE;
    }
    
    @Override
    public String getMessage() {
        return "Insufficient limit";
    }
}
