package br.com.nb.authorizer.domain.violation;

public record HighFrequencySmallIntervalViolation() implements Violation {
    public static final String CODE = "high-frequency-small-interval";
    
    @Override
    public String getCode() {
        return CODE;
    }
    
    @Override
    public String getMessage() {
        return "High frequency small interval";
    }
}
