package com.crypto_exchange.matching_engine.grpc;

import com.crypto_exchange.matching_engine.service.MatchingService;
import com.crypto_exchange.matching_engine.service.OrderBookService;
import com.cryptoexchange.matching_engine.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class GrpcMatchingService extends MatchingServiceGrpc.MatchingServiceImplBase {

    private final OrderBookService orderBookService;
    private final MatchingService matchingService;

    @Override
    public void submitOrder(MatchingOrderRequest request, StreamObserver<MatchingOrderResponse> responseObserver) {
        log.info("SubmitOrder received: orderId={}, symbol={}, side={}, price={}, amount={}",
                request.getOrderId(), request.getSymbol(), request.getSide(),
                request.getPrice(), request.getAmount());

        try {
            matchingService.processOrder(request);  // ← addOrder yerine processOrder

            MatchingOrderResponse response = MatchingOrderResponse.newBuilder()
                    .setOrderId(request.getOrderId())
                    .setStatus("ACCEPTED")
                    .setMessage("Order processed")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("SubmitOrder failed", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("SubmitOrder failed: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void cancelOrder(CancelRequest request, StreamObserver<CancelResponse> responseObserver) {
        log.info("CancelOrder received: orderId={}, symbol={}",
                request.getOrderId(),
                request.getSymbol());

        try {
            boolean removed = orderBookService.removeOrder(request.getOrderId(), request.getSymbol());


            CancelResponse response = CancelResponse.newBuilder()
                    .setOrderId(request.getOrderId())
                    .setStatus(removed ? "CANCELLED" : "NOT_FOUND")
                    .setMessage(removed ? "Order removed from orderbook" : "Order not found in orderbook")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("CancelOrder failed", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("CancelOrder failed: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}