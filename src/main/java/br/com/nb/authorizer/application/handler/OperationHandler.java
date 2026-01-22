package br.com.nb.authorizer.application.handler;

/**
 * Handler interface for operations.
 */
@FunctionalInterface
public interface OperationHandler {
    /**
     * Executes an operation.
     * 
     * @param jsonOperation The JSON string representing the operation
     * @return The JSON string representing the result
     */
    String execute(String jsonOperation);
}
