package com.crypto_exchange.order_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_orders_user", columnList = "user_id"),
        @Index(name = "idx_orders_symbol_status", columnList = "symbol, status"),
        @Index(name = "idx_orders_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
  //  @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "symbol", nullable = false, length = 20, updatable = false)
    private String symbol;  // "BTC/USDT"

    @Enumerated(EnumType.STRING)
    @Column(name = "side", nullable = false, length = 10, updatable = false)
    private OrderSide side;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10, updatable = false)
    private OrderType type;

    @Column(name = "price", precision = 38, scale = 18, updatable = false)
    private BigDecimal price;  // Limit order için zorunlu, market için null

    @Column(name = "amount", nullable = false, precision = 38, scale = 18, updatable = false)
    private BigDecimal amount;

    @Builder.Default
    @Column(name = "filled_amount", nullable = false, precision = 38, scale = 18)
    private BigDecimal filledAmount = BigDecimal.ZERO;  // şimdiye kadar eşleşen

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;


    public BigDecimal getRemainingAmount() {
        return amount.subtract(filledAmount);
    }
}