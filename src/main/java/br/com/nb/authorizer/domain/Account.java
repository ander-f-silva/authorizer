package br.com.nb.authorizer.domain;

import br.com.nb.authorizer.domain.valueobjects.Money;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    
    public Account authorizeTransaction(Transaction transaction) {
        if (!activeCard) {
            return this; // No change if card is not active
        }

        List<Transaction> newTransactions = new ArrayList<>(this.transactions);
        newTransactions.add(transaction);

        Money newLimit = availableLimit.subtract(transaction.getAmount());

        return new Account(activeCard, newLimit, newTransactions);
    }

    
    public boolean hasSufficientLimit(Money transactionAmount) {
        return activeCard && !availableLimit.subtract(transactionAmount).isLessThan(Money.of(0));
    }

    
    public boolean hasHighFrequencySmallInterval(Transaction currentTransaction) {
        if (!activeCard || transactions.size() < 2) {
            return false;
        }

        Instant currentTime = currentTransaction.getTime();
        Instant twoMinutesAgo = currentTime.minus(Duration.ofMinutes(2));

        Transaction penultimate = transactions.get(transactions.size() - 2);
        Transaction latest = transactions.get(transactions.size() - 1);

        boolean penultimateWithinWindow = !penultimate.getTime().isBefore(twoMinutesAgo);
        boolean latestWithinWindow = !latest.getTime().isBefore(twoMinutesAgo);

        return penultimateWithinWindow && latestWithinWindow;
    }

    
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
