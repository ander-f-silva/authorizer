package br.com.nb.authorizer.domain.violation;

/**
 * Sealed interface representing transaction violations.
 * Using sealed interface (Java 17+) to control implementations.
 */
public sealed interface Violation 
    permits CardNotActiveViolation, InsufficientLimitViolation, 
            HighFrequencySmallIntervalViolation, DoubledTransactionViolation,
            AccountAlreadyInitializedViolation {
    
    String getCode();
    String getMessage();
}
