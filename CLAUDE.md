# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3.5.8 fintech platform built with Java 21, designed as a modular monolith using CQRS pattern. The platform provides:
- User management with KYC functionality 
- USDC wallet management via Tatum integration
- Investment services through Alpaca brokerage
- Money remittance to LATAM via Felix Pago

## Common Development Commands

### Build and Run
```bash
# Build the project
./mvnw clean compile

# Run tests
./mvnw test

# Run the application
./mvnw spring-boot:run

# Package as JAR
./mvnw clean package
```

### Database
- PostgreSQL database with Docker Compose: `docker-compose up postgres`
- Flyway migrations in `src/main/resources/db/migration/`
- Database URL: `jdbc:postgresql://localhost:5432/mydatabase`

### Development Environment
- Java 21 required
- Maven wrapper included (mvnw)
- Docker Compose for PostgreSQL
- Hot reload with Spring Boot DevTools

## Architecture Overview

### Module Structure (Feature-Oriented)
- **user/** - User management, KYC status, Keycloak integration
- **wallet/** - USDC wallet with Tatum blockchain integration
- **investment/** - Alpaca brokerage integration for stock trading
- **remittance/** - Felix Pago integration for LATAM money transfers
- **shared/** - Cross-cutting concerns (security, config, exceptions, audit)

### CQRS Implementation
Each module follows CQRS with clear separation:
- **commands/** - Write operations (create, update, delete)
- **queries/** - Read operations (get, list, search) 
- **handlers/** - Business logic for commands and queries
- **dtos/** - Request/response data transfer objects
- **api/** - REST controllers
- **domain/** - Entities and repositories
- **integration/** - External service clients

### Database Schema
- Multi-schema approach: `user_schema`, `wallet_schema`, `investment_schema`, `remittance_schema`, `audit_schema`
- Flyway migrations for version control
- Optimistic locking on critical entities (Wallet)
- Comprehensive indexing on foreign keys and query patterns

## Security & Authentication

- **Keycloak** JWT token-based authentication
- Method-level security with `@PreAuthorize`
- Resource ownership validation in all handlers
- Role-based access: USER, ADMIN
- Webhook endpoints use API key validation

## External Integrations

- **Tatum** - Blockchain/USDC wallet management
- **Alpaca** - US brokerage for stock trading
- **Felix Pago** - LATAM remittance services  
- **Keycloak** - Identity and access management
- Circuit breaker pattern with Resilience4j
- WebClient for reactive HTTP calls

## Testing Strategy

- `@SpringBootTest` for integration tests
- Test classes mirror main package structure
- Database tests use `@Transactional` rollback
- External service mocking via WireMock patterns

## Key Dependencies

- Spring Boot 3.5.8 (Web, Data JPA, Security, Actuator, Validation)
- PostgreSQL with Flyway migrations
- Lombok for boilerplate reduction
- Docker Compose support for local development
- Micrometer + Prometheus for metrics

## Development Patterns

1. **Entity Design**: All entities extend `AuditableEntity` with created/updated timestamps
2. **Exception Handling**: Custom business exceptions with `@ControllerAdvice` global handling
3. **Validation**: Jakarta validation annotations on commands/DTOs
4. **Transaction Management**: `@Transactional` on command handlers, `readOnly=true` on queries
5. **Logging**: Structured logging with correlation IDs
6. **Configuration**: Environment-specific profiles (`application-{env}.yml`)

## Financial Domain Rules

- All monetary amounts use `BigDecimal` with proper precision
- Balance validation before any debit operations
- Optimistic locking to prevent race conditions
- Audit trail for all financial transactions
- Idempotency keys for external API calls
- Real-time balance reconciliation via webhooks