package com.cryptoexchange.trade_service.service;

import com.cryptoexchange.trade_service.grpc.TradeRequest;
import com.cryptoexchange.trade_service.grpc.TradeResponse;
import com.cryptoexchange.trade_service.grpc.TradeServiceGrpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class GrpcTradeListener extends TradeServiceGrpc.TradeServiceImplBase {

    private final TradeService tradeService;

    @Override
    public void executeTrade(TradeRequest request, StreamObserver<TradeResponse> responseObserver) {
        try {
            TradeResponse response = tradeService.processTrade(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(io.grpc.Status.INTERNAL
                    .withDescription("İçsel hata: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}