package br.com.nb.authorizer.application.dto;

import com.google.gson.annotations.SerializedName;

public record CreateAccountRequest(
    @SerializedName("account") AccountData account
) {
    
    public record AccountData(
        @SerializedName("activeCard") boolean activeCard,
        @SerializedName("availableLimit") long availableLimit
    ) {
        
        public AccountData {
            if (availableLimit < 0) {
                throw new IllegalArgumentException("Available limit cannot be negative: " + availableLimit);
            }
        }
    }
}
