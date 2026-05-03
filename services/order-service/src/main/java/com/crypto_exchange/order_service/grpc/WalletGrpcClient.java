package com.crypto_exchange.order_service.grpc;

import com.cryptoexchange.order_service.grpc.LockRequest;
import com.cryptoexchange.order_service.grpc.LockResponse;
import com.cryptoexchange.order_service.grpc.WalletServiceGrpc;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
public class WalletGrpcClient {

    @GrpcClient("wallet-service")
    private WalletServiceGrpc.WalletServiceBlockingStub walletStub;

    public LockResponse lockBalance(UUID userId, String asset, BigDecimal amount, String orderId) {
        log.info("Calling Wallet.LockBalance: userId={}, asset={}, amount={}, orderId={}",
                userId, asset, amount, orderId);

        LockRequest request = LockRequest.newBuilder()
                .setUserId(userId.toString())
                .setAsset(asset)
                .setAmount(amount.toString())
                .setOrderId(orderId)
                .build();

        try {
            LockResponse response = walletStub.lockBalance(request);
            log.info("Wallet.LockBalance success: status={}", response.getStatus());
            return response;
        } catch (Exception e) {
            log.error("Wallet.LockBalance failed", e);
            throw new RuntimeException("Failed to lock balance: " + e.getMessage(), e);
        }
    }

    public LockResponse unlockBalance(UUID userId, String asset, BigDecimal amount, String orderId) {
        log.info("Calling Wallet.UnlockBalance: userId={}, asset={}, amount={}, orderId={}",
                userId, asset, amount, orderId);

        LockRequest request = LockRequest.newBuilder()
                .setUserId(userId.toString())
                .setAsset(asset)
                .setAmount(amount.toString())
                .setOrderId(orderId)
                .build();

        try {
            LockResponse response = walletStub.unlockBalance(request);
            log.info("Wallet.UnlockBalance success: status={}", response.getStatus());
            return response;
        } catch (Exception e) {
            log.error("Wallet.UnlockBalance failed", e);
            throw new RuntimeException("Failed to unlock balance: " + e.getMessage(), e);
        }
    }
}