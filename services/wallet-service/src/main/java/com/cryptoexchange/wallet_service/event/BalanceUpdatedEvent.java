package com.cryptoexchange.wallet_service.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceUpdatedEvent {
    private UUID walletId;
    private UUID userId;
    private String asset;
    private BigDecimal availableAmount;
    private BigDecimal lockedAmount;
    private String operation;  // "DEPOSIT", "WITHDRAW", "LOCK", "UNLOCK"

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime occurredAt;
}