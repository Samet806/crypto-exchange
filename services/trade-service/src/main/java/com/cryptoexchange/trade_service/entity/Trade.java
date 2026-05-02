package com.cryptoexchange.trade_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trades")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "buy_order_id", nullable = false, updatable = false)
    private UUID buyOrderId;

    @Column(name = "sell_order_id", nullable = false, updatable = false)
    private UUID sellOrderId;

    @Column(name = "buyer_id", nullable = false, updatable = false)
    private UUID buyerId;

    @Column(name = "seller_id", nullable = false, updatable = false)
    private UUID sellerId;

    @Column(name = "symbol", nullable = false, length = 20, updatable = false)
    private String symbol;

    @Builder.Default
    @Column(name = "price", nullable = false, precision = 38, scale = 18, updatable = false)
    private BigDecimal price = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "amount", nullable = false, precision = 38, scale = 18, updatable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Version
    @Builder.Default
    @Column(name = "version")
    private Long version = 0L;
}