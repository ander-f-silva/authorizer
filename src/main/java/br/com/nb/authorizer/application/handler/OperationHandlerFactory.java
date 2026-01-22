package br.com.nb.authorizer.application.handler;

import br.com.nb.authorizer.application.OperationType;
import br.com.nb.authorizer.application.usecase.AuthorizeTransactionUseCase;
import br.com.nb.authorizer.application.usecase.CreateAccountUseCase;
import br.com.nb.authorizer.application.wrapper.JsonMapper;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.validator.TransactionValidationChain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Factory for creating operation handlers.
 * Uses dependency injection for better testability.
 */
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
        JsonMapper<?> jsonMapper = new JsonMapper<>();
        
        CreateAccountUseCase createAccountUseCase = new CreateAccountUseCase(accountRepository);
        CreateAccountHandler createAccountHandler = new CreateAccountHandler(
            createAccountUseCase,
            new JsonMapper<>(),
            new JsonMapper<>()
        );
        handlers.put(OperationType.ACCOUNT_CREATION, createAccountHandler);

        AuthorizeTransactionUseCase authorizeTransactionUseCase = 
            new AuthorizeTransactionUseCase(accountRepository, validationChain);
        AuthorizeTransactionHandler authorizeTransactionHandler = new AuthorizeTransactionHandler(
            authorizeTransactionUseCase,
            new JsonMapper<>(),
            new JsonMapper<>()
        );
        handlers.put(OperationType.AUTHORIZATION_TRANSACTION, authorizeTransactionHandler);
    }

    public Optional<OperationHandler> getHandler(OperationType operationType) {
        return Optional.ofNullable(handlers.get(operationType));
    }
}
