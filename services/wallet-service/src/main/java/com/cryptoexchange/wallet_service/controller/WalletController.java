package com.cryptoexchange.wallet_service.controller;

import com.cryptoexchange.wallet_service.dto.request.DepositRequest;
import com.cryptoexchange.wallet_service.dto.request.WithdrawRequest;
import com.cryptoexchange.wallet_service.dto.response.BalanceResponse;
import com.cryptoexchange.wallet_service.dto.response.TransactionResponse;
import com.cryptoexchange.wallet_service.dto.response.WalletResponse;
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
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/me")
    public ResponseEntity<WalletResponse> getMyWallet(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(
                walletService.getWalletByUserId(principal.getUserId())
        );
    }

    @PostMapping("/me/deposits")
    public ResponseEntity<BalanceResponse> deposit(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.ok(
                walletService.deposit(principal.getUserId(), request.getAsset(), request.getAmount())
        );
    }

    @PostMapping("/me/withdrawals")
    public ResponseEntity<BalanceResponse> withdraw(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.ok(
                walletService.withdraw(principal.getUserId(), request.getAsset(), request.getAmount())
        );
    }

    @GetMapping("/me/transactions")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @AuthenticationPrincipal UserPrincipal principal,
            Pageable pageable) {
        return ResponseEntity.ok(
                walletService.getTransactions(principal.getUserId(), pageable)
        );
    }
}