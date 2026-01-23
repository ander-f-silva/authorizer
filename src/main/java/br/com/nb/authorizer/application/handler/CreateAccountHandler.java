package br.com.nb.authorizer.application.handler;

import br.com.nb.authorizer.application.dto.AccountResponse;
import br.com.nb.authorizer.application.dto.CreateAccountRequest;
import br.com.nb.authorizer.application.mapper.AccountMapper;
import br.com.nb.authorizer.application.wrapper.JsonMapper;
import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.exception.AccountAlreadyInitializedException;
import br.com.nb.authorizer.domain.exception.AccountNotFoundException;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.valueobjects.Money;

import java.util.List;
import java.util.Objects;

public final class CreateAccountHandler implements OperationHandler {
    private final AccountRepository accountRepository;
    private final JsonMapper<CreateAccountRequest> requestMapper;
    private final JsonMapper<AccountResponse> responseMapper;

    public CreateAccountHandler(
            AccountRepository accountRepository,
            JsonMapper<CreateAccountRequest> requestMapper,
            JsonMapper<AccountResponse> responseMapper) {
        this.accountRepository = Objects.requireNonNull(accountRepository, "AccountRepository cannot be null");
        this.requestMapper = Objects.requireNonNull(requestMapper, "RequestMapper cannot be null");
        this.responseMapper = Objects.requireNonNull(responseMapper, "ResponseMapper cannot be null");
    }

    @Override
    public String execute(String jsonOperation) {
        Objects.requireNonNull(jsonOperation, "JSON operation cannot be null");
        
        CreateAccountRequest request = requestMapper.mapFromJson(jsonOperation, CreateAccountRequest.class);
        Objects.requireNonNull(request, "Request cannot be null");
        Objects.requireNonNull(request.account(), "Account data cannot be null");
        
        try {
            if (accountRepository.exists()) {
                throw new AccountAlreadyInitializedException();
            }

            Account account = Account.create(
                request.account().activeCard(),
                Money.of(request.account().availableLimit())
            );
            Account savedAccount = accountRepository.save(account);
            AccountResponse response = AccountMapper.toResponse(savedAccount);
            return responseMapper.mapToJson(response);
        } catch (AccountAlreadyInitializedException e) {
            Account existingAccount = accountRepository.find()
                .orElseThrow(AccountNotFoundException::new);
            
            AccountResponse response = AccountMapper.toResponse(
                existingAccount,
                List.of(new br.com.nb.authorizer.domain.violation.AccountAlreadyInitializedViolation())
            );
            return responseMapper.mapToJson(response);
        }
    }
}
