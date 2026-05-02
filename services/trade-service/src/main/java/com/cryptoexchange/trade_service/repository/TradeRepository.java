package com.cryptoexchange.trade_service.repository;

import com.cryptoexchange.trade_service.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TradeRepository extends JpaRepository<Trade, UUID> {

    List<Trade> findByBuyerIdOrSellerIdOrderByCreatedAtDesc(UUID buyerId, UUID sellerId);

    List<Trade> findBySymbolOrderByCreatedAtDesc(String symbol);
}