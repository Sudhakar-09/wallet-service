package com.wallet.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.wallet.entity.Wallet;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {


    Optional<Wallet> findByUserIdAndAssetType(String userId, String assetType);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT w FROM Wallet w
        WHERE w.userId = :userId
          AND w.assetType = :assetType
    """)
    Optional<Wallet> findForUpdate(
        @Param("userId") String userId,
        @Param("assetType") String assetType
    );
}