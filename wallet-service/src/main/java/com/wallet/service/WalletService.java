package com.wallet.service;

import com.wallet.dto.WalletTransactionResponse;
import com.wallet.entity.Wallet;

import java.util.List;

public interface WalletService {

    Wallet topUp(String userId,String assetType,Long amount,String idempotencyKey,String referenceId);


    Wallet spend( String userId, String assetType, Long amount, String idempotencyKey, String referenceId);

    Wallet getWallet(String userId,String assetType);


    List<WalletTransactionResponse> getTransactions(String userId,String assetType );

   
    Wallet bonus(String userId, String assetType, Long amount, String idempotencyKey, String referenceId);

}


