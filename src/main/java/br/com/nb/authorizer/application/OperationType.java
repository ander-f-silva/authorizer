package br.com.nb.authorizer.application;

import br.com.nb.authorizer.application.schema.AccountSchema;
import br.com.nb.authorizer.application.schema.OperationSchema;
import br.com.nb.authorizer.application.schema.TransactionSchema;

import java.util.Arrays;

public enum OperationType {
    AUTHORIZATION_TRANSACTION(new TransactionSchema()),
    ACCOUNT_CREATION(new AccountSchema());

    private final OperationSchema operationSchema;

    OperationType(OperationSchema operationSchema) {
        this.operationSchema = operationSchema;
    }

    public static OperationType from(String operation) {
        return Arrays.stream(values())
            .filter(operationType -> operationType.operationSchema.isValid(operation))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown operation type: " + operation));
    }
}
