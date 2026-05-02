package com.cryptoexchange.trade_service.event;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeExecutedEvent {
    private UUID tradeId;
    private UUID buyOrderId;
    private UUID sellOrderId;
    private UUID buyerId;
    private UUID sellerId;
    private String symbol;
    private BigDecimal price;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}