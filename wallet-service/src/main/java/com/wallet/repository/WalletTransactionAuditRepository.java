package com.wallet.repository;

import com.wallet.entity.WalletTransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WalletTransactionAuditRepository
        extends JpaRepository<WalletTransactionAudit, Long> {

    Optional<WalletTransactionAudit> findByIdempotencyKey(String idempotencyKey);

    List<WalletTransactionAudit>
    findByUserIdAndAssetTypeOrderByCreatedAtDesc(String userId, String assetType);
}