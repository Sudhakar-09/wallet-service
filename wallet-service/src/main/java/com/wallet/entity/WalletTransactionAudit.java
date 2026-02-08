package com.wallet.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.wallet.enums.TransactionType;

@Entity
@Table(name = "wallet_transaction_audit",uniqueConstraints = {@UniqueConstraint(columnNames = "idempotency_key")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTransactionAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "wallet_id", nullable = false)
    private Long walletId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "asset_type", nullable = false)
    private String assetType;


    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false)
    private Long amount;  

    @Column(name = "balance_before", nullable = false)
    private Long balanceBefore;

    @Column(name = "balance_after", nullable = false)
    private Long balanceAfter;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(name = "reference_id")
    private String referenceId; 

    @Column(nullable = false)
    private LocalDateTime createdAt;
}