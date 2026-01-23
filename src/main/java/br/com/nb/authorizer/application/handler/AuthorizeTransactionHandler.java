package br.com.nb.authorizer.application.handler;

import br.com.nb.authorizer.application.dto.AccountResponse;
import br.com.nb.authorizer.application.dto.AuthorizeTransactionRequest;
import br.com.nb.authorizer.application.mapper.AccountMapper;
import br.com.nb.authorizer.application.wrapper.JsonMapper;
import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.exception.AccountNotFoundException;
import br.com.nb.authorizer.domain.repository.AccountRepository;
import br.com.nb.authorizer.domain.validator.TransactionValidationChain;
import br.com.nb.authorizer.domain.violation.Violation;

import java.util.List;
import java.util.Objects;

public final class AuthorizeTransactionHandler implements OperationHandler {
    private final AccountRepository accountRepository;
    private final TransactionValidationChain validationChain;
    private final JsonMapper<AuthorizeTransactionRequest> requestMapper;
    private final JsonMapper<AccountResponse> responseMapper;

    public AuthorizeTransactionHandler(
            AccountRepository accountRepository,
            TransactionValidationChain validationChain,
            JsonMapper<AuthorizeTransactionRequest> requestMapper,
            JsonMapper<AccountResponse> responseMapper) {
        this.accountRepository = Objects.requireNonNull(accountRepository, "AccountRepository cannot be null");
        this.validationChain = Objects.requireNonNull(validationChain, "TransactionValidationChain cannot be null");
        this.requestMapper = Objects.requireNonNull(requestMapper, "RequestMapper cannot be null");
        this.responseMapper = Objects.requireNonNull(responseMapper, "ResponseMapper cannot be null");
    }

    @Override
    public String execute(String jsonOperation) {
        Objects.requireNonNull(jsonOperation, "JSON operation cannot be null");
        
        AuthorizeTransactionRequest request = requestMapper.mapFromJson(jsonOperation, AuthorizeTransactionRequest.class);
        Objects.requireNonNull(request, "Request cannot be null");
        Objects.requireNonNull(request.transaction(), "Transaction data cannot be null");
        
        Transaction transaction = AccountMapper.toDomain(request);
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        
        Account account = accountRepository.find()
            .orElseThrow(AccountNotFoundException::new);

        List<Violation> violations = validationChain.validateAll(account, transaction);

        Account resultAccount;
        if (violations.isEmpty()) {
            Account updatedAccount = account.authorizeTransaction(transaction);
            accountRepository.save(updatedAccount);
            resultAccount = updatedAccount;
        } else {
            resultAccount = account;
        }

        AccountResponse response = AccountMapper.toResponse(resultAccount, violations);
        return responseMapper.mapToJson(response);
    }
}
