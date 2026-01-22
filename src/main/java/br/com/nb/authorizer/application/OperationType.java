package br.com.nb.authorizer.application;

import br.com.nb.authorizer.application.schema.AccountSchema;
import br.com.nb.authorizer.application.schema.OperationSchema;
import br.com.nb.authorizer.application.schema.TransactionSchema;

import java.util.Arrays;

/**
 * Enum representing operation types in the system.
 * 
 * <p>This enum uses the Strategy pattern by associating each operation type
 * with a schema validator. This allows for type-safe operation identification
 * and validation.
 * 
 * <p><strong>Operation Types:</strong>
 * <ul>
 *   <li>{@code ACCOUNT_CREATION} - Creates a new account</li>
 *   <li>{@code AUTHORIZATION_TRANSACTION} - Authorizes a financial transaction</li>
 * </ul>
 * 
 * <p><strong>Stream Usage:</strong> The {@code from()} method uses streams
 * for functional-style operation type detection, which is more elegant than
 * traditional loops and leverages Java's functional programming capabilities.
 */
public enum OperationType {
    /**
     * Operation type for authorizing financial transactions.
     */
    AUTHORIZATION_TRANSACTION(new TransactionSchema()),
    
    /**
     * Operation type for creating new accounts.
     */
    ACCOUNT_CREATION(new AccountSchema());

    private final OperationSchema operationSchema;

    OperationType(OperationSchema operationSchema) {
        this.operationSchema = operationSchema;
    }

    /**
     * Determines the operation type from a JSON string by validating against schemas.
     * 
     * <p>This method uses streams to find the first matching operation type.
     * The stream approach is more functional and readable than traditional loops.
     * 
     * <p><strong>Performance:</strong> Uses {@code findFirst()} which short-circuits
     * on the first match, making it efficient even with multiple operation types.
     * 
     * @param operation The JSON string representing the operation
     * @return The matching OperationType
     * @throws IllegalArgumentException if no matching operation type is found
     */
    public static OperationType from(String operation) {
        return Arrays.stream(values())
            .filter(operationType -> operationType.operationSchema.isValid(operation))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown operation type: " + operation));
    }
}
