<scratchpad>
Let me think through this architecture systematically:
Main Modules/Features:

user - User management, profiles, KYC status
wallet - USDC wallet management (Tatum integration)
investment - Alpaca brokerage integration
remittance - Felix Pago remittance integration
shared - Common utilities, security, config
notification - Event handling and webhooks

Key Entities:

User (id, email, keycloakId, kycStatus, country, createdAt)
Wallet (id, userId, tatumAccountId, currency=USDC, balance)
WalletTransaction (id, walletId, type, amount, status, txHash, metadata)
InvestmentAccount (id, userId, alpacaAccountId, status, createdAt)
Position (id, investmentAccountId, symbol, quantity, averagePrice)
TradeOrder (id, investmentAccountId, symbol, side, type, quantity, status)
Remittance (id, userId, beneficiaryId, amount, currency, status, felixTransactionId)
Beneficiary (id, userId, name, country, accountDetails)

CQRS Pattern:
Each feature will have:

commands/ - CreateWalletCommand, TransferUSDCCommand, etc.
queries/ - GetWalletBalanceQuery, GetTransactionHistoryQuery, etc.
handlers/ - Command handlers and Query handlers
dtos/ - Request/Response DTOs

Folder Structure (Feature-Oriented):
Copyfintech-platform/
├── src/main/java/com/fintech/platform/
│   ├── user/
│   ├── wallet/
│   ├── investment/
│   ├── remittance/
│   ├── shared/
│   └── FintechPlatformApplication.java
API Endpoints:
Wallet:

POST /api/v1/wallet/transfer
GET /api/v1/wallet/balance
GET /api/v1/wallet/transactions
POST /api/v1/webhook/tatum

Investment:

GET /api/v1/investment/account
POST /api/v1/investment/fund
POST /api/v1/investment/orders
GET /api/v1/investment/orders
GET /api/v1/investment/positions

Remittance:

POST /api/v1/remittance/send
GET /api/v1/remittance/{id}
GET /api/v1/remittance/history
POST /api/v1/remittance/beneficiaries
GET /api/v1/remittance/beneficiaries
POST /api/v1/webhook/felix-pago

Database Schema Considerations:

Multi-tenancy through userId foreign keys
Audit fields (createdAt, updatedAt, createdBy)
Proper indexing on userId, status fields
Separate schemas per bounded context

Security:

KeycloakJwtAuthenticationConverter
Method-level security with @PreAuthorize
Resource ownership validation in handlers
Admin vs User roles

External Integrations:

WebClient for HTTP calls
Resilience4j for circuit breakers
Webhook controllers for callbacks
Configuration via @ConfigurationProperties

