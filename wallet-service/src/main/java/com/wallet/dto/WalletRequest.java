package com.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalletRequest {

    @NotBlank
    private String assetType;

    @NotNull
    private Long amount;

    @NotBlank
    private String idempotencyKey;

    private String referenceId;
}
