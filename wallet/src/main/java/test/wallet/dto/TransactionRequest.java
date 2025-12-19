package test.wallet.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import test.wallet.enums.TransactionType;

import java.util.UUID;

public record TransactionRequest(
        @NotNull UUID walletId,
        @Positive Integer amount,
        @NotNull TransactionType type,
        @NotBlank String idempotencyKey
) {}