Let me now create the comprehensive architecture design.
</scratchpad>
<architecture>
Fintech Platform - Backend Architecture Design
1. Project Structure (Feature-Oriented)
   Copyfintech-platform/
   ├── src/
   │   ├── main/
   │   │   ├── java/com/fintech/platform/
   │   │   │   ├── FintechPlatformApplication.java
   │   │   │   │
   │   │   │   ├── user/
   │   │   │   │   ├── domain/
   │   │   │   │   │   ├── User.java
   │   │   │   │   │   ├── KycStatus.java
   │   │   │   │   │   └── UserRepository.java
   │   │   │   │   ├── commands/
   │   │   │   │   │   ├── CreateUserCommand.java
   │   │   │   │   │   ├── UpdateKycStatusCommand.java
   │   │   │   │   │   └── CreateUserCommandHandler.java
   │   │   │   │   ├── queries/
   │   │   │   │   │   ├── GetUserQuery.java
   │   │   │   │   │   ├── GetUserByKeycloakIdQuery.java
   │   │   │   │   │   └── GetUserQueryHandler.java
   │   │   │   │   ├── dtos/
   │   │   │   │   │   ├── UserResponseDto.java
   │   │   │   │   │   ├── CreateUserRequestDto.java
   │   │   │   │   │   └── UpdateKycRequestDto.java
   │   │   │   │   ├── api/
   │   │   │   │   │   └── UserController.java
   │   │   │   │   └── services/
   │   │   │   │       └── UserService.java
   │   │   │   │
   │   │   │   ├── wallet/
   │   │   │   │   ├── domain/
   │   │   │   │   │   ├── Wallet.java
   │   │   │   │   │   ├── WalletTransaction.java
   │   │   │   │   │   ├── TransactionType.java
   │   │   │   │   │   ├── TransactionStatus.java
   │   │   │   │   │   ├── WalletRepository.java
   │   │   │   │   │   └── WalletTransactionRepository.java
   │   │   │   │   ├── commands/
   │   │   │   │   │   ├── CreateWalletCommand.java
   │   │   │   │   │   ├── TransferUSDCCommand.java
   │   │   │   │   │   ├── InternalTransferCommand.java
   │   │   │   │   │   ├── CreateWalletCommandHandler.java
   │   │   │   │   │   ├── TransferUSDCCommandHandler.java
   │   │   │   │   │   └── InternalTransferCommandHandler.java
   │   │   │   │   ├── queries/
   │   │   │   │   │   ├── GetWalletBalanceQuery.java
   │   │   │   │   │   ├── GetTransactionHistoryQuery.java
   │   │   │   │   │   ├── GetWalletBalanceQueryHandler.java
   │   │   │   │   │   └── GetTransactionHistoryQueryHandler.java
   │   │   │   │   ├── dtos/
   │   │   │   │   │   ├── WalletResponseDto.java
   │   │   │   │   │   ├── TransferRequestDto.java
   │   │   │   │   │   ├── InternalTransferRequestDto.java
   │   │   │   │   │   ├── TransactionResponseDto.java
   │   │   │   │   │   └── TransactionHistoryResponseDto.java
   │   │   │   │   ├── api/
   │   │   │   │   │   ├── WalletController.java
   │   │   │   │   │   └── TatumWebhookController.java
   │   │   │   │   ├── services/
   │   │   │   │   │   ├── WalletService.java
   │   │   │   │   │   └── WalletReconciliationService.java
   │   │   │   │   └── integration/
   │   │   │   │       ├── TatumClient.java
   │   │   │   │       ├── TatumConfig.java
   │   │   │   │       └── dtos/
   │   │   │   │           ├── TatumCreateWalletRequest.java
   │   │   │   │           ├── TatumWalletResponse.java
   │   │   │   │           └── TatumWebhookPayload.java
   │   │   │   │
   │   │   │   ├── investment/
   │   │   │   │   ├── domain/
   │   │   │   │   │   ├── InvestmentAccount.java
   │   │   │   │   │   ├── Position.java
   │   │   │   │   │   ├── TradeOrder.java
   │   │   │   │   │   ├── OrderSide.java
   │   │   │   │   │   ├── OrderType.java
   │   │   │   │   │   ├── OrderStatus.java
   │   │   │   │   │   ├── InvestmentAccountRepository.java
   │   │   │   │   │   ├── PositionRepository.java
   │   │   │   │   │   └── TradeOrderRepository.java
   │   │   │   │   ├── commands/
   │   │   │   │   │   ├── CreateInvestmentAccountCommand.java
   │   │   │   │   │   ├── FundAccountCommand.java
   │   │   │   │   │   ├── PlaceOrderCommand.java
   │   │   │   │   │   ├── CreateInvestmentAccountCommandHandler.java
   │   │   │   │   │   ├── FundAccountCommandHandler.java
   │   │   │   │   │   └── PlaceOrderCommandHandler.java
   │   │   │   │   ├── queries/
   │   │   │   │   │   ├── GetAccountQuery.java
   │   │   │   │   │   ├── GetPositionsQuery.java
   │   │   │   │   │   ├── GetOrdersQuery.java
   │   │   │   │   │   ├── GetAccountQueryHandler.java
   │   │   │   │   │   ├── GetPositionsQueryHandler.java
   │   │   │   │   │   └── GetOrdersQueryHandler.java
   │   │   │   │   ├── dtos/
   │   │   │   │   │   ├── InvestmentAccountResponseDto.java
   │   │   │   │   │   ├── FundAccountRequestDto.java
   │   │   │   │   │   ├── PlaceOrderRequestDto.java
   │   │   │   │   │   ├── OrderResponseDto.java
   │   │   │   │   │   └── PositionResponseDto.java
   │   │   │   │   ├── api/
   │   │   │   │   │   └── InvestmentController.java
   │   │   │   │   ├── services/
   │   │   │   │   │   ├── InvestmentService.java
   │   │   │   │   │   └── PositionSyncService.java
   │   │   │   │   └── integration/
   │   │   │   │       ├── AlpacaClient.java
   │   │   │   │       ├── AlpacaConfig.java
   │   │   │   │       └── dtos/
   │   │   │   │           ├── AlpacaCreateAccountRequest.java
   │   │   │   │           ├── AlpacaAccountResponse.java
   │   │   │   │           ├── AlpacaOrderRequest.java
   │   │   │   │           └── AlpacaOrderResponse.java
   │   │   │   │
   │   │   │   ├── remittance/
   │   │   │   │   ├── domain/
   │   │   │   │   │   ├── Remittance.java
   │   │   │   │   │   ├── Beneficiary.java
   │   │   │   │   │   ├── RemittanceStatus.java
   │   │   │   │   │   ├── PayoutMethod.java
   │   │   │   │   │   ├── RemittanceRepository.java
   │   │   │   │   │   └── BeneficiaryRepository.java
   │   │   │   │   ├── commands/
   │   │   │   │   │   ├── CreateBeneficiaryCommand.java
   │   │   │   │   │   ├── SendRemittanceCommand.java
   │   │   │   │   │   ├── UpdateRemittanceStatusCommand.java
   │   │   │   │   │   ├── CreateBeneficiaryCommandHandler.java
   │   │   │   │   │   ├── SendRemittanceCommandHandler.java
   │   │   │   │   │   └── UpdateRemittanceStatusCommandHandler.java
   │   │   │   │   ├── queries/
   │   │   │   │   │   ├── GetRemittanceQuery.java
   │   │   │   │   │   ├── GetRemittanceHistoryQuery.java
   │   │   │   │   │   ├── GetBeneficiariesQuery.java
   │   │   │   │   │   ├── GetRemittanceQueryHandler.java
   │   │   │   │   │   ├── GetRemittanceHistoryQueryHandler.java
   │   │   │   │   │   └── GetBeneficiariesQueryHandler.java
   │   │   │   │   ├── dtos/
   │   │   │   │   │   ├── RemittanceResponseDto.java
   │   │   │   │   │   ├── SendRemittanceRequestDto.java
   │   │   │   │   │   ├── BeneficiaryResponseDto.java
   │   │   │   │   │   └── CreateBeneficiaryRequestDto.java
   │   │   │   │   ├── api/
   │   │   │   │   │   ├── RemittanceController.java
   │   │   │   │   │   └── FelixPagoWebhookController.java
   │   │   │   │   ├── services/
   │   │   │   │   │   ├── RemittanceService.java
   │   │   │   │   │   └── RemittanceStatusService.java
   │   │   │   │   └── integration/
   │   │   │   │       ├── FelixPagoClient.java
   │   │   │   │       ├── FelixPagoConfig.java
   │   │   │   │       └── dtos/
   │   │   │   │           ├── FelixPagoSendRequest.java
   │   │   │   │           ├── FelixPagoTransactionResponse.java
   │   │   │   │           └── FelixPagoWebhookPayload.java
   │   │   │   │
   │   │   │   └── shared/
   │   │   │       ├── security/
   │   │   │       │   ├── SecurityConfig.java
   │   │   │       │   ├── KeycloakJwtAuthenticationConverter.java
   │   │   │       │   ├── ResourceOwnershipValidator.java
   │   │   │       │   └── SecurityConstants.java
   │   │   │       ├── config/
   │   │   │       │   ├── OpenApiConfig.java
   │   │   │       │   ├── WebClientConfig.java
   │   │   │       │   ├── JacksonConfig.java
   │   │   │       │   ├── AsyncConfig.java
   │   │   │       │   └── Resilience4jConfig.java
   │   │   │       ├── exception/
   │   │   │       │   ├── GlobalExceptionHandler.java
   │   │   │       │   ├── BusinessException.java
   │   │   │       │   ├── ResourceNotFoundException.java
   │   │   │       │   ├── InsufficientBalanceException.java
   │   │   │       │   ├── UnauthorizedAccessException.java
   │   │   │       │   └── ExternalServiceException.java
   │   │   │       ├── audit/
   │   │   │       │   ├── AuditableEntity.java
   │   │   │       │   ├── AuditLog.java
   │   │   │       │   └── AuditLogRepository.java
   │   │   │       ├── events/
   │   │   │       │   ├── DomainEvent.java
   │   │   │       │   ├── WalletCreatedEvent.java
   │   │   │       │   ├── TransactionCompletedEvent.java
   │   │   │       │   └── EventPublisher.java
   │   │   │       ├── correlation/
   │   │   │       │   ├── CorrelationIdFilter.java
   │   │   │       │   └── CorrelationIdHolder.java
   │   │   │       └── utils/
   │   │   │           ├── DateTimeUtils.java
   │   │   │           └── CurrencyConverter.java
   │   │   │
   │   │   └── resources/
   │   │       ├── application.yml
   │   │       ├── application-dev.yml
   │   │       ├── application-stage.yml
   │   │       ├── application-prod.yml
   │   │       └── db/migration/
   │   │           ├── V1__init_user_schema.sql
   │   │           ├── V2__init_wallet_schema.sql
   │   │           ├── V3__init_investment_schema.sql
   │   │           └── V4__init_remittance_schema.sql
   │   │
   │   └── test/
   │       └── java/com/fintech/platform/
   │           ├── user/
   │           ├── wallet/
   │           ├── investment/
   │           ├── remittance/
   │           └── shared/
   │
   ├── docker-compose.yml
   ├── Dockerfile
   ├── pom.xml
   └── README.md
