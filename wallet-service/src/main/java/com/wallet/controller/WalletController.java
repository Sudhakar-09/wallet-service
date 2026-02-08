package com.wallet.controller;

import com.wallet.dto.WalletRequest;
import com.wallet.dto.WalletResponse;
import com.wallet.dto.WalletTransactionResponse;
import com.wallet.entity.Wallet;
import com.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;


    @PostMapping("/{userId}/topup")
    public WalletResponse topUp(
            @PathVariable String userId,
            @Valid @RequestBody WalletRequest request
    ) {
        log.info("ENTER | Top-up request | userId={} assetType={} amount={}",
                userId, request.getAssetType(), request.getAmount());

        Wallet wallet = walletService.topUp(
                userId,
                request.getAssetType(),
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getReferenceId()
        );

        log.info("SUCCESS | Top-up completed | userId={} assetType={} balance={}",
                userId, wallet.getAssetType(), wallet.getBalance());

        return new WalletResponse(
                wallet.getUserId(),
                wallet.getAssetType(),
                wallet.getBalance()
        );
    }


    @PostMapping("/{userId}/spend")
    public WalletResponse spend(
            @PathVariable String userId,
            @Valid @RequestBody WalletRequest request
    ) {
        log.info("ENTER | Spend request | userId={} assetType={} amount={}",
                userId, request.getAssetType(), request.getAmount());

        Wallet wallet = walletService.spend(
                userId,
                request.getAssetType(),
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getReferenceId()
        );

        log.info("SUCCESS | Spend completed | userId={} assetType={} balance={}",
                userId, wallet.getAssetType(), wallet.getBalance());

        return new WalletResponse(
                wallet.getUserId(),
                wallet.getAssetType(),
                wallet.getBalance()
        );
    }


    @GetMapping("/{userId}/balance")
    public WalletResponse balance(
            @PathVariable String userId,
            @RequestParam String assetType
    ) {
        log.info("ENTER | Balance fetch | userId={} assetType={}",
                userId, assetType);

        Wallet wallet = walletService.getWallet(userId, assetType);

        log.info("SUCCESS | Balance fetched | userId={} assetType={} balance={}",
                userId, assetType, wallet.getBalance());

        return new WalletResponse(
                wallet.getUserId(),
                wallet.getAssetType(),
                wallet.getBalance()
        );
    }


    @GetMapping("/{userId}/transactions")
    public Object transactions(
            @PathVariable String userId,
            @RequestParam(required = false) String assetType
    ) {
        log.info("ENTER | Transaction history request | userId={} assetType={}",
                userId, assetType);

        List<WalletTransactionResponse> transactions =
                walletService.getTransactions(userId, assetType);

        if (transactions.isEmpty()) {
            log.warn("NO DATA | No transactions found | userId={} assetType={}",
                    userId, assetType);

            return Map.of(
                    "message", "No transactions yet"
            );
        }

        log.info("SUCCESS | Transactions fetched | userId={} count={}",
                userId, transactions.size());

        return transactions;
    }

    @GetMapping("/ping")
    public String ping() {
        return "OK";
    }

    @PostMapping("/{userId}/bonus")
    public WalletResponse bonus(
            @PathVariable String userId,
            @Valid @RequestBody WalletRequest request
    ) {
        log.info("ENTER | BONUS API | userId={} assetType={} amount={} idempotencyKey={}",
                userId, request.getAssetType(), request.getAmount(), request.getIdempotencyKey());

        Wallet wallet = walletService.bonus(
                userId,
                request.getAssetType(),
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getReferenceId()
        );

        log.info("SUCCESS | BONUS API | userId={} assetType={} balance={}",
                wallet.getUserId(), wallet.getAssetType(), wallet.getBalance());

        return new WalletResponse(
                wallet.getUserId(),
                wallet.getAssetType(),
                wallet.getBalance()
        );

    }
}
