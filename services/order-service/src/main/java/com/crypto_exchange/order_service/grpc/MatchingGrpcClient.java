package com.crypto_exchange.order_service.grpc;

import com.crypto_exchange.order_service.entity.Order;
import com.cryptoexchange.order_service.grpc.*;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MatchingGrpcClient {

    @GrpcClient("matching-engine")
    private MatchingServiceGrpc.MatchingServiceBlockingStub matchingStub;

    public MatchingOrderResponse submitOrder(Order order) {
        log.info("Calling Matching.SubmitOrder: orderId={}, symbol={}, side={}",
                order.getId(), order.getSymbol(), order.getSide());

        MatchingOrderRequest request = MatchingOrderRequest.newBuilder()
                .setOrderId(order.getId().toString())
                .setUserId(order.getUserId().toString())
                .setSymbol(order.getSymbol())
                .setSide(order.getSide().name())
                .setPrice(order.getPrice().toString())
                .setAmount(order.getAmount().toString())
                .build();

        try {
            MatchingOrderResponse response = matchingStub.submitOrder(request);
            log.info("Matching.SubmitOrder success: status={}", response.getStatus());
            return response;
        } catch (Exception e) {
            log.error("Matching.SubmitOrder failed", e);
            throw new RuntimeException("Failed to submit order to matching: " + e.getMessage(), e);
        }
    }

    public CancelResponse cancelOrder(String orderId, String symbol) {
        log.info("Calling Matching.CancelOrder: orderId={}, symbol={}", orderId, symbol);

        CancelRequest request = CancelRequest.newBuilder()
                .setOrderId(orderId)
                .setSymbol(symbol)
                .build();

        try {
            CancelResponse response = matchingStub.cancelOrder(request);
            log.info("Matching.CancelOrder success: status={}", response.getStatus());
            return response;
        } catch (Exception e) {
            log.error("Matching.CancelOrder failed", e);
            throw new RuntimeException("Failed to cancel order in matching: " + e.getMessage(), e);
        }
    }


}
