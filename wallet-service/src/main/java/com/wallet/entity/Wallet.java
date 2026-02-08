package com.wallet.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
name = "wallet",uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "asset_type"})})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "asset_type", nullable = false)
    private String assetType;   
    @Column(nullable = false)
    private Long balance;

    @Column(nullable = false)
    private String status;    

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
