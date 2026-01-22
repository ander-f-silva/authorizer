package br.com.nb.authorizer.domain;

import br.com.nb.authorizer.domain.valueobjects.Money;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rich Domain Model for Account entity.
 * 
 * <p>This class represents a financial account with card status, available limit,
 * and transaction history. It follows the Rich Domain Model pattern by encapsulating
 * business logic within the entity itself, rather than in separate service classes.
 * 
 * <p><strong>Immutability:</strong> This class is immutable. All operations that
 * modify state (like authorizing a transaction) return a new Account instance
 * rather than modifying the current one. This ensures thread-safety and prevents
 * accidental state mutations.
 * 
 * <p><strong>Business Rules Encapsulated:</strong>
 * <ul>
 *   <li>Transaction authorization logic</li>
 *   <li>Limit calculation and validation</li>
 *   <li>High-frequency transaction detection (fraud prevention)</li>
 *   <li>Duplicate transaction detection</li>
 * </ul>
 * 
 * <p><strong>Value Objects:</strong> Uses {@code Money} value object to represent
 * monetary amounts, ensuring type safety and preventing primitive obsession.
 * 
 * <p><strong>Time Handling:</strong> Uses {@code java.time.Instant} for precise
 * timestamp handling, avoiding the pitfalls of the legacy {@code java.util.Date} API.
 * 
 * @see Money
 * @see Transaction
 */
public final class Account {
    private final boolean activeCard;
    private final Money availableLimit;
    private final List<Transaction> transactions;

    private Account(boolean activeCard, Money availableLimit, List<Transaction> transactions) {
        if (availableLimit == null) {
            throw new IllegalArgumentException("Available limit cannot be null");
        }
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions cannot be null");
        }
        this.activeCard = activeCard;
        this.availableLimit = availableLimit;
        this.transactions = new ArrayList<>(transactions);
    }

    public static Account create(boolean activeCard, Money availableLimit) {
        return new Account(activeCard, availableLimit, Collections.emptyList());
    }

    public static Account of(boolean activeCard, Money availableLimit, List<Transaction> transactions) {
        return new Account(activeCard, availableLimit, transactions);
    }

    public boolean isActiveCard() {
        return activeCard;
    }

    public Money getAvailableLimit() {
        return availableLimit;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Authorizes a transaction and returns a new Account instance with updated state.
     * This maintains immutability while updating the account state.
     */
    public Account authorizeTransaction(Transaction transaction) {
        if (!activeCard) {
            return this; // No change if card is not active
        }

        List<Transaction> newTransactions = new ArrayList<>(this.transactions);
        newTransactions.add(transaction);

        Money newLimit = availableLimit.subtract(transaction.getAmount());

        return new Account(activeCard, newLimit, newTransactions);
    }

    /**
     * Checks if the account has sufficient limit for a transaction.
     */
    public boolean hasSufficientLimit(Money transactionAmount) {
        return activeCard && !availableLimit.subtract(transactionAmount).isLessThan(Money.of(0));
    }

    /**
     * Checks if there are more than 2 transactions in the last 2 minutes.
     * This checks the last 2 transactions plus the current one = 3 transactions.
     */
    public boolean hasHighFrequencySmallInterval(Transaction currentTransaction) {
        if (!activeCard || transactions.size() < 2) {
            return false;
        }

        Instant currentTime = currentTransaction.getTime();
        Instant twoMinutesAgo = currentTime.minus(Duration.ofMinutes(2));

        // Get last 2 transactions
        Transaction penultimate = transactions.get(transactions.size() - 2);
        Transaction latest = transactions.get(transactions.size() - 1);

        // Check if all three transactions (penultimate, latest, current) are within 2 minutes
        boolean penultimateWithinWindow = !penultimate.getTime().isBefore(twoMinutesAgo);
        boolean latestWithinWindow = !latest.getTime().isBefore(twoMinutesAgo);

        return penultimateWithinWindow && latestWithinWindow;
    }

    /**
     * Checks if the current transaction is a duplicate of the last transaction
     * (same merchant and amount) within 2 minutes.
     */
    public boolean hasDoubledTransaction(Transaction currentTransaction) {
        if (!activeCard || transactions.isEmpty()) {
            return false;
        }

        Transaction latestTransaction = transactions.get(transactions.size() - 1);
        
        if (!currentTransaction.isSimilarTo(latestTransaction)) {
            return false;
        }

        Instant currentTime = currentTransaction.getTime();
        Instant latestTime = latestTransaction.getTime();
        Duration duration = Duration.between(latestTime, currentTime);

        return duration.toMinutes() < 2;
    }

    @Override
    public String toString() {
        return "Account{" +
                "activeCard=" + activeCard +
                ", availableLimit=" + availableLimit +
                ", transactionsCount=" + transactions.size() +
                '}';
    }
}
