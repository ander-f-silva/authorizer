# 🏦 Authorizer - Transaction Authorization System

Transaction authorization system developed in **Java 21** following **Clean Architecture** and **Rich Domain Model**.

## 📋 Table of Contents

- [About the Project](#about-the-project)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [How to Run](#how-to-run)
- [Usage Examples](#usage-examples)
- [Implemented Improvements](#implemented-improvements)
- [Design Patterns](#design-patterns)

## 🎯 About the Project

This project implements a financial transaction authorization system that:

- ✅ Creates accounts with available limit
- ✅ Authorizes transactions respecting business rules
- ✅ Validates multiple violations simultaneously
- ✅ Processes operations in parallel (optional)
- ✅ Maintains thread-safety in concurrent operations

### Business Rules

The system validates the following rules when authorizing a transaction:

1. **Active Card**: Checks if the card is active
2. **Sufficient Limit**: Checks if there is available limit
3. **High Frequency**: Detects more than 2 transactions in a 2-minute interval
4. **Doubled Transaction**: Detects identical transactions (same merchant and amount) within 2 minutes

## 🏗️ Architecture

The project follows **Clean Architecture** with clear separation of responsibilities:

```
┌─────────────────────────────────────────┐
│      Presentation Layer                 │
│  (ConsoleApp, ApplicationConfig)       │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│      Application Layer                  │
│  (Use Cases, Handlers, DTOs, Mappers) │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│        Domain Layer                     │
│  (Entities, Value Objects, Validators) │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│    Infrastructure Layer                │
│  (Repositories, Persistence)           │
└─────────────────────────────────────────┘
```

### Layers

- **Domain**: Pure business logic, rich entities, value objects
- **Application**: Use cases, handlers, DTOs, mappers
- **Infrastructure**: Technical implementations (repositories, persistence)
- **Presentation**: User interface, configuration

## 🛠️ Technologies

- **Java 21** - Programming language
- **Maven** - Dependency management and build
- **Gson** - JSON serialization/deserialization
- **JUnit 5** - Unit testing
- **Docker** - Container execution (optional)

### Java 21 Features Used

- ✅ **Records** - For immutable DTOs and value objects
- ✅ **Sealed Classes/Interfaces** - For controlled hierarchies
- ✅ **Virtual Threads** - For efficient parallelism
- ✅ **Pattern Matching** - For validations and mappings
- ✅ **java.time** - Modern API for date manipulation

## 📁 Project Structure

```
src/main/java/br/com/nb/authorizer/
├── domain/                          # Domain Layer
│   ├── Account.java                # Rich account entity
│   ├── Transaction.java            # Transaction entity
│   ├── valueobjects/               # Value Objects
│   │   ├── Money.java
│   │   └── Merchant.java
│   ├── validator/                  # Validators (Strategy)
│   │   ├── TransactionValidator.java
│   │   ├── CardNotActiveValidator.java
│   │   ├── InsufficientLimitValidator.java
│   │   ├── HighFrequencySmallIntervalValidator.java
│   │   ├── DoubledTransactionValidator.java
│   │   └── TransactionValidationChain.java
│   ├── violation/                  # Violations (Records)
│   │   ├── Violation.java
│   │   ├── CardNotActiveViolation.java
│   │   ├── InsufficientLimitViolation.java
│   │   ├── HighFrequencySmallIntervalViolation.java
│   │   ├── DoubledTransactionViolation.java
│   │   └── AccountAlreadyInitializedViolation.java
│   ├── exception/                  # Domain exceptions
│   │   ├── DomainException.java
│   │   ├── AccountNotFoundException.java
│   │   └── AccountAlreadyInitializedException.java
│   └── repository/                 # Repository interfaces
│       └── AccountRepository.java
├── application/                     # Application Layer
│   ├── usecase/                    # Use cases
│   │   ├── CreateAccountUseCase.java
│   │   └── AuthorizeTransactionUseCase.java
│   ├── handler/                   # Operation handlers
│   │   ├── OperationHandler.java
│   │   ├── CreateAccountHandler.java
│   │   ├── AuthorizeTransactionHandler.java
│   │   └── OperationHandlerFactory.java
│   ├── dto/                        # Data Transfer Objects
│   │   ├── CreateAccountRequest.java
│   │   ├── AuthorizeTransactionRequest.java
│   │   └── AccountResponse.java
│   ├── mapper/                     # Mappers DTO ↔ Domain
│   │   └── AccountMapper.java
│   ├── schema/                     # Validation schemas
│   │   ├── OperationSchema.java
│   │   ├── AccountSchema.java
│   │   └── TransactionSchema.java
│   ├── wrapper/                    # Utility wrappers
│   │   └── JsonMapper.java
│   ├── OperationType.java
│   └── OperationsExecutor.java
├── infrastructure/                  # Infrastructure Layer
│   └── persistence/
│       └── InMemoryAccountRepository.java
├── ApplicationConfig.java          # Configuration and DI
└── ConsoleApp.java                 # Main application
```

## 🚀 How to Run

### Prerequisites

- **Java 21** or higher
- **Maven 3.8+** (or Docker)

### Option 1: Local Execution

#### Compile the project

```bash
mvn clean compile
```

#### Run tests

```bash
mvn clean test
```

#### Build JAR

```bash
mvn clean package
```

#### Run application

The application can read from **stdin** (recommended) or from a file:

**Reading from stdin (recommended):**
```bash
# Redirecting file to stdin
java -jar target/authorizer-1.0-SNAPSHOT.jar < operations-file.txt

# Or using pipe
cat operations-file.txt | java -jar target/authorizer-1.0-SNAPSHOT.jar
```

**Reading from file (backward compatibility):**
```bash
java -jar target/authorizer-1.0-SNAPSHOT.jar operations-file.txt
```

**Real-time Processing:**
The application processes each line as it's read, printing results immediately to standard output (stdout). This enables efficient processing of large data volumes and real-time processing scenarios.

### Option 2: Docker Execution

#### Build Docker image

```bash
docker build -t authorizer .
```

#### Run application with Dockerfile

**Reading from stdin (recommended):**
```bash
cat operations-file.txt | docker run --rm -i authorizer
```

**Reading from file:**
```bash
docker run --rm -v $PWD:/data authorizer /data/operations-file.txt
```

#### Run tests with Docker (without Dockerfile)

```bash
docker run --rm -v $PWD:/app -w /app maven:3.9-eclipse-temurin-21 mvn clean test
```

#### Build JAR with Docker (without Dockerfile)

```bash
docker run --rm -v $PWD:/app -w /app maven:3.9-eclipse-temurin-21 mvn clean package
```

## 📝 Usage Examples

### Input Format

Create a text file with one operation per line (JSON):

**example-operations.txt:**
```json
{ "account": { "activeCard": true, "availableLimit": 100 } }
{ "account": { "activeCard": true, "availableLimit": 350 } }
{ "transaction": { "merchant": "Burger King", "amount": 20, "time": "2019-02-13T10:00:00.000Z" } }
{ "transaction": { "merchant": "Habbib's", "amount": 90, "time": "2019-02-13T11:00:00.000Z" } }
```

### Execute

**Reading from stdin (recommended):**
```bash
java -jar target/authorizer-1.0-SNAPSHOT.jar < example-operations.txt
```

**Or reading from file:**
```bash
java -jar target/authorizer-1.0-SNAPSHOT.jar example-operations.txt
```

### Output Format

Each input line produces an output line (JSON):

```json
{"account":{"activeCard":true,"availableLimit":100},"violations":[]}
{"account":{"activeCard":true,"availableLimit":100},"violations":["account-already-initialized"]}
{"account":{"activeCard":true,"availableLimit":80},"violations":[]}
{"account":{"activeCard":true,"availableLimit":80},"violations":["insufficient-limit"]}
```

### Violation Types

- `account-already-initialized` - Attempt to create account when one already exists
- `card-not-active` - Card is not active
- `insufficient-limit` - Insufficient limit for the transaction
- `high-frequency-small-interval` - More than 2 transactions in a 2-minute interval
- `doubled-transaction` - Duplicated transaction (same merchant and amount) within 2 minutes

## ✨ Implemented Improvements

### Bugs Fixed

1. ✅ **Multiple Violations**: Now returns ALL violations found (not just the first one)
2. ✅ **Limit Calculation**: Fixed incorrect calculation that recalculated all transactions
3. ✅ **save() Method**: Fixed to return the saved element correctly
4. ✅ **Date API**: Migrated from `java.util.Date` to `java.time.Instant`

### Architectural Improvements

1. ✅ **Clean Architecture**: Clear separation of responsibilities in layers
2. ✅ **Rich Domain Model**: Business logic encapsulated in entities
3. ✅ **Immutability**: Immutable value objects and entities where possible
4. ✅ **Thread-Safety**: Thread-safe repository using `AtomicReference`
5. ✅ **Dependency Inversion**: Domain does not depend on other layers
6. ✅ **Testability**: Injected dependencies facilitate testing

### Modern Features

1. ✅ **Java 21**: Complete migration from Java 11
2. ✅ **Records**: For DTOs and value objects
3. ✅ **Sealed Classes**: For controlled hierarchies
4. ✅ **Virtual Threads**: Efficient parallelism
5. ✅ **Pattern Matching**: More elegant validations

## 🎨 Design Patterns

The project uses the following patterns:

1. **Strategy Pattern** - Transaction validators
2. **Chain of Responsibility** - Validation chain
3. **Factory Pattern** - Handler creation
4. **Repository Pattern** - Persistence abstraction
5. **Use Case Pattern** - Isolated use cases
6. **Value Object Pattern** - Immutable value objects
7. **Dependency Injection** - Injection via constructors

## 📚 Additional Documentation

- [Analysis and Improvements](./ANALISE_E_MELHORIAS.md) - Detailed analysis of found issues
- [Complete Refactoring](./REFATORACAO_COMPLETA.md) - Technical documentation of the refactoring

## 🧪 Tests

Run tests with:

```bash
mvn clean test
```

Tests cover:
- Account creation
- Transaction authorization
- Violation validation
- Limit calculation
- Fraud detection

## 📄 License

This project was developed as a technical test.

## 👤 Author

**Anderson Silva**

---

## 🔄 Version History

### v2.0.0 (Complete Refactoring)
- Migration to Java 21
- Clean Architecture implementation
- Rich Domain Model
- Fixed all critical bugs
- Added parallelism
- Architectural and design improvements

### v1.0.0 (Original Version)
- Initial implementation in Java 11
- Basic layered architecture
- Main features implemented
