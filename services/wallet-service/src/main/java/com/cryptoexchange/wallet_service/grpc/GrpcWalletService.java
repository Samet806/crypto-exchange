package com.cryptoexchange.wallet_service.grpc;

import com.cryptoexchange.wallet_service.dto.response.BalanceResponse;
import com.cryptoexchange.wallet_service.service.WalletService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.math.BigDecimal;
import java.util.UUID;

@GrpcService
@Slf4j
public class GrpcWalletService extends WalletServiceGrpc.WalletServiceImplBase {
    private final WalletService walletService;

    public GrpcWalletService(WalletService walletService) {
        this.walletService = walletService;
    }


    public void lockBalance(LockRequest request, StreamObserver<LockResponse> responseObserver)
    {
        log.info("grpc lockbalance: userId={},asset={}, amount={}, orderId={}",
                request.getUserId(),request.getAsset(),request.getAmount(),request.getOrderId());

        try{
            UUID userId=UUID.fromString(request.getUserId());
            BigDecimal amount=new BigDecimal(request.getAmount());

            BalanceResponse balance= walletService.lockBalance(
                    userId,
                    request.getAsset(),
                    amount,
                    request.getOrderId()
            );

            LockResponse response=LockResponse.newBuilder()
                    .setAsset(balance.getAsset())
                    .setAvailableAmount(balance.getAvailableAmount().toString())
                    .setLockedAmount(balance.getLockedAmount().toString())
                    .setStatus("SUCCESS")
                    .setMessage("Balance locked")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        }catch (Exception e)
        {

            log.error("Lock Balanced failed",e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Lock failed"+e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void unlockBalance(LockRequest request, StreamObserver<LockResponse> responseObserver) {
        log.info("gRPC UnlockBalance: userId={}, asset={}, amount={}, orderId={}",
                request.getUserId(), request.getAsset(), request.getAmount(), request.getOrderId());

        try {
            UUID userId = UUID.fromString(request.getUserId());
            BigDecimal amount = new BigDecimal(request.getAmount());

            BalanceResponse balance = walletService.unlockBalance(
                    userId,
                    request.getAsset(),
                    amount,
                    request.getOrderId()
            );

            LockResponse response = LockResponse.newBuilder()
                    .setAsset(balance.getAsset())
                    .setAvailableAmount(balance.getAvailableAmount().toString())
                    .setLockedAmount(balance.getLockedAmount().toString())
                    .setStatus("SUCCESS")
                    .setMessage("Balance unlocked")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("UnlockBalance failed", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Unlock failed: " + e.getMessage())
                    .asRuntimeException());
        }
    }


}
