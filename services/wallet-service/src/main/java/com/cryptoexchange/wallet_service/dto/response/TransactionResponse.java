package com.cryptoexchange.wallet_service.dto.response;

import com.cryptoexchange.wallet_service.entity.TransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TransactionResponse {
    private UUID id;
    private String asset;
    private BigDecimal amount;
    private TransactionType type;
    private String referenceId;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private LocalDateTime createdAt;
}