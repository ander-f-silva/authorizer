package br.com.nb.authorizer.application.handler;

import br.com.nb.authorizer.application.dto.AccountResponse;
import br.com.nb.authorizer.application.dto.CreateAccountRequest;
import br.com.nb.authorizer.application.mapper.AccountMapper;
import br.com.nb.authorizer.application.usecase.CreateAccountUseCase;
import br.com.nb.authorizer.application.wrapper.JsonMapper;
import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.exception.AccountAlreadyInitializedException;
import br.com.nb.authorizer.domain.valueobjects.Money;

import java.util.List;

/**
 * Handler for account creation operations.
 */
public final class CreateAccountHandler implements OperationHandler {
    private final CreateAccountUseCase createAccountUseCase;
    private final JsonMapper<CreateAccountRequest> requestMapper;
    private final JsonMapper<AccountResponse> responseMapper;

    public CreateAccountHandler(
            CreateAccountUseCase createAccountUseCase,
            JsonMapper<CreateAccountRequest> requestMapper,
            JsonMapper<AccountResponse> responseMapper) {
        this.createAccountUseCase = createAccountUseCase;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public String execute(String jsonOperation) {
        CreateAccountRequest request = requestMapper.mapFromJson(jsonOperation, CreateAccountRequest.class);
        
        try {
            Account account = createAccountUseCase.execute(
                request.account().activeCard(),
                Money.of(request.account().availableLimit())
            );
            AccountResponse response = AccountMapper.toResponse(account);
            return responseMapper.mapToJson(response);
        } catch (AccountAlreadyInitializedException e) {
            // Return existing account with violation
            Account existingAccount = createAccountUseCase.getExistingAccount();
            
            AccountResponse response = AccountMapper.toResponse(
                existingAccount,
                List.of(new br.com.nb.authorizer.domain.violation.AccountAlreadyInitializedViolation())
            );
            return responseMapper.mapToJson(response);
        }
    }
}
