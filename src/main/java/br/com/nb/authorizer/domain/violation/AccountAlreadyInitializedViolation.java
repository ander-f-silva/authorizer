package br.com.nb.authorizer.domain.violation;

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
