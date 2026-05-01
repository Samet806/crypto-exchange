package com.cryptoexchange.wallet_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class LockBalanceRequest {

    @NotNull
    private UUID userId;

    @NotBlank
    private String asset;

    @NotNull
    @DecimalMin(value = "0.00000001")
    private BigDecimal amount;

    @NotBlank
    private String orderId;  // hangi order için lock
}