package com.cryptoexchange.trade_service.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeMatchedEvent {
    private String buyOrderId;
    private String sellOrderId;
    private String buyerId;
    private String sellerId;
    private String symbol;
    private BigDecimal price;
    private BigDecimal amount;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime matchedAt;
}