package br.com.nb.authorizer.domain;

import br.com.nb.authorizer.domain.valueobjects.Merchant;
import br.com.nb.authorizer.domain.valueobjects.Money;

import java.time.Instant;
import java.util.Objects;

/**
 * Domain entity representing a transaction.
 * Immutable value object for transaction data.
 */
public final class Transaction {
    private final Merchant merchant;
    private final Money amount;
    private final Instant time;

    private Transaction(Merchant merchant, Money amount, Instant time) {
        if (merchant == null) {
            throw new IllegalArgumentException("Merchant cannot be null");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (time == null) {
            throw new IllegalArgumentException("Time cannot be null");
        }
        this.merchant = merchant;
        this.amount = amount;
        this.time = time;
    }

    public static Transaction of(Merchant merchant, Money amount, Instant time) {
        return new Transaction(merchant, amount, time);
    }

    public Merchant getMerchant() {
        return merchant;
    }

    public Money getAmount() {
        return amount;
    }

    public Instant getTime() {
        return time;
    }

    /**
     * Checks if this transaction is similar to another (same merchant and amount).
     */
    public boolean isSimilarTo(Transaction other) {
        return this.merchant.equals(other.merchant) && this.amount.equals(other.amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(merchant, that.merchant) 
            && Objects.equals(amount, that.amount) 
            && Objects.equals(time, that.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(merchant, amount, time);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "merchant=" + merchant +
                ", amount=" + amount +
                ", time=" + time +
                '}';
    }
}
