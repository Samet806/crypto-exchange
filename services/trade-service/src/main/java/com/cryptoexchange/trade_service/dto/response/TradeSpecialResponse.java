package com.cryptoexchange.trade_service.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TradeSpecialResponse {
    private UUID id;
    private UUID buyerId;
    private UUID sellerId;
    private String symbol;
    private BigDecimal price;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}