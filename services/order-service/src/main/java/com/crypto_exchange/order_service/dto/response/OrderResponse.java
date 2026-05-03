package com.crypto_exchange.order_service.dto.response;


import com.crypto_exchange.order_service.entity.OrderSide;
import com.crypto_exchange.order_service.entity.OrderStatus;
import com.crypto_exchange.order_service.entity.OrderType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    private UUID id;
    private UUID userId;
    private String symbol;
    private OrderSide side;
    private OrderType type;
    private BigDecimal price;
    private BigDecimal amount;
    private BigDecimal filledAmount;
    private BigDecimal remainingAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
}