package br.com.nb.authorizer.domain.violation;

/**
 * Violation when trying to initialize an account that already exists.
 */
public record AccountAlreadyInitializedViolation() implements Violation {
    public static final String CODE = "account-already-initialized";
    
    @Override
    public String getCode() {
        return CODE;
    }
    
    @Override
    public String getMessage() {
        return "Account already initialized";
    }
}
