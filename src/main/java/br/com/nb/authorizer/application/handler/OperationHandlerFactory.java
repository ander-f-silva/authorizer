package br.com.nb.authorizer.application.handler;

import br.com.nb.authorizer.application.OperationType;
import br.com.nb.authorizer.application.wrapper.JsonMapper;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.validator.TransactionValidationChain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class OperationHandlerFactory {
    private final Map<OperationType, OperationHandler> handlers;

    public OperationHandlerFactory(
            AccountRepository accountRepository,
            TransactionValidationChain validationChain) {
        this.handlers = new EnumMap<>(OperationType.class);
        initializeHandlers(accountRepository, validationChain);
    }

    private void initializeHandlers(
            AccountRepository accountRepository,
            TransactionValidationChain validationChain) {
        CreateAccountHandler createAccountHandler = new CreateAccountHandler(
            accountRepository,
            new JsonMapper<>(),
            new JsonMapper<>()
        );
        handlers.put(OperationType.ACCOUNT_CREATION, createAccountHandler);

        AuthorizeTransactionHandler authorizeTransactionHandler = new AuthorizeTransactionHandler(
            accountRepository,
            validationChain,
            new JsonMapper<>(),
            new JsonMapper<>()
        );
        handlers.put(OperationType.AUTHORIZATION_TRANSACTION, authorizeTransactionHandler);
    }

    public Optional<OperationHandler> getHandler(OperationType operationType) {
        return Optional.ofNullable(handlers.get(operationType));
    }
}
