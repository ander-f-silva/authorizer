package br.com.nb.authorizer.application.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Data Transfer Object (DTO) for account creation request.
 * 
 * <p>This record represents the JSON structure for creating a new account.
 * It uses Gson annotations to map JSON field names to Java field names.
 * 
 * <p><strong>Validation:</strong> While basic validation is performed during
 * domain object creation, consider adding Jakarta Bean Validation annotations
 * for more robust input validation in production systems.
 * 
 * <p><strong>Record Benefits:</strong> Using records provides:
 * <ul>
 *   <li>Immutability by default</li>
 *   <li>Automatic equals, hashCode, and toString</li>
 *   <li>Concise syntax</li>
 * </ul>
 * 
 * <p><strong>Example JSON:</strong>
 * <pre>
 * {
 *   "account": {
 *     "activeCard": true,
 *     "availableLimit": 1000
 *   }
 * }
 * </pre>
 * 
 * @param account Account data containing card status and limit
 */
public record CreateAccountRequest(
    @SerializedName("account") AccountData account
) {
    /**
     * Nested record representing account data.
     * 
     * @param activeCard Whether the card is active (true) or inactive (false)
     * @param availableLimit Available credit limit in cents (must be non-negative)
     */
    public record AccountData(
        @SerializedName("activeCard") boolean activeCard,
        @SerializedName("availableLimit") long availableLimit
    ) {
        /**
         * Validates account data.
         * 
         * @throws IllegalArgumentException if availableLimit is negative
         */
        public AccountData {
            if (availableLimit < 0) {
                throw new IllegalArgumentException("Available limit cannot be negative: " + availableLimit);
            }
        }
    }
}
