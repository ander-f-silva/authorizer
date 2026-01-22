package br.com.nb.authorizer.domain.valueobjects;

import java.util.Objects;

/**
 * Value Object representing a merchant name.
 * Immutable and validates that merchant name is not blank.
 */
public final class Merchant {
    private final String name;

    private Merchant(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Merchant name cannot be blank");
        }
        this.name = name.trim();
    }

    public static Merchant of(String name) {
        return new Merchant(name);
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Merchant merchant = (Merchant) o;
        return Objects.equals(name, merchant.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
