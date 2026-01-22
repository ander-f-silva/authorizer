package br.com.nb.authorizer.application.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Data Transfer Object (DTO) for transaction authorization request.
 * 
 * <p>This record represents the JSON structure for authorizing a financial transaction.
 * It uses Gson annotations to map JSON field names to Java field names.
 * 
 * <p><strong>Time Format:</strong> The time field is expected to be in ISO-8601 format:
 * {@code yyyy-MM-dd'T'HH:mm:ss.SSS'Z'} (e.g., "2019-02-13T10:00:00.000Z")
 * 
 * <p><strong>Example JSON:</strong>
 * <pre>
 * {
 *   "transaction": {
 *     "merchant": "Burger King",
 *     "amount": 2000,
 *     "time": "2019-02-13T10:00:00.000Z"
 *   }
 * }
 * </pre>
 * 
 * @param transaction Transaction data containing merchant, amount, and timestamp
 */
public record AuthorizeTransactionRequest(
    @SerializedName("transaction") TransactionData transaction
) {
    /**
     * Nested record representing transaction data.
     * 
     * @param merchant Merchant name (must not be null or blank)
     * @param amount Transaction amount in cents (must be positive)
     * @param time ISO-8601 formatted timestamp string
     */
    public record TransactionData(
        @SerializedName("merchant") String merchant,
        @SerializedName("amount") long amount,
        @SerializedName("time") String time
    ) {
        /**
         * Validates transaction data.
         * 
         * @throws IllegalArgumentException if merchant is blank or amount is non-positive
         */
        public TransactionData {
            if (merchant == null || merchant.isBlank()) {
                throw new IllegalArgumentException("Merchant name cannot be null or blank");
            }
            if (amount <= 0) {
                throw new IllegalArgumentException("Transaction amount must be positive: " + amount);
            }
            if (time == null || time.isBlank()) {
                throw new IllegalArgumentException("Transaction time cannot be null or blank");
            }
        }
    }
}
