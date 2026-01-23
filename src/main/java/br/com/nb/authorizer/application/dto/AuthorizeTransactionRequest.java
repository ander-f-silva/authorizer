package br.com.nb.authorizer.application.dto;

import com.google.gson.annotations.SerializedName;

public record AuthorizeTransactionRequest(
    @SerializedName("transaction") TransactionData transaction
) {
    
    public record TransactionData(
        @SerializedName("merchant") String merchant,
        @SerializedName("amount") long amount,
        @SerializedName("time") String time
    ) {
        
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
