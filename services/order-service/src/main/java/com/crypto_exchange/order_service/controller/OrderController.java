package com.crypto_exchange.order_service.controller;



import com.crypto_exchange.order_service.dto.request.CreateOrderRequest;
import com.crypto_exchange.order_service.dto.response.OrderResponse;
import com.crypto_exchange.order_service.dto.response.PageResponse;
import com.crypto_exchange.order_service.security.UserPrincipal;
import com.crypto_exchange.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.createOrder(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.getOrder(principal.getUserId(), orderId));
    }

    @GetMapping("/me")
    public ResponseEntity<PageResponse<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            Pageable pageable) {
        return ResponseEntity.ok(orderService.getMyOrders(principal.getUserId(), pageable));
    }

    @GetMapping("/me/open")
    public ResponseEntity<List<OrderResponse>> getMyOpenOrders(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(orderService.getMyOpenOrders(principal.getUserId()));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<OrderResponse> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.cancelOrder(principal.getUserId(), orderId));
    }
}