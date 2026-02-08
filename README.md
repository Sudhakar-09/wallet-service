# Wallet Service – Internal Credit Ledger System

## 1. Project Overview

This project implements an **Internal Wallet Service** for a high-traffic application such as a **gaming platform** or **loyalty rewards system**.

It manages **application-specific virtual credits** like `GOLD_COINS`, `DIAMONDS`, or `LOYALTY_POINTS` in a **closed-loop system**.

### Key Characteristics
- Credits are **not real money**
- Cannot be transferred between users
- Exist only inside the application
- Strong **data integrity & auditability**
- Safe under **high concurrency**
- Fully **idempotent**

---

## 2. Live Deployment

The service is already deployed on AWS EC2.

**Base URL**
```
http://13.61.176.90:8080
```

All APIs below can be tested directly using this URL.

---

## 3. Tech Stack

| Layer | Technology |
|-----|-----------|
| Language | Java 17 |
| Framework | Spring Boot |
| Database | PostgreSQL |
| ORM | Spring Data JPA (Hibernate) |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| Deployment | AWS EC2 |
| Logging | SLF4J + Logback |

---

## 4. Database Structure

### 4.1 asset_type
Stores supported virtual assets.

```
id | name
```

Seeded Values:
```
GOLD_COINS
DIAMONDS
LOYALTY_POINTS
```

---

### 4.2 wallet
Stores **current balance per user per asset**.

```
id
user_id
asset_type
balance
status
created_at
updated_at
```

---

### 4.3 wallet_transaction_audit
Immutable ledger table recording **every transaction**.

```
id
wallet_id
user_id
asset_type
transaction_type
amount
balance_before
balance_after
idempotency_key
reference_id
created_at
```

---

## 5. Pre-Seeded Users & Balances

The database is initialized automatically using a SQL seed script.

### Users
| User ID | Description |
|-------|-------------|
| SYSTEM | System / Treasury wallet |
| user_101 | Sample user |
| user_102 | Sample user |

### Initial Balances
```
SYSTEM   → 1,000,000 GOLD_COINS
user_101 → 500 GOLD_COINS
user_102 → 300 GOLD_COINS
```

You can immediately perform operations on these users.

---

## 6. Idempotency Strategy

All write operations require an `idempotencyKey`.

### Rules
- Must be **unique per logical request**
- Duplicate keys **do not re-execute**
- Prevents double credit / double spend
- Enforced via unique constraint in audit table

---

## 7. API Endpoints

---

### 7.1 BONUS – Free Credits to User

Issues free credits such as referral or promotional bonuses.

**Endpoint**
```
POST /wallets/{userId}/bonus
```

**curl**
```bash
curl --location 'http://13.61.176.90:8080/wallets/user_101/bonus' \
--header 'Content-Type: application/json' \
--data '{
  "assetType": "GOLD_COINS",
  "amount": 4,
  "idempotencyKey": "bonus-user101-001",
  "referenceId": "REFERRAL_BONUS_JAN"
}'
```

**Response**
```json
{
  "userId": "user_101",
  "assetType": "GOLD_COINS",
  "balance": 504
}
```

---

### 7.2 SPEND – Use Credits

Deducts credits from user wallet.

**Endpoint**
```
POST /wallets/{userId}/spend
```

**curl**
```bash
curl --location 'http://13.61.176.90:8080/wallets/user_101/spend' \
--header 'Content-Type: application/json' \
--data '{
  "assetType": "GOLD_COINS",
  "amount": 1,
  "idempotencyKey": "spend-00",
  "referenceId": "ORDER_124"
}'
```

**Response**
```json
{
  "userId": "user_101",
  "assetType": "GOLD_COINS",
  "balance": 503
}
```

**Insufficient Balance**
```json
{
  "error": "Insufficient balance"
}
```

---

### 7.3 TOP-UP – Purchase Credits

Credits wallet after successful payment.

**Endpoint**
```
POST /wallets/{userId}/topup
```

**curl**
```bash
curl --location 'http://13.61.176.90:8080/wallets/user_101/topup' \
--header 'Content-Type: application/json' \
--data '{
  "assetType": "GOLD_COINS",
  "amount": 2100,
  "idempotencyKey": "topup-002",
  "referenceId": "INIT_TOPUP"
}'
```

**Response**
```json
{
  "userId": "user_101",
  "assetType": "GOLD_COINS",
  "balance": 2603
}
```

---

### 7.4 GET BALANCE

Fetch current wallet balance.

**Endpoint**
```
GET /wallets/{userId}/balance
```

**curl**
```bash
curl --location 'http://13.61.176.90:8080/wallets/user_101/balance?assetType=GOLD_COINS'
```

**Response**
```json
{
  "userId": "user_101",
  "assetType": "GOLD_COINS",
  "balance": 2603
}
```

---

### 7.5 TRANSACTION HISTORY

Returns full ledger for a user and asset.

**Endpoint**
```
GET /wallets/{userId}/transactions
```

**curl**
```bash
curl --location 'http://13.61.176.90:8080/wallets/user_101/transactions?assetType=GOLD_COINS'
```

**Response**
```json
[
  {
    "transactionId": 12,
    "transactionType": "TOPUP",
    "amount": 2100,
    "balanceBefore": 503,
    "balanceAfter": 2603,
    "referenceId": "INIT_TOPUP",
    "createdAt": "2026-02-08T13:10:12Z"
  }
]
```

If no transactions:
```json
[]
```

---

## 8. Docker Setup (Local)

```bash
docker-compose up -d --build
```

Starts:
- PostgreSQL
- pgAdmin
- Wallet Service

---

## 9. Concurrency & Data Safety

- Row-level locking (`SELECT FOR UPDATE`)
- Single DB transaction per operation
- Idempotency enforcement
- Immutable audit ledger
- Balance never goes negative

---

## 10. Conclusion

This wallet service is:
- Production-ready
- Fully auditable
- Concurrency-safe
- Idempotent
- Containerized
- Deployed & testable

Seeded users:
```
SYSTEM
user_101
user_102
```

You can start testing immediately.

---

## Author

**Sudhakar S**  
Backend Engineer – Java / Spring Boot
