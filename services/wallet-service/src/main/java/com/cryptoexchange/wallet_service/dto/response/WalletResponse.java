package com.cryptoexchange.wallet_service.dto.response;

import com.cryptoexchange.wallet_service.entity.WalletStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class WalletResponse {
    private UUID walletId;
    private UUID userId;
    private WalletStatus status;
    private LocalDateTime createdAt;
    private List<BalanceResponse> balances;
}