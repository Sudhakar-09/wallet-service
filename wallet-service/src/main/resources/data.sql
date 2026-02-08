-- =========================
-- ASSET TYPES
-- =========================
INSERT INTO asset_type (name)
VALUES
    ('GOLD_COINS'),
    ('DIAMONDS'),
    ('LOYALTY_POINTS')
ON CONFLICT (name) DO NOTHING;

-- =========================
-- SYSTEM (TREASURY) WALLET
-- =========================
INSERT INTO wallet (user_id, asset_type, balance, status, created_at, updated_at)
VALUES
    ('SYSTEM', 'GOLD_COINS', 1000000, 'ACTIVE', NOW(), NOW())
ON CONFLICT (user_id, asset_type) DO NOTHING;

-- =========================
-- USER WALLETS
-- =========================
INSERT INTO wallet (user_id, asset_type, balance, status, created_at, updated_at)
VALUES
    ('user_101', 'GOLD_COINS', 500, 'ACTIVE', NOW(), NOW()),
    ('user_102', 'GOLD_COINS', 300, 'ACTIVE', NOW(), NOW())
ON CONFLICT (user_id, asset_type) DO NOTHING;
