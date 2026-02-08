package com.wallet.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "asset_type")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssetType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
}