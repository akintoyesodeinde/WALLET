package test.wallet.dto;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record TransferRequest(
        @NotNull UUID fromId,
        @NotNull UUID toId,
        @Positive Integer amount,
        @NotBlank String idempotencyKey
) {}