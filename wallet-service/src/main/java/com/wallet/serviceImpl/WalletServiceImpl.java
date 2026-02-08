package com.wallet.serviceImpl;

import com.wallet.dto.WalletTransactionResponse;
import com.wallet.entity.Wallet;
import com.wallet.entity.WalletTransactionAudit;
import com.wallet.enums.TransactionType;
import com.wallet.exception.InsufficientBalanceException;
import com.wallet.repository.WalletRepository;
import com.wallet.repository.WalletTransactionAuditRepository;
import com.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionAuditRepository auditRepository;


    @Override
    @Transactional
    public Wallet topUp(
            String userId,
            String assetType,
            Long amount,
            String idempotencyKey,
            String referenceId) {
        log.info("TOPUP | userId={} assetType={} amount={}", userId, assetType, amount);

        auditRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(a -> {
                    log.warn("Duplicate TOPUP | idempotencyKey={}", idempotencyKey);
                    throw new RuntimeException("Duplicate transaction");
                });

        Wallet wallet = walletRepository.findForUpdate(userId, assetType)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        long before = wallet.getBalance();
        long after = before + amount;

        wallet.setBalance(after);
        wallet.setUpdatedAt(LocalDateTime.now());

        walletRepository.saveAndFlush(wallet);

        auditRepository.save(
                WalletTransactionAudit.builder()
                        .walletId(wallet.getId())
                        .userId(userId)
                        .assetType(assetType)
                        .transactionType(TransactionType.TOPUP)
                        .amount(amount)
                        .balanceBefore(before)
                        .balanceAfter(after)
                        .idempotencyKey(idempotencyKey)
                        .referenceId(referenceId)
                        .createdAt(LocalDateTime.now())
                        .build());

        log.info("TOPUP DONE | before={} after={}", before, after);
        return wallet;
    }


    @Override
    @Transactional
    public Wallet spend(
            String userId,
            String assetType,
            Long amount,
            String idempotencyKey,
            String referenceId) {
        log.info("SPEND | userId={} assetType={} amount={}", userId, assetType, amount);

        auditRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(a -> {
                    log.warn("Duplicate SPEND | idempotencyKey={}", idempotencyKey);
                    throw new RuntimeException("Duplicate transaction");
                });

        Wallet wallet = walletRepository.findForUpdate(userId, assetType)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        long before = wallet.getBalance();

        if (before < amount) {
            log.warn("INSUFFICIENT BALANCE | balance={} required={}", before, amount);
            throw new InsufficientBalanceException("Insufficient balance");
        }

        long after = before - amount;

        wallet.setBalance(after);
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.saveAndFlush(wallet);

        auditRepository.save(
                WalletTransactionAudit.builder()
                        .walletId(wallet.getId())
                        .userId(userId)
                        .assetType(assetType)
                        .transactionType(TransactionType.SPEND)
                        .amount(-amount)
                        .balanceBefore(before)
                        .balanceAfter(after)
                        .idempotencyKey(idempotencyKey)
                        .referenceId(referenceId)
                        .createdAt(LocalDateTime.now())
                        .build());

        log.info("SPEND DONE | before={} after={}", before, after);
        return wallet;
    }


    @Override
    public Wallet getWallet(String userId, String assetType) {
        log.info("Balance fetch request | userId={} assetType={}", userId, assetType);

        Wallet wallet = walletRepository.findByUserIdAndAssetType(userId, assetType)
                .orElseThrow(() -> {
                    log.error("Wallet not found while fetching balance | userId={} assetType={}",
                            userId, assetType);
                    return new RuntimeException("Wallet not found");
                });

        log.info("Balance fetched | userId={} assetType={} balance={}",
                userId, assetType, wallet.getBalance());

        return wallet;
    }

    @Override
    public List<WalletTransactionResponse> getTransactions(String userId, String assetType) {
        log.info("Transaction history request | userId={} assetType={}", userId, assetType);

        List<WalletTransactionAudit> audits = auditRepository.findByUserIdAndAssetTypeOrderByCreatedAtDesc(userId,
                assetType);

        if (audits.isEmpty()) {
            log.info("No transactions found | userId={} assetType={}", userId, assetType);
        }

        return audits.stream()
                .map(a -> WalletTransactionResponse.builder()
                        .transactionId(a.getId())
                        .userId(a.getUserId())
                        .assetType(a.getAssetType())
                        .transactionType(a.getTransactionType())
                        .amount(a.getAmount())
                        .balanceBefore(a.getBalanceBefore())
                        .balanceAfter(a.getBalanceAfter())
                        .referenceId(a.getReferenceId())
                        .idempotencyKey(a.getIdempotencyKey())
                        .createdAt(a.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }


    @Override
    @Transactional
    public Wallet bonus(
            String userId,
            String assetType,
            Long amount,
            String idempotencyKey,
            String referenceId) {
        log.info("BONUS request | userId={} assetType={} amount={} idempotencyKey={}",
                userId, assetType, amount, idempotencyKey);

        auditRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(a -> {
                    log.warn("Duplicate BONUS detected | idempotencyKey={}", idempotencyKey);
                    throw new RuntimeException("Duplicate transaction");
                });

        Wallet wallet = walletRepository
                .findForUpdate(userId, assetType)
                .orElseThrow(() -> {
                    log.error("Wallet not found for BONUS | userId={} assetType={}", userId, assetType);
                    return new RuntimeException("Wallet not found");
                });

        Long before = wallet.getBalance();
        Long after = before + amount;

        wallet.setBalance(after);
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        WalletTransactionAudit audit = WalletTransactionAudit.builder()
                .walletId(wallet.getId())
                .userId(userId)
                .assetType(assetType)
                .transactionType(TransactionType.BONUS)
                .amount(amount)
                .balanceBefore(before)
                .balanceAfter(after)
                .idempotencyKey(idempotencyKey)
                .referenceId(referenceId)
                .createdAt(LocalDateTime.now())
                .build();

        auditRepository.save(audit);

        log.info("BONUS success | userId={} assetType={} before={} after={}",
                userId, assetType, before, after);

        return wallet;
    }

}
