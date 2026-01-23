package br.com.nb.authorizer.domain.violation;

public sealed interface Violation 
    permits CardNotActiveViolation, InsufficientLimitViolation, 
            HighFrequencySmallIntervalViolation, DoubledTransactionViolation,
            AccountAlreadyInitializedViolation {
    
    String getCode();
    String getMessage();
}
