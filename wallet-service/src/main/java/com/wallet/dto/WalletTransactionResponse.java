package com.wallet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import com.wallet.enums.TransactionType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletTransactionResponse {

    private Long transactionId;

    private String userId;

    private String assetType;

    private TransactionType transactionType; 

    private Long amount;

    private Long balanceBefore;

    private Long balanceAfter;

    private String referenceId;

    private String idempotencyKey;

    private LocalDateTime createdAt;
}