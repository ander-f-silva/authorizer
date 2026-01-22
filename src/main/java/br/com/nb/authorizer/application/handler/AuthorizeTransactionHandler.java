package br.com.nb.authorizer.application.handler;

import br.com.nb.authorizer.application.dto.AccountResponse;
import br.com.nb.authorizer.application.dto.AuthorizeTransactionRequest;
import br.com.nb.authorizer.application.mapper.AccountMapper;
import br.com.nb.authorizer.application.usecase.AuthorizeTransactionUseCase;
import br.com.nb.authorizer.application.wrapper.JsonMapper;
import br.com.nb.authorizer.domain.exception.AccountNotFoundException;

/**
 * Handler for transaction authorization operations.
 */
public final class AuthorizeTransactionHandler implements OperationHandler {
    private final AuthorizeTransactionUseCase authorizeTransactionUseCase;
    private final JsonMapper<AuthorizeTransactionRequest> requestMapper;
    private final JsonMapper<AccountResponse> responseMapper;

    public AuthorizeTransactionHandler(
            AuthorizeTransactionUseCase authorizeTransactionUseCase,
            JsonMapper<AuthorizeTransactionRequest> requestMapper,
            JsonMapper<AccountResponse> responseMapper) {
        this.authorizeTransactionUseCase = authorizeTransactionUseCase;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public String execute(String jsonOperation) {
        AuthorizeTransactionRequest request = requestMapper.mapFromJson(jsonOperation, AuthorizeTransactionRequest.class);
        
        try {
            var transaction = AccountMapper.toDomain(request);
            var result = authorizeTransactionUseCase.execute(transaction);
            AccountResponse response = AccountMapper.toResponse(result.account(), result.violations());
            return responseMapper.mapToJson(response);
        } catch (AccountNotFoundException e) {
            // Return error response - in real scenario might want to handle differently
            throw new IllegalStateException("Account not found", e);
        }
    }
}