2. Core Entities
   User Entity
   javaCopypackage com.fintech.platform.user.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users", schema = "user_schema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false, unique = true)
    private String keycloakId;
    
    private String firstName;
    private String lastName;
    
    @Column(nullable = false)
    private String country;
    
    private String ssn; // encrypted, for US users
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KycStatus kycStatus;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    private LocalDateTime kycCompletedAt;
}

public enum KycStatus {
NOT_STARTED,
PENDING,
APPROVED,
REJECTED
}
Wallet Entity
javaCopypackage com.fintech.platform.wallet.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "wallets", schema = "wallet_schema",
indexes = @Index(name = "idx_wallet_user", columnList = "userId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false, unique = true)
    private String tatumAccountId;
    
    @Column(nullable = false)
    private String currency = "USDC";
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @Version
    private Long version; // for optimistic locking
}
WalletTransaction Entity
javaCopypackage com.fintech.platform.wallet.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_transactions", schema = "wallet_schema",
indexes = {
@Index(name = "idx_transaction_wallet", columnList = "walletId"),
@Index(name = "idx_transaction_status", columnList = "status"),
@Index(name = "idx_transaction_created", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTransaction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String walletId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal amount;
    
    @Column(precision = 19, scale = 6)
    private BigDecimal fee = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private String currency = "USDC";
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;
    
    private String txHash; // on-chain transaction hash
    
    private String toWalletId; // for internal transfers
    private String toAddress; // for external transfers
    
    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON metadata
    
    private LocalDateTime completedAt;
    private String failureReason;
}

public enum TransactionType {
DEPOSIT,
WITHDRAWAL,
INTERNAL_TRANSFER_OUT,
INTERNAL_TRANSFER_IN,
INVESTMENT_FUNDING,
REMITTANCE
}

public enum TransactionStatus {
PENDING,
PROCESSING,
COMPLETED,
FAILED,
CANCELLED
}
InvestmentAccount Entity
javaCopypackage com.fintech.platform.investment.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "investment_accounts", schema = "investment_schema",
indexes = @Index(name = "idx_investment_user", columnList = "userId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentAccount extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, unique = true)
    private String userId;
    
    @Column(nullable = false, unique = true)
    private String alpacaAccountId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;
    
    private LocalDateTime approvedAt;
    private LocalDateTime closedAt;
}

public enum AccountStatus {
PENDING,
ACTIVE,
SUSPENDED,
CLOSED
}
Position Entity
javaCopypackage com.fintech.platform.investment.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "positions", schema = "investment_schema",
uniqueConstraints = @UniqueConstraint(
name = "uk_position_account_symbol",
columnNames = {"investmentAccountId", "symbol"}
))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Position extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String investmentAccountId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal quantity;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal averagePrice;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal currentPrice;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal marketValue;
    
    private LocalDateTime lastSyncedAt;
}
TradeOrder Entity
javaCopypackage com.fintech.platform.investment.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade_orders", schema = "investment_schema",
indexes = {
@Index(name = "idx_order_account", columnList = "investmentAccountId"),
@Index(name = "idx_order_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeOrder extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String investmentAccountId;
    
    @Column(nullable = false)
    private String alpacaOrderId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderSide side;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType type;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal quantity;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal limitPrice;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal filledPrice;
    
    @Column(precision = 19, scale = 6)
    private BigDecimal filledQuantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    
    private LocalDateTime submittedAt;
    private LocalDateTime filledAt;
    private String failureReason;
}

public enum OrderSide {
BUY, SELL
}

public enum OrderType {
MARKET, LIMIT
}

public enum OrderStatus {
PENDING,
SUBMITTED,
PARTIALLY_FILLED,
FILLED,
CANCELLED,
REJECTED,
EXPIRED
}
Remittance Entity
javaCopypackage com.fintech.platform.remittance.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "remittances", schema = "remittance_schema",
indexes = {
@Index(name = "idx_remittance_user", columnList = "userId"),
@Index(name = "idx_remittance_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Remittance extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false)
    private String beneficiaryId;
    
    @Column(nullable = false)
    private String felixTransactionId;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal sourceAmount;
    
    @Column(nullable = false)
    private String sourceCurrency;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal destinationAmount;
    
    @Column(nullable = false)
    private String destinationCurrency;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal exchangeRate;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal fee;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RemittanceStatus status;
    
    @Column(columnDefinition = "TEXT")
    private String statusDetails;
    
    private LocalDateTime completedAt;
    private String failureReason;
}

public enum RemittanceStatus {
CREATED,
STARTED,
IN_PROGRESS,
COMPLETED,
FAILED,
CANCELLED
}
Beneficiary Entity
javaCopypackage com.fintech.platform.remittance.domain;

import com.fintech.platform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "beneficiaries", schema = "remittance_schema",
indexes = @Index(name = "idx_beneficiary_user", columnList = "userId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Beneficiary extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String userId;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(nullable = false)
    private String country;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayoutMethod payoutMethod;
    
    @Column(columnDefinition = "TEXT")
    private String accountDetails; // JSON: bank account, mobile wallet, etc.
    
    @Column(nullable = false)
    private Boolean active = true;
}

public enum PayoutMethod {
BANK_ACCOUNT,
MOBILE_WALLET,
CASH_PICKUP
}
3. Modular Monolith Architecture
   Overview
   The system is designed as a modular monolith with clear bounded contexts:

User Module: User management, KYC status
Wallet Module: USDC wallet with Tatum integration
Investment Module: Alpaca brokerage integration
Remittance Module: Felix Pago remittance integration
Shared Module: Cross-cutting concerns (security, config, exceptions, audit)

Each module is self-contained with its own:

Domain entities and repositories
CQRS command/query handlers
DTOs (request/response)
REST controllers
External integration clients (if applicable)

Module Responsibilities
User Module

User registration and profile management
KYC status tracking
User lookup by Keycloak ID
Foundation for all other modules (userId foreign key)

Wallet Module

Create USDC wallet via Tatum on user registration
Maintain internal ledger of balances
Process internal P2P transfers
Handle external transfers (deposit/withdrawal)
Reconcile on-chain activity via Tatum webhooks
Transaction history and auditing

Investment Module

Create Alpaca brokerage accounts for KYC-approved US users
Fund account from wallet balance (USDC → USD conversion)
Place market/limit orders for stocks and ETFs
Sync positions and account data from Alpaca
Store local representation of trades and positions

Remittance Module

Manage beneficiaries (recipients in LATAM)
Send remittances via Felix Pago
Track remittance lifecycle (CREATED → COMPLETED/FAILED)
Process Felix Pago webhooks for status updates
Display remittance history

4. CQRS Implementation
   Command Pattern
   Commands represent write operations (create, update, delete). Each command:

Is a POJO with validation annotations
Has a dedicated handler class
Performs business logic validation
Interacts with repositories and external APIs
Publishes domain events
Returns a result or throws business exceptions

Query Pattern
Queries represent read operations (get, list, search). Each query:

Is a POJO with filter/pagination parameters
Has a dedicated handler class
Performs read-only operations
Uses optimized queries (projections, DTOs)
Does not modify state

Example: Wallet Transfer Command
Command:
javaCopypackage com.fintech.platform.wallet.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferUSDCCommand {

    @NotNull(message = "User ID is required")
    private String userId;
    
    @NotNull(message = "Wallet ID is required")
    private String walletId;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
    
    @NotNull(message = "Destination address is required")
    private String toAddress;
    
    private String memo;
}
Command Handler:
javaCopypackage com.fintech.platform.wallet.commands;

import com.fintech.platform.shared.exception.InsufficientBalanceException;
import com.fintech.platform.shared.exception.ResourceNotFoundException;
import com.fintech.platform.wallet.domain.*;
import com.fintech.platform.wallet.integration.TatumClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransferUSDCCommandHandler {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final TatumClient tatumClient;
    
    @Transactional
    public String handle(TransferUSDCCommand command) {
        log.info("Processing USDC transfer for wallet: {}", command.getWalletId());
        
        // 1. Validate wallet ownership and balance
        Wallet wallet = walletRepository.findById(command.getWalletId())
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        
        if (!wallet.getUserId().equals(command.getUserId())) {
            throw new UnauthorizedAccessException("Wallet does not belong to user");
        }
        
        if (wallet.getBalance().compareTo(command.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient wallet balance");
        }
        
        // 2. Create pending transaction
        WalletTransaction transaction = WalletTransaction.builder()
            .walletId(wallet.getId())
            .type(TransactionType.WITHDRAWAL)
            .amount(command.getAmount())
            .currency("USDC")
            .status(TransactionStatus.PENDING)
            .toAddress(command.getToAddress())
            .metadata(buildMetadata(command))
            .build();
        
        transaction = transactionRepository.save(transaction);
        
        // 3. Deduct balance (optimistic locking)
        wallet.setBalance(wallet.getBalance().subtract(command.getAmount()));
        walletRepository.save(wallet);
        
        // 4. Submit to Tatum
        try {
            String txHash = tatumClient.transferUSDC(
                wallet.getTatumAccountId(),
                command.getToAddress(),
                command.getAmount()
            );
            
            transaction.setTxHash(txHash);
            transaction.setStatus(TransactionStatus.PROCESSING);
            transactionRepository.save(transaction);
            
            log.info("USDC transfer submitted successfully: {}", txHash);
            return transaction.getId();
            
        } catch (Exception e) {
            log.error("Failed to submit USDC transfer", e);
            
            // Rollback balance
            wallet.setBalance(wallet.getBalance().add(command.getAmount()));
            walletRepository.save(wallet);
            
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            transactionRepository.save(transaction);
            
            throw new ExternalServiceException("Failed to process transfer", e);
        }
    }
    
    private String buildMetadata(TransferUSDCCommand command) {
        // Build JSON metadata
        return String.format("{\"memo\":\"%s\"}", command.getMemo());
    }
}
Example: Get Wallet Balance Query
Query:
javaCopypackage com.fintech.platform.wallet.queries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetWalletBalanceQuery {
private String userId;
private String walletId;
}
Query Handler:
javaCopypackage com.fintech.platform.wallet.queries;

import com.fintech.platform.shared.exception.ResourceNotFoundException;
import com.fintech.platform.shared.exception.UnauthorizedAccessException;
import com.fintech.platform.wallet.domain.Wallet;
import com.fintech.platform.wallet.domain.WalletRepository;
import com.fintech.platform.wallet.dtos.WalletResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetWalletBalanceQueryHandler {

    private final WalletRepository walletRepository;
    
    @Transactional(readOnly = true)
    public WalletResponseDto handle(GetWalletBalanceQuery query) {
        log.debug("Fetching wallet balance for user: {}", query.getUserId());
        
        Wallet wallet = walletRepository.findById(query.getWalletId())
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        
        if (!wallet.getUserId().equals(query.getUserId())) {
            throw new UnauthorizedAccessException("Wallet does not belong to user");
        }
        
        return WalletResponseDto.builder()
            .id(wallet.getId())
            .userId(wallet.getUserId())
            .currency(wallet.getCurrency())
            .balance(wallet.getBalance())
            .active(wallet.getActive())
            .createdAt(wallet.getCreatedAt())
            .build();
    }
}
5. API Design
   Wallet API
   javaCopypackage com.fintech.platform.wallet.api;

import com.fintech.platform.wallet.commands.*;
import com.fintech.platform.wallet.queries.*;
import com.fintech.platform.wallet.dtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "USDC Wallet Management")
@SecurityRequirement(name = "bearerAuth")
public class WalletController {

    private final CreateWalletCommandHandler createWalletCommandHandler;
    private final TransferUSDCCommandHandler transferUSDCCommandHandler;
    private final InternalTransferCommandHandler internalTransferCommandHandler;
    private final GetWalletBalanceQueryHandler getWalletBalanceQueryHandler;
    private final GetTransactionHistoryQueryHandler getTransactionHistoryQueryHandler;
    
    @GetMapping("/balance")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get wallet balance")
    public ResponseEntity<WalletResponseDto> getBalance(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam String walletId) {
        
        String userId = jwt.getSubject();
        
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
            .userId(userId)
            .walletId(walletId)
            .build();
        
        WalletResponseDto response = getWalletBalanceQueryHandler.handle(query);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Transfer USDC to external address")
    public ResponseEntity<TransferResponseDto> transfer(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TransferRequestDto request) {
        
        String userId = jwt.getSubject();
        
        TransferUSDCCommand command = TransferUSDCCommand.builder()
            .userId(userId)
            .walletId(request.getWalletId())
            .amount(request.getAmount())
            .toAddress(request.getToAddress())
            .memo(request.getMemo())
            .build();
        
        String transactionId = transferUSDCCommandHandler.handle(command);
        
        return ResponseEntity.ok(TransferResponseDto.builder()
            .transactionId(transactionId)
            .status("PROCESSING")
            .build());
    }
    
    @PostMapping("/transfer/internal")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Transfer USDC to another platform user")
    public ResponseEntity<TransferResponseDto> internalTransfer(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody InternalTransferRequestDto request) {
        
        String userId = jwt.getSubject();
        
        InternalTransferCommand command = InternalTransferCommand.builder()
            .fromUserId(userId)
            .fromWalletId(request.getFromWalletId())
            .toUserId(request.getToUserId())
            .amount(request.getAmount())
            .memo(request.getMemo())
            .build();
        
        String transactionId = internalTransferCommandHandler.handle(command);
        
        return ResponseEntity.ok(TransferResponseDto.builder()
            .transactionId(transactionId)
            .status("COMPLETED")
            .build());
    }
    
    @GetMapping("/transactions")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transaction history")
    public ResponseEntity<TransactionHistoryResponseDto> getTransactions(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam String walletId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        String userId = jwt.getSubject();
        
        GetTransactionHistoryQuery query = GetTransactionHistoryQuery.builder()
            .userId(userId)
            .walletId(walletId)
            .page(page)
            .size(size)
            .build();
        
        TransactionHistoryResponseDto response = getTransactionHistoryQueryHandler.handle(query);
        return ResponseEntity.ok(response);
    }
}
Investment API
javaCopypackage com.fintech.platform.investment.api;

import com.fintech.platform.investment.commands.*;
import com.fintech.platform.investment.queries.*;
import com.fintech.platform.investment.dtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/investment")
@RequiredArgsConstructor
@Tag(name = "Investment", description = "Investment Account & Trading")
@SecurityRequirement(name = "bearerAuth")
public class InvestmentController {

    private final CreateInvestmentAccountCommandHandler createAccountHandler;
    private final FundAccountCommandHandler fundAccountHandler;
    private final PlaceOrderCommandHandler placeOrderHandler;
    private final GetAccountQueryHandler getAccountHandler;
    private final GetPositionsQueryHandler getPositionsHandler;
    private final GetOrdersQueryHandler getOrdersHandler;
    
    @PostMapping("/account")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create investment account (KYC required)")
    public ResponseEntity<InvestmentAccountResponseDto> createAccount(
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getSubject();
        
        CreateInvestmentAccountCommand command = CreateInvestmentAccountCommand.builder()
            .userId(userId)
            .build();
        
        String accountId = createAccountHandler.handle(command);
        
        return ResponseEntity.ok(InvestmentAccountResponseDto.builder()
            .id(accountId)
            .status("PENDING")
            .build());
    }
    
    @GetMapping("/account")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get investment account details")
    public ResponseEntity<InvestmentAccountResponseDto> getAccount(
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getSubject();
        
        GetAccountQuery query = GetAccountQuery.builder()
            .userId(userId)
            .build();
        
        InvestmentAccountResponseDto response = getAccountHandler.handle(query);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/fund")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Fund investment account from wallet")
    public ResponseEntity<FundAccountResponseDto> fundAccount(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody FundAccountRequestDto request) {
        
        String userId = jwt.getSubject();
        
        FundAccountCommand command = FundAccountCommand.builder()
            .userId(userId)
            .walletId(request.getWalletId())
            .amount(request.getAmount())
            .build();
        
        String transferId = fundAccountHandler.handle(command);
        
        return ResponseEntity.ok(FundAccountResponseDto.builder()
            .transferId(transferId)
            .status("PROCESSING")
            .build());
    }
    
    @PostMapping("/orders")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Place a trade order")
    public ResponseEntity<OrderResponseDto> placeOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PlaceOrderRequestDto request) {
        
        String userId = jwt.getSubject();
        
        PlaceOrderCommand command = PlaceOrderCommand.builder()
            .userId(userId)
            .symbol(request.getSymbol())
            .side(request.getSide())
            .type(request.getType())
            .quantity(request.getQuantity())
            .limitPrice(request.getLimitPrice())
            .build();
        
        String orderId = placeOrderHandler.handle(command);
        
        return ResponseEntity.ok(OrderResponseDto.builder()
            .id(orderId)
            .status("SUBMITTED")
            .build());
    }
    
    @GetMapping("/orders")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get order history")
    public ResponseEntity<OrderHistoryResponseDto> getOrders(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        String userId = jwt.getSubject();
        
        GetOrdersQuery query = GetOrdersQuery.builder()
            .userId(userId)
            .status(status)
            .page(page)
            .size(size)
            .build();
        
        OrderHistoryResponseDto response = getOrdersHandler.handle(query);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/positions")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get current positions")
    public ResponseEntity<PositionsResponseDto> getPositions(
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getSubject();
        
        GetPositionsQuery query = GetPositionsQuery.builder()
            .userId(userId)
            .build();
        
        PositionsResponseDto response = getPositionsHandler.handle(query);
        return ResponseEntity.ok(response);
    }
}
Remittance API
javaCopypackage com.fintech.platform.remittance.api;

import com.fintech.platform.remittance.commands.*;
import com.fintech.platform.remittance.queries.*;
import com.fintech.platform.remittance.dtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/remittance")
@RequiredArgsConstructor
@Tag(name = "Remittance", description = "Money Remittance to LATAM")
@SecurityRequirement(name = "bearerAuth")
public class RemittanceController {

    private final CreateBeneficiaryCommandHandler createBeneficiaryHandler;
    private final SendRemittanceCommandHandler sendRemittanceHandler;
    private final GetRemittanceQueryHandler getRemittanceHandler;
    private final GetRemittanceHistoryQueryHandler getRemittanceHistoryHandler;
    private final GetBeneficiariesQueryHandler getBeneficiariesHandler;
    
    @PostMapping("/beneficiaries")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create a beneficiary")
    public ResponseEntity<BeneficiaryResponseDto> createBeneficiary(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateBeneficiaryRequestDto request) {
        
        String userId = jwt.getSubject();
        
        CreateBeneficiaryCommand command = CreateBeneficiaryCommand.builder()
            .userId(userId)
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .country(request.getCountry())
            .payoutMethod(request.getPayoutMethod())
            .accountDetails(request.getAccountDetails())
            .build();
        
        String beneficiaryId = createBeneficiaryHandler.handle(command);
        
        return ResponseEntity.ok(BeneficiaryResponseDto.builder()
            .id(beneficiaryId)
            .build());
    }
    
    @GetMapping("/beneficiaries")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get all beneficiaries")
    public ResponseEntity<BeneficiariesResponseDto> getBeneficiaries(
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getSubject();
        
        GetBeneficiariesQuery query = GetBeneficiariesQuery.builder()
            .userId(userId)
            .build();
        
        BeneficiariesResponseDto response = getBeneficiariesHandler.handle(query);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/send")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Send remittance to beneficiary")
    public ResponseEntity<RemittanceResponseDto> sendRemittance(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SendRemittanceRequestDto request) {
        
        String userId = jwt.getSubject();
        
        SendRemittanceCommand command = SendRemittanceCommand.builder()
            .userId(userId)
            .beneficiaryId(request.getBeneficiaryId())
            .sourceAmount(request.getAmount())
            .sourceCurrency(request.getCurrency())
            .build();
        
        String remittanceId = sendRemittanceHandler.handle(command);
        
        return ResponseEntity.ok(RemittanceResponseDto.builder()
            .id(remittanceId)
            .status("CREATED")
            .build());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get remittance details")
    public ResponseEntity<RemittanceResponseDto> getRemittance(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id) {
        
        String userId = jwt.getSubject();
        
        GetRemittanceQuery query = GetRemittanceQuery.builder()
            .userId(userId)
            .remittanceId(id)
            .build();
        
        RemittanceResponseDto response = getRemittanceHandler.handle(query);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/history")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get remittance history")
    public ResponseEntity<RemittanceHistoryResponseDto> getHistory(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        String userId = jwt.getSubject();
        
        GetRemittanceHistoryQuery query = GetRemittanceHistoryQuery.builder()
            .userId(userId)
            .page(page)
            .size(size)
            .build();
        
        RemittanceHistoryResponseDto response = getRemittanceHistoryHandler.handle(query);
        return ResponseEntity.ok(response);
    }
}
6. Database Schema (Flyway Migrations)
   V1__init_user_schema.sql
   sqlCopyCREATE SCHEMA IF NOT EXISTS user_schema;

CREATE TABLE user_schema.users (
id UUID PRIMARY KEY,
email VARCHAR(255) NOT NULL UNIQUE,
keycloak_id VARCHAR(255) NOT NULL UNIQUE,
first_name VARCHAR(100),
last_name VARCHAR(100),
country VARCHAR(2) NOT NULL,
ssn VARCHAR(255), -- encrypted
kyc_status VARCHAR(20) NOT NULL,
active BOOLEAN NOT NULL DEFAULT true,
kyc_completed_at TIMESTAMP,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255)
);

CREATE INDEX idx_users_email ON user_schema.users(email);
CREATE INDEX idx_users_keycloak_id ON user_schema.users(keycloak_id);
CREATE INDEX idx_users_country ON user_schema.users(country);
V2__init_wallet_schema.sql
sqlCopyCREATE SCHEMA IF NOT EXISTS wallet_schema;

CREATE TABLE wallet_schema.wallets (
id UUID PRIMARY KEY,
user_id UUID NOT NULL,
tatum_account_id VARCHAR(255) NOT NULL UNIQUE,
currency VARCHAR(10) NOT NULL DEFAULT 'USDC',
balance DECIMAL(19,6) NOT NULL DEFAULT 0,
active BOOLEAN NOT NULL DEFAULT true,
version BIGINT NOT NULL DEFAULT 0,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_wallet_user ON wallet_schema.wallets(user_id);

CREATE TABLE wallet_schema.wallet_transactions (
id UUID PRIMARY KEY,
wallet_id UUID NOT NULL,
type VARCHAR(30) NOT NULL,
amount DECIMAL(19,6) NOT NULL,
fee DECIMAL(19,6) DEFAULT 0,
currency VARCHAR(10) NOT NULL DEFAULT 'USDC',
status VARCHAR(20) NOT NULL,
tx_hash VARCHAR(255),
to_wallet_id UUID,
to_address VARCHAR(255),
metadata TEXT,
completed_at TIMESTAMP,
failure_reason TEXT,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_transaction_wallet FOREIGN KEY (wallet_id) REFERENCES wallet_schema.wallets(id)
);

CREATE INDEX idx_transaction_wallet ON wallet_schema.wallet_transactions(wallet_id);
CREATE INDEX idx_transaction_status ON wallet_schema.wallet_transactions(status);
CREATE INDEX idx_transaction_created ON wallet_schema.wallet_transactions(created_at DESC);
CREATE INDEX idx_transaction_type ON wallet_schema.wallet_transactions(type);
V3__init_investment_schema.sql
sqlCopyCREATE SCHEMA IF NOT EXISTS investment_schema;

CREATE TABLE investment_schema.investment_accounts (
id UUID PRIMARY KEY,
user_id UUID NOT NULL UNIQUE,
alpaca_account_id VARCHAR(255) NOT NULL UNIQUE,
status VARCHAR(20) NOT NULL,
approved_at TIMESTAMP,
closed_at TIMESTAMP,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_investment_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_investment_user ON investment_schema.investment_accounts(user_id);

CREATE TABLE investment_schema.positions (
id UUID PRIMARY KEY,
investment_account_id UUID NOT NULL,
symbol VARCHAR(10) NOT NULL,
quantity DECIMAL(19,6) NOT NULL,
average_price DECIMAL(19,2) NOT NULL,
current_price DECIMAL(19,2),
market_value DECIMAL(19,2),
last_synced_at TIMESTAMP,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_position_account FOREIGN KEY (investment_account_id)
REFERENCES investment_schema.investment_accounts(id),
CONSTRAINT uk_position_account_symbol UNIQUE (investment_account_id, symbol)
);

CREATE INDEX idx_position_account ON investment_schema.positions(investment_account_id);

CREATE TABLE investment_schema.trade_orders (
id UUID PRIMARY KEY,
investment_account_id UUID NOT NULL,
alpaca_order_id VARCHAR(255) NOT NULL,
symbol VARCHAR(10) NOT NULL,
side VARCHAR(10) NOT NULL,
type VARCHAR(10) NOT NULL,
quantity DECIMAL(19,6) NOT NULL,
limit_price DECIMAL(19,2),
filled_price DECIMAL(19,2),
filled_quantity DECIMAL(19,6),
status VARCHAR(20) NOT NULL,
submitted_at TIMESTAMP,
filled_at TIMESTAMP,
failure_reason TEXT,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_order_account FOREIGN KEY (investment_account_id)
REFERENCES investment_schema.investment_accounts(id)
);

CREATE INDEX idx_order_account ON investment_schema.trade_orders(investment_account_id);
CREATE INDEX idx_order_status ON investment_schema.trade_orders(status);
CREATE INDEX idx_order_created ON investment_schema.trade_orders(created_at DESC);
V4__init_remittance_schema.sql
sqlCopyCREATE SCHEMA IF NOT EXISTS remittance_schema;

CREATE TABLE remittance_schema.beneficiaries (
id UUID PRIMARY KEY,
user_id UUID NOT NULL,
first_name VARCHAR(100) NOT NULL,
last_name VARCHAR(100) NOT NULL,
country VARCHAR(2) NOT NULL,
payout_method VARCHAR(20) NOT NULL,
account_details TEXT NOT NULL, -- JSON
active BOOLEAN NOT NULL DEFAULT true,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_beneficiary_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_beneficiary_user ON remittance_schema.beneficiaries(user_id);

CREATE TABLE remittance_schema.remittances (
id UUID PRIMARY KEY,
user_id UUID NOT NULL,
beneficiary_id UUID NOT NULL,
felix_transaction_id VARCHAR(255) NOT NULL,
source_amount DECIMAL(19,2) NOT NULL,
source_currency VARCHAR(10) NOT NULL,
destination_amount DECIMAL(19,2) NOT NULL,
destination_currency VARCHAR(10) NOT NULL,
exchange_rate DECIMAL(19,6) NOT NULL,
fee DECIMAL(19,2) NOT NULL,
status VARCHAR(20) NOT NULL,
status_details TEXT,
completed_at TIMESTAMP,
failure_reason TEXT,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
created_by VARCHAR(255),
updated_by VARCHAR(255),
CONSTRAINT fk_remittance_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id),
CONSTRAINT fk_remittance_beneficiary FOREIGN KEY (beneficiary_id)
REFERENCES remittance_schema.beneficiaries(id)
);

CREATE INDEX idx_remittance_user ON remittance_schema.remittances(user_id);
CREATE INDEX idx_remittance_status ON remittance_schema.remittances(status);
CREATE INDEX idx_remittance_created ON remittance_schema.remittances(created_at DESC);
V5__init_audit_schema.sql
sqlCopyCREATE SCHEMA IF NOT EXISTS audit_schema;

CREATE TABLE audit_schema.audit_logs (
id UUID PRIMARY KEY,
entity_type VARCHAR(100) NOT NULL,
entity_id VARCHAR(255) NOT NULL,
action VARCHAR(50) NOT NULL,
user_id VARCHAR(255),
changes TEXT, -- JSON
ip_address VARCHAR(45),
user_agent TEXT,
correlation_id VARCHAR(255),
created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_entity ON audit_schema.audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_user ON audit_schema.audit_logs(user_id);
CREATE INDEX idx_audit_created ON audit_schema.audit_logs(created_at DESC);
7. Security Layer (Keycloak Integration)
   SecurityConfig
   javaCopypackage com.fintech.platform.shared.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final KeycloakJwtAuthenticationConverter keycloakJwtAuthenticationConverter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                
                // Webhook endpoints (should use API key or signature validation)
                .requestMatchers(HttpMethod.POST, "/api/v1/webhook/**").permitAll()
                
                // Admin endpoints
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(keycloakJwtAuthenticationConverter)
                )
            );
        
        return http.build();
    }
}
KeycloakJwtAuthenticationConverter
javaCopypackage com.fintech.platform.shared.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class KeycloakJwtAuthenticationConverter
implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        return new JwtAuthenticationToken(jwt, authorities);
    }
    
    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        // Extract roles from Keycloak token
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        
        if (realmAccess == null) {
            return List.of();
        }
        
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) realmAccess.get("roles");
        
        if (roles == null) {
            return List.of();
        }
        
        return roles.stream()
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
            .collect(Collectors.toList());
    }
}
ResourceOwnershipValidator
javaCopypackage com.fintech.platform.shared.security;

