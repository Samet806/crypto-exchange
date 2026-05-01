package com.cryptoexchange.wallet_service.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class BalanceResponse {
    private String asset;
    private BigDecimal availableAmount;
    private BigDecimal lockedAmount;
    private BigDecimal totalAmount;
}