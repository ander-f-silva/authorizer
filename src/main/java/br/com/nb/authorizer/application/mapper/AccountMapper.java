package br.com.nb.authorizer.application.mapper;

import br.com.nb.authorizer.application.dto.AccountResponse;
import br.com.nb.authorizer.application.dto.AuthorizeTransactionRequest;
import br.com.nb.authorizer.application.dto.CreateAccountRequest;
import br.com.nb.authorizer.domain.Account;
import br.com.nb.authorizer.domain.Transaction;
import br.com.nb.authorizer.domain.valueobjects.Merchant;
import br.com.nb.authorizer.domain.valueobjects.Money;
import br.com.nb.authorizer.domain.violation.Violation;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Mapper for converting between domain objects and DTOs.
 */
public final class AccountMapper {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    private AccountMapper() {
        // Utility class
    }

    /**
     * Converts CreateAccountRequest to domain objects.
     */
    public static Account toDomain(CreateAccountRequest request) {
        CreateAccountRequest.AccountData accountData = request.account();
        return Account.create(
            accountData.activeCard(),
            Money.of(accountData.availableLimit())
        );
    }

    /**
     * Converts AuthorizeTransactionRequest to domain Transaction.
     */
    public static Transaction toDomain(AuthorizeTransactionRequest request) {
        AuthorizeTransactionRequest.TransactionData transactionData = request.transaction();
        return Transaction.of(
            Merchant.of(transactionData.merchant()),
            Money.of(transactionData.amount()),
            Instant.parse(transactionData.time())
        );
    }

    /**
     * Converts Account and violations to AccountResponse.
     */
    public static AccountResponse toResponse(Account account, List<Violation> violations) {
        return new AccountResponse(
            new AccountResponse.AccountData(
                account.isActiveCard(),
                account.getAvailableLimit().getAmount()
            ),
            violations.stream()
                .map(Violation::getCode)
                .toList()
        );
    }

    /**
     * Converts Account to AccountResponse (no violations).
     */
    public static AccountResponse toResponse(Account account) {
        return toResponse(account, List.of());
    }
}
