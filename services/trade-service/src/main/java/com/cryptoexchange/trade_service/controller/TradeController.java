package com.cryptoexchange.trade_service.controller;

import com.cryptoexchange.trade_service.dto.response.TradeSpecialResponse;
import com.cryptoexchange.trade_service.grpc.TradeResponse;
import com.cryptoexchange.trade_service.service.TradeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trades")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping("/me")
    public ResponseEntity<List<TradeSpecialResponse>> getMyTrades(
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(tradeService.getTradesByUser(userId));
    }

    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<List<TradeSpecialResponse>> getTradesBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(tradeService.getTradesBySymbol(symbol));
    }
}