import com.fintech.platform.shared.exception.UnauthorizedAccessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ResourceOwnershipValidator {

    public void validateOwnership(String authenticatedUserId, String resourceUserId, String resourceType) {
        if (!authenticatedUserId.equals(resourceUserId)) {
            log.warn("Unauthorized access attempt: user {} tried to access {} belonging to user {}", 
                authenticatedUserId, resourceType, resourceUserId);
            throw new UnauthorizedAccessException(
                String.format("You do not have permission to access this %s", resourceType)
            );
        }
    }
}
application.yml (Security Configuration)
yamlCopyspring:
security:
oauth2:
resourceserver:
jwt:
issuer-uri: ${KEYCLOAK_ISSUER_URI:http://keycloak:8080/realms/fintech}
jwk-set-uri: ${KEYCLOAK_JWK_SET_URI:http://keycloak:8080/realms/fintech/protocol/openid-connect/certs}
8. External Integrations
   Tatum Integration
   TatumConfig:
   javaCopypackage com.fintech.platform.wallet.integration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "tatum")
@Data
public class TatumConfig {
private String apiKey;
private String baseUrl;
private String testnet = "false";
}
TatumClient:
javaCopypackage com.fintech.platform.wallet.integration;

import com.fintech.platform.wallet.integration.dtos.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class TatumClient {

    private final WebClient.Builder webClientBuilder;
    private final TatumConfig tatumConfig;
    
    @CircuitBreaker(name = "tatum", fallbackMethod = "createWalletFallback")
    @Retry(name = "tatum")
    public TatumWalletResponse createWallet(String userId) {
        log.info("Creating Tatum wallet for user: {}", userId);
        
        TatumCreateWalletRequest request = TatumCreateWalletRequest.builder()
            .currency("USDC")
            .xpub(false) // custodial wallet
            .build();
        
        return webClientBuilder.build()
            .post()
            .uri(tatumConfig.getBaseUrl() + "/v3/ledger/account")
            .header("x-api-key", tatumConfig.getApiKey())
            .bodyValue(request)
            .retrieve()
            .bodyToMono(TatumWalletResponse.class)
            .block();
    }
    
    @CircuitBreaker(name = "tatum", fallbackMethod = "getBalanceFallback")
    public BigDecimal getBalance(String accountId) {
        log.debug("Fetching Tatum balance for account: {}", accountId);
        
        TatumBalanceResponse response = webClientBuilder.build()
            .get()
            .uri(tatumConfig.getBaseUrl() + "/v3/ledger/account/" + accountId + "/balance")
            .header("x-api-key", tatumConfig.getApiKey())
            .retrieve()
            .bodyToMono(TatumBalanceResponse.class)
            .block();
        
        return response != null ? response.getAvailableBalance() : BigDecimal.ZERO;
    }
    
    @CircuitBreaker(name = "tatum", fallbackMethod = "transferUSDCFallback")
    public String transferUSDC(String fromAccountId, String toAddress, BigDecimal amount) {
        log.info("Transferring {} USDC from {} to {}", amount, fromAccountId, toAddress);
        
        TatumTransferRequest request = TatumTransferRequest.builder()
            .senderAccountId(fromAccountId)
            .address(toAddress)
            .amount(amount.toString())
            .build();
        
        TatumTransferResponse response = webClientBuilder.build()
            .post()
            .uri(tatumConfig.getBaseUrl() + "/v3/offchain/ethereum/transfer")
            .header("x-api-key", tatumConfig.getApiKey())
            .bodyValue(request)
            .retrieve()
            .bodyToMono(TatumTransferResponse.class)
            .block();
        
        return response != null ? response.getTxId() : null;
    }
    
    // Fallback methods
    private TatumWalletResponse createWalletFallback(String userId, Exception e) {
        log.error("Tatum service unavailable for wallet creation", e);
        throw new ExternalServiceException("Tatum service temporarily unavailable");
    }
    
    private BigDecimal getBalanceFallback(String accountId, Exception e) {
        log.error("Tatum service unavailable for balance fetch", e);
        return null; // Return cached balance from database
    }
    
    private String transferUSDCFallback(String fromAccountId, String toAddress, 
                                        BigDecimal amount, Exception e) {
        log.error("Tatum service unavailable for transfer", e);
        throw new ExternalServiceException("Tatum service temporarily unavailable");
    }
}
Alpaca Integration
AlpacaConfig:
javaCopypackage com.fintech.platform.investment.integration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "alpaca")
@Data
public class AlpacaConfig {
private String apiKey;
private String apiSecret;
private String baseUrl;
private Boolean paper = true; // sandbox mode
}
AlpacaClient:
javaCopypackage com.fintech.platform.investment.integration;

