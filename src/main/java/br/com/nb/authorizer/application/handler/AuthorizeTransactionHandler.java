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
        if (accountRepository == null) {
            throw new IllegalArgumentException("AccountRepository cannot be null");
        }
        if (validationChain == null) {
            throw new IllegalArgumentException("TransactionValidationChain cannot be null");
        }
        this.accountRepository = accountRepository;
        this.validationChain = validationChain;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public String execute(String jsonOperation) {
        AuthorizeTransactionRequest request = requestMapper.mapFromJson(jsonOperation, AuthorizeTransactionRequest.class);
        
        try {
            Transaction transaction = AccountMapper.toDomain(request);
            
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
        } catch (AccountNotFoundException e) {
            throw new IllegalStateException("Account not found", e);
        }
    }
}
