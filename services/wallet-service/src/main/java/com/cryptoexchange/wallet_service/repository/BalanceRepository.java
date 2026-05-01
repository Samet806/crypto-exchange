package com.cryptoexchange.wallet_service.repository;

import com.cryptoexchange.wallet_service.entity.Balance;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BalanceRepository extends JpaRepository<Balance, UUID> {

    List<Balance> findByWalletId(UUID walletId);

    Optional<Balance> findByWalletIdAndAsset(UUID walletId, String asset);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Balance b WHERE b.wallet.id = :walletId AND b.asset = :asset")
    Optional<Balance> findByWalletIdAndAssetForUpdate(
            @Param("walletId") UUID walletId,
            @Param("asset") String asset);
}