import com.fintech.platform.investment.integration.dtos.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlpacaClient {

    private final WebClient.Builder webClientBuilder;
    private final AlpacaConfig alpacaConfig;
    
    @CircuitBreaker(name = "alpaca")
    public AlpacaAccountResponse createAccount(AlpacaCreateAccountRequest request) {
        log.info("Creating Alpaca account for user");
        
        return webClientBuilder.build()
            .post()
            .uri(alpacaConfig.getBaseUrl() + "/v1/accounts")
            .headers(headers -> {
                headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
            })
            .bodyValue(request)
            .retrieve()
            .bodyToMono(AlpacaAccountResponse.class)
            .block();
    }
    
    @CircuitBreaker(name = "alpaca")
    public AlpacaAccountResponse getAccount(String accountId) {
        log.debug("Fetching Alpaca account: {}", accountId);
        
        return webClientBuilder.build()
            .get()
            .uri(alpacaConfig.getBaseUrl() + "/v1/trading/accounts/" + accountId + "/account")
            .headers(headers -> {
                headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
            })
            .retrieve()
            .bodyToMono(AlpacaAccountResponse.class)
            .block();
    }
    
    @CircuitBreaker(name = "alpaca")
    public AlpacaOrderResponse placeOrder(String accountId, AlpacaOrderRequest request) {
        log.info("Placing order for account {}: {} {} {}", 
            accountId, request.getSide(), request.getQty(), request.getSymbol());
        
        return webClientBuilder.build()
            .post()
            .uri(alpacaConfig.getBaseUrl() + "/v1/trading/accounts/" + accountId + "/orders")
            .headers(headers -> {
                headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
            })
            .bodyValue(request)
            .retrieve()
            .bodyToMono(AlpacaOrderResponse.class)
            .block();
    }
}
Felix Pago Integration
FelixPagoConfig:
javaCopypackage com.fintech.platform.remittance.integration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "felix-pago")
@Data
public class FelixPagoConfig {
private String apiKey;
private String baseUrl;
private String webhookSecret;