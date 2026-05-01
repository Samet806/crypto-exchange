package com.cryptoexchange.wallet_service.controller;

import com.cryptoexchange.wallet_service.dto.request.LockBalanceRequest;
import com.cryptoexchange.wallet_service.dto.response.BalanceResponse;
import com.cryptoexchange.wallet_service.dto.response.TransactionResponse;
import com.cryptoexchange.wallet_service.security.UserPrincipal;
import com.cryptoexchange.wallet_service.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets/internal")
@RequiredArgsConstructor
public class WalletInternalController {

    private final WalletService walletService;

    @PostMapping("/lock")
    public ResponseEntity<BalanceResponse> lock(@Valid @RequestBody LockBalanceRequest request) {
        return ResponseEntity.ok(
                walletService.lockBalance(
                        request.getUserId(),
                        request.getAsset(),
                        request.getAmount(),
                        request.getOrderId()
                )
        );
    }

    @PostMapping("/unlock")
    public ResponseEntity<BalanceResponse> unlock(@Valid @RequestBody LockBalanceRequest request) {
        return ResponseEntity.ok(
                walletService.unlockBalance(
                        request.getUserId(),
                        request.getAsset(),
                        request.getAmount(),
                        request.getOrderId()
                )
        );
    }



}