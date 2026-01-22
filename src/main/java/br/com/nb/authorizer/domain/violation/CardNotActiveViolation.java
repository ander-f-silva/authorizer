package br.com.nb.authorizer.domain.violation;

/**
 * Violation when card is not active.
 */
public record CardNotActiveViolation() implements Violation {
    public static final String CODE = "card-not-active";
    
    @Override
    public String getCode() {
        return CODE;
    }
    
    @Override
    public String getMessage() {
        return "Card is not active";
    }
}
