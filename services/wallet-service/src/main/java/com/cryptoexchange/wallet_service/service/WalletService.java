package com.cryptoexchange.wallet_service.service;

import com.cryptoexchange.wallet_service.dto.response.BalanceResponse;
import com.cryptoexchange.wallet_service.dto.response.TransactionResponse;
import com.cryptoexchange.wallet_service.dto.response.WalletResponse;
import com.cryptoexchange.wallet_service.entity.*;
import com.cryptoexchange.wallet_service.event.BalanceUpdatedEvent;
import com.cryptoexchange.wallet_service.event.TradeExecutedEvent;
import com.cryptoexchange.wallet_service.event.WalletCreatedEvent;
import com.cryptoexchange.wallet_service.exception.InsufficientBalanceException;
import com.cryptoexchange.wallet_service.exception.WalletNotFoundException;
import com.cryptoexchange.wallet_service.kafka.WalletEventPublisher;
import com.cryptoexchange.wallet_service.mapper.WalletMapper;
import com.cryptoexchange.wallet_service.repository.BalanceRepository;
import com.cryptoexchange.wallet_service.repository.WalletRepository;
import com.cryptoexchange.wallet_service.repository.WalletTransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletEventPublisher walletEventPublisher;
    private final BalanceRepository balanceRepository;
    private final WalletMapper walletMapper;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ApplicationEventPublisher applicationEventPublisher;


    public WalletService(WalletRepository walletRepository, WalletEventPublisher walletEventPublisher, BalanceRepository balanceRepository, WalletMapper walletMapper, WalletTransactionRepository walletTransactionRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.walletRepository = walletRepository;
        this.walletEventPublisher = walletEventPublisher;
        this.balanceRepository = balanceRepository;
        this.walletMapper = walletMapper;
        this.walletTransactionRepository = walletTransactionRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public void createWalletForUser(UUID userId) {
        Optional<Wallet> existing = walletRepository.findByUserId(userId);
        if (existing.isPresent()) {
            log.warn("Wallet already exists for user: {}", userId);
            return;
        }

        Wallet wallet = Wallet.builder()
                .userId(userId)
                .status(WalletStatus.ACTIVE)
                .build();

        Wallet saved = walletRepository.save(wallet);

        walletEventPublisher.publishWalletCreated(
                WalletCreatedEvent.builder()
                        .walletId(saved.getId())
                        .userId(saved.getUserId())
                        .createdAt(LocalDateTime.now())
                        .build()
        );

    }

    @Transactional(readOnly = true)
    public WalletResponse getWalletByUserId(UUID userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));

        return walletMapper.toWalletResponse(wallet);
    }

    @Transactional
    public BalanceResponse deposit(UUID userId, String asset, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));

        Balance balance = balanceRepository
                .findByWalletIdAndAssetForUpdate(wallet.getId(), asset)
                .orElseGet(() -> {
                    return Balance.builder()
                            .wallet(wallet)
                            .asset(asset)
                            .availableAmount(BigDecimal.ZERO)
                            .lockedAmount(BigDecimal.ZERO)
                            .build();
                });

        BigDecimal balanceBefore = balance.getAvailableAmount();
        balance.setAvailableAmount(balance.getAvailableAmount().add(amount));
        BigDecimal balanceAfter = balance.getAvailableAmount();

        Balance saved = balanceRepository.save(balance);

        recordTransaction(
                wallet.getId(), asset, amount,
                TransactionType.DEPOSIT, null,
                balanceBefore, balanceAfter
        );

        log.info("Deposit completed: userId={}, asset={}, amount={}", userId, asset, amount);

        publishBalanceUpdated(wallet, saved, "DEPOSIT");

        return walletMapper.toBalanceResponse(saved);
    }

    @Transactional
    public BalanceResponse withdraw(UUID userId, String asset, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));

        Balance balance = balanceRepository
                .findByWalletIdAndAssetForUpdate(wallet.getId(), asset)
                .orElseThrow(() -> new InsufficientBalanceException(
                        "No balance for asset: " + asset));

        if (balance.getAvailableAmount().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Available: " + balance.getAvailableAmount());
        }

        BigDecimal balanceBefore = balance.getAvailableAmount();
        balance.setAvailableAmount(balance.getAvailableAmount().subtract(amount));
        BigDecimal balanceAfter = balance.getAvailableAmount();

        Balance saved = balanceRepository.save(balance);

        recordTransaction(
                wallet.getId(), asset, amount,
                TransactionType.WITHDRAW, null,
                balanceBefore, balanceAfter
        );

        log.info("Withdraw completed: userId={}, asset={}, amount={}", userId, asset, amount);

        publishBalanceUpdated(wallet, saved, "WITHDRAW");

        return walletMapper.toBalanceResponse(saved);
    }

    @Transactional
    public BalanceResponse lockBalance(UUID userId, String asset, BigDecimal amount, String orderId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));

        Balance balance = balanceRepository
                .findByWalletIdAndAssetForUpdate(wallet.getId(), asset)
                .orElseThrow(() -> new InsufficientBalanceException(
                        "No balance for asset: " + asset));

        if (balance.getAvailableAmount().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient available balance to lock. Available: "
                            + balance.getAvailableAmount() + ", requested: " + amount);
        }

        BigDecimal balanceBefore = balance.getAvailableAmount();

        balance.setAvailableAmount(balance.getAvailableAmount().subtract(amount));
        balance.setLockedAmount(balance.getLockedAmount().add(amount));

        Balance saved = balanceRepository.save(balance);

        recordTransaction(
                wallet.getId(), asset, amount,
                TransactionType.LOCK, orderId,
                balanceBefore, saved.getAvailableAmount()
        );

        log.info("Balance locked: userId={}, asset={}, amount={}, orderId={}",
                userId, asset, amount, orderId);

        publishBalanceUpdated(wallet, saved, "LOCK");

        return walletMapper.toBalanceResponse(saved);
    }

    @Transactional
    public BalanceResponse unlockBalance(UUID userId, String asset, BigDecimal amount, String orderId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));

        Balance balance = balanceRepository
                .findByWalletIdAndAssetForUpdate(wallet.getId(), asset)
                .orElseThrow(() -> new InsufficientBalanceException(
                        "No balance for asset: " + asset));

        if (balance.getLockedAmount().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient locked balance to unlock. Locked: "
                            + balance.getLockedAmount() + ", requested: " + amount);
        }

        BigDecimal balanceBefore = balance.getAvailableAmount();

        balance.setLockedAmount(balance.getLockedAmount().subtract(amount));
        balance.setAvailableAmount(balance.getAvailableAmount().add(amount));

        Balance saved = balanceRepository.save(balance);

        recordTransaction(
                wallet.getId(), asset, amount,
                TransactionType.UNLOCK, orderId,
                balanceBefore, saved.getAvailableAmount()
        );

        log.info("Balance unlocked: userId={}, asset={}, amount={}, orderId={}",
                userId, asset, amount, orderId);
        publishBalanceUpdated(wallet, saved, "UNLOCK");
        return walletMapper.toBalanceResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(UUID userId, Pageable pageable) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet not found for user: " + userId));

        return walletTransactionRepository
                .findByWalletIdOrderByCreatedAtDesc(wallet.getId(), pageable)
                .map(walletMapper::toTransactionResponse);
    }

    private void recordTransaction(
            UUID walletId,
            String asset,
            BigDecimal amount,
            TransactionType type,
            String referenceId,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter) {

        WalletTransaction tx = WalletTransaction.builder()
                .walletId(walletId)
                .asset(asset)
                .amount(amount)
                .type(type)
                .referenceId(referenceId)
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .build();

         walletTransactionRepository.save(tx);
    }

    private void publishBalanceUpdated(
            Wallet wallet,
            Balance balance,
            String operation) {

        BalanceUpdatedEvent event = BalanceUpdatedEvent.builder()
                .walletId(wallet.getId())
                .userId(wallet.getUserId())
                .asset(balance.getAsset())
                .availableAmount(balance.getAvailableAmount())
                .lockedAmount(balance.getLockedAmount())
                .operation(operation)
                .occurredAt(LocalDateTime.now())
                .build();


        applicationEventPublisher.publishEvent(event);
    }

    @Transactional
    public void settleTrade(TradeExecutedEvent event) {
        String[] parts = event.getSymbol().split("/");
        String baseAsset = parts[0];   // BTC
        String quoteAsset = parts[1];  // USDT

        BigDecimal baseAmount = event.getAmount();                       // 0.01 BTC
        BigDecimal quoteAmount = event.getPrice().multiply(baseAmount);  // 600 USDT

        // Buyer: locked USDT azalır, available BTC artar
        settleBuyer(event.getBuyerId(), baseAsset, baseAmount, quoteAsset, quoteAmount, event.getTradeId());

        // Seller: locked BTC azalır, available USDT artar
        settleSeller(event.getSellerId(), baseAsset, baseAmount, quoteAsset, quoteAmount, event.getTradeId());
    }

    private void settleBuyer(
            UUID buyerId,
            String baseAsset, BigDecimal baseAmount,
            String quoteAsset, BigDecimal quoteAmount,
            UUID tradeId) {

        Wallet wallet = walletRepository.findByUserId(buyerId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Buyer wallet not found: " + buyerId));

        // 1. Locked quote (USDT) azalt
        Balance quoteBalance = balanceRepository
                .findByWalletIdAndAssetForUpdate(wallet.getId(), quoteAsset)
                .orElseThrow(() -> new IllegalStateException(
                        "Buyer has no " + quoteAsset + " balance"));

        if (quoteBalance.getLockedAmount().compareTo(quoteAmount) < 0) {
            throw new IllegalStateException(
                    "Insufficient locked " + quoteAsset + " for buyer");
        }

        BigDecimal balanceBefore = quoteBalance.getAvailableAmount();
        quoteBalance.setLockedAmount(quoteBalance.getLockedAmount().subtract(quoteAmount));
        Balance savedQuote = balanceRepository.save(quoteBalance);

        recordTransaction(
                wallet.getId(), quoteAsset, quoteAmount,
                TransactionType.SETTLE_BUY, tradeId.toString(),
                balanceBefore, savedQuote.getAvailableAmount()
        );
        publishBalanceUpdated(wallet, savedQuote, "SETTLE_BUY");

        // 2. Available base (BTC) ekle
        Balance baseBalance = balanceRepository
                .findByWalletIdAndAsset(wallet.getId(), baseAsset)
                .orElseGet(() -> {
                    Balance newBalance = Balance.builder()
                            .asset(baseAsset)
                            .availableAmount(BigDecimal.ZERO)
                            .lockedAmount(BigDecimal.ZERO)
                            .build();
                    wallet.addBalance(newBalance);
                    return newBalance;
                });

        BigDecimal baseBalanceBefore = baseBalance.getAvailableAmount();
        baseBalance.setAvailableAmount(baseBalance.getAvailableAmount().add(baseAmount));
        Balance savedBase = balanceRepository.save(baseBalance);

        recordTransaction(
                wallet.getId(), baseAsset, baseAmount,
                TransactionType.SETTLE_BUY, tradeId.toString(),
                baseBalanceBefore, savedBase.getAvailableAmount()
        );
        publishBalanceUpdated(wallet, savedBase, "SETTLE_BUY");

        log.info("Buyer settled: userId={}, +{} {}, -{} locked {}",
                buyerId, baseAmount, baseAsset, quoteAmount, quoteAsset);
    }

    private void settleSeller(
            UUID sellerId,
            String baseAsset, BigDecimal baseAmount,
            String quoteAsset, BigDecimal quoteAmount,
            UUID tradeId) {

        Wallet wallet = walletRepository.findByUserId(sellerId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Seller wallet not found: " + sellerId));

        // 1. Locked base (BTC) azalt
        Balance baseBalance = balanceRepository
                .findByWalletIdAndAssetForUpdate(wallet.getId(), baseAsset)
                .orElseThrow(() -> new IllegalStateException(
                        "Seller has no " + baseAsset + " balance"));

        if (baseBalance.getLockedAmount().compareTo(baseAmount) < 0) {
            throw new IllegalStateException(
                    "Insufficient locked " + baseAsset + " for seller");
        }

        BigDecimal balanceBefore = baseBalance.getAvailableAmount();
        baseBalance.setLockedAmount(baseBalance.getLockedAmount().subtract(baseAmount));
        Balance savedBase = balanceRepository.save(baseBalance);

        recordTransaction(
                wallet.getId(), baseAsset, baseAmount,
                TransactionType.SETTLE_SELL, tradeId.toString(),
                balanceBefore, savedBase.getAvailableAmount()
        );
        publishBalanceUpdated(wallet, savedBase, "SETTLE_SELL");

        // 2. Available quote (USDT) ekle
        Balance quoteBalance = balanceRepository
                .findByWalletIdAndAsset(wallet.getId(), quoteAsset)
                .orElseGet(() -> {
                    Balance newBalance = Balance.builder()
                            .asset(quoteAsset)
                            .availableAmount(BigDecimal.ZERO)
                            .lockedAmount(BigDecimal.ZERO)
                            .build();
                    wallet.addBalance(newBalance);
                    return newBalance;
                });

        BigDecimal quoteBalanceBefore = quoteBalance.getAvailableAmount();
        quoteBalance.setAvailableAmount(quoteBalance.getAvailableAmount().add(quoteAmount));
        Balance savedQuote = balanceRepository.save(quoteBalance);

        recordTransaction(
                wallet.getId(), quoteAsset, quoteAmount,
                TransactionType.SETTLE_SELL, tradeId.toString(),
                quoteBalanceBefore, savedQuote.getAvailableAmount()
        );
        publishBalanceUpdated(wallet, savedQuote, "SETTLE_SELL");

        log.info("Seller settled: userId={}, +{} {}, -{} locked {}",
                sellerId, quoteAmount, quoteAsset, baseAmount, baseAsset);
    }
}