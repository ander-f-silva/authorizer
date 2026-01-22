package br.com.nb.authorizer.application.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * DTO for account response.
 */
public record AccountResponse(
    @SerializedName("account") AccountData account,
    @SerializedName("violations") List<String> violations
) {
    public record AccountData(
        @SerializedName("activeCard") boolean activeCard,
        @SerializedName("availableLimit") long availableLimit
    ) {}
}
