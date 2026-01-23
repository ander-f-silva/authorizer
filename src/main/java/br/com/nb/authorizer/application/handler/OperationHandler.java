package br.com.nb.authorizer.application.handler;

@FunctionalInterface
public interface OperationHandler {
    String execute(String jsonOperation);
}
