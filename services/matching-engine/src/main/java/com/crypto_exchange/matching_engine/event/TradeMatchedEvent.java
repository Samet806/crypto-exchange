package com.crypto_exchange.matching_engine.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TradeMatchedEvent {

    private String buyOrderId;
    private String sellOrderId;
    private String buyerId;
    private String sellerId;
    private String symbol;
    private BigDecimal price;
    private BigDecimal amount;
    private LocalDateTime matchedAt;
}
