package br.com.nb.authorizer.domain.violation;

/**
 * Violation when there are more than 3 transactions in a 2-minute interval.
 */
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
