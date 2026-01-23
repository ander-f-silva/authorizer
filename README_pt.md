# 🏦 Authorizer - Sistema de Autorização de Transações

Sistema de autorização de transações financeiras desenvolvido em **Java 21** seguindo **Clean Architecture** e **Rich Domain Model**.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Arquitetura](#arquitetura)
- [Tecnologias](#tecnologias)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Como Executar](#como-executar)
- [Exemplos de Uso](#exemplos-de-uso)
- [Melhorias Implementadas](#melhorias-implementadas)
- [Padrões de Design](#padrões-de-design)

## 🎯 Sobre o Projeto

Este projeto implementa um sistema de autorização de transações financeiras que:

- ✅ Cria contas com limite disponível
- ✅ Autoriza transações respeitando regras de negócio
- ✅ Valida múltiplas violações simultaneamente
- ✅ Processa operações de forma paralela (opcional)
- ✅ Mantém thread-safety em operações concorrentes

### Regras de Negócio

O sistema valida as seguintes regras ao autorizar uma transação:

1. **Cartão Ativo**: Verifica se o cartão está ativo
2. **Limite Suficiente**: Verifica se há limite disponível
3. **Alta Frequência**: Detecta mais de 2 transações em intervalo de 2 minutos
4. **Transação Duplicada**: Detecta transações idênticas (mesmo merchant e valor) em menos de 2 minutos

## 🏗️ Arquitetura

O projeto segue **Clean Architecture** com separação clara de responsabilidades:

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
│  (Repositories, Persistence)          │
└─────────────────────────────────────────┘
```

### Camadas

- **Domain**: Lógica de negócio pura, entidades ricas, value objects
- **Application**: Casos de uso, handlers, DTOs, mappers
- **Infrastructure**: Implementações técnicas (repositórios, persistência)
- **Presentation**: Interface com usuário, configuração

## 🛠️ Tecnologias

- **Java 21** - Linguagem de programação
- **Maven** - Gerenciamento de dependências e build
- **Gson** - Serialização/deserialização JSON
- **JUnit 5** - Testes unitários
- **Docker** - Execução em container (opcional)

### Recursos Java 21 Utilizados

- ✅ **Records** - Para DTOs e value objects imutáveis
- ✅ **Sealed Classes/Interfaces** - Para hierarquias controladas
- ✅ **Virtual Threads** - Para paralelismo eficiente
- ✅ **Pattern Matching** - Para validações e mapeamentos
- ✅ **java.time** - API moderna para manipulação de datas

## 📁 Estrutura do Projeto

```
src/main/java/br/com/nb/authorizer/
├── domain/                          # Camada de Domínio
│   ├── Account.java                # Entidade rica de conta
│   ├── Transaction.java            # Entidade de transação
│   ├── valueobjects/               # Value Objects
│   │   ├── Money.java
│   │   └── Merchant.java
│   ├── validator/                  # Validadores (Strategy)
│   │   ├── TransactionValidator.java
│   │   ├── CardNotActiveValidator.java
│   │   ├── InsufficientLimitValidator.java
│   │   ├── HighFrequencySmallIntervalValidator.java
│   │   ├── DoubledTransactionValidator.java
│   │   └── TransactionValidationChain.java
│   ├── violation/                  # Violações (Records)
│   │   ├── Violation.java
│   │   ├── CardNotActiveViolation.java
│   │   ├── InsufficientLimitViolation.java
│   │   ├── HighFrequencySmallIntervalViolation.java
│   │   ├── DoubledTransactionViolation.java
│   │   └── AccountAlreadyInitializedViolation.java
│   ├── exception/                  # Exceções de domínio
│   │   ├── DomainException.java
│   │   ├── AccountNotFoundException.java
│   │   └── AccountAlreadyInitializedException.java
│   └── repository/                 # Interfaces de repositório
│       └── AccountRepository.java
├── application/                     # Camada de Aplicação
│   ├── usecase/                    # Casos de uso
│   │   ├── CreateAccountUseCase.java
│   │   └── AuthorizeTransactionUseCase.java
│   ├── handler/                   # Handlers de operações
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
│   ├── schema/                     # Schemas de validação
│   │   ├── OperationSchema.java
│   │   ├── AccountSchema.java
│   │   └── TransactionSchema.java
│   ├── wrapper/                    # Wrappers utilitários
│   │   └── JsonMapper.java
│   ├── OperationType.java
│   └── OperationsExecutor.java
├── infrastructure/                  # Camada de Infraestrutura
│   └── persistence/
│       └── InMemoryAccountRepository.java
├── ApplicationConfig.java          # Configuração e DI
└── ConsoleApp.java                 # Aplicação principal
```

## 🚀 Como Executar

### Pré-requisitos

- **Java 21** ou superior
- **Maven 3.8+** (ou Docker)

### Opção 1: Execução Local

#### Compilar o projeto

```bash
mvn clean compile
```

#### Executar testes

```bash
mvn clean test
```

#### Gerar JAR

```bash
mvn clean package
```

#### Executar aplicação

A aplicação pode ler de **stdin** (recomendado) ou de um arquivo:

**Lendo de stdin (recomendado):**
```bash
# Redirecionando arquivo para stdin
java -jar target/authorizer-1.0-SNAPSHOT.jar < arquivo-operacoes.txt

# Ou usando pipe
cat arquivo-operacoes.txt | java -jar target/authorizer-1.0-SNAPSHOT.jar
```

**Lendo de arquivo (compatibilidade retroativa):**
```bash
java -jar target/authorizer-1.0-SNAPSHOT.jar arquivo-operacoes.txt
```

**Processamento em Tempo Real:**
A aplicação processa cada linha conforme é lida, imprimindo os resultados imediatamente na saída padrão (stdout). Isso permite processamento eficiente de grandes volumes de dados e cenários de processamento em tempo real.

### Opção 2: Execução com Docker

#### Construir imagem Docker

```bash
docker build -t authorizer .
```

#### Executar aplicação com Dockerfile

**Lendo de stdin (recomendado):**
```bash
cat arquivo-operacoes.txt | docker run --rm -i authorizer
```

**Lendo de arquivo:**
```bash
docker run --rm -v $PWD:/data authorizer /data/arquivo-operacoes.txt
```

#### Executar testes com Docker (sem Dockerfile)

```bash
docker run --rm -v $PWD:/app -w /app maven:3.9-eclipse-temurin-21 mvn clean test
```

#### Gerar JAR com Docker (sem Dockerfile)

```bash
docker run --rm -v $PWD:/app -w /app maven:3.9-eclipse-temurin-21 mvn clean package
```

## 📝 Exemplos de Uso

### Formato de Entrada

Crie um arquivo de texto com uma operação por linha (JSON):

**exemplo-operacoes.txt:**
```json
{ "account": { "activeCard": true, "availableLimit": 100 } }
{ "account": { "activeCard": true, "availableLimit": 350 } }
{ "transaction": { "merchant": "Burger King", "amount": 20, "time": "2019-02-13T10:00:00.000Z" } }
{ "transaction": { "merchant": "Habbib's", "amount": 90, "time": "2019-02-13T11:00:00.000Z" } }
```

### Executar

**Lendo de stdin (recomendado):**
```bash
java -jar target/authorizer-1.0-SNAPSHOT.jar < exemplo-operacoes.txt
```

**Ou lendo de arquivo:**
```bash
java -jar target/authorizer-1.0-SNAPSHOT.jar exemplo-operacoes.txt
```

### Formato de Saída

Cada linha de entrada produz uma linha de saída (JSON):

```json
{"account":{"activeCard":true,"availableLimit":100},"violations":[]}
{"account":{"activeCard":true,"availableLimit":100},"violations":["account-already-initialized"]}
{"account":{"activeCard":true,"availableLimit":80},"violations":[]}
{"account":{"activeCard":true,"availableLimit":80},"violations":["insufficient-limit"]}
```

### Tipos de Violações

- `account-already-initialized` - Tentativa de criar conta quando já existe uma
- `card-not-active` - Cartão não está ativo
- `insufficient-limit` - Limite insuficiente para a transação
- `high-frequency-small-interval` - Mais de 2 transações em intervalo de 2 minutos
- `doubled-transaction` - Transação duplicada (mesmo merchant e valor) em menos de 2 minutos

## ✨ Melhorias Implementadas

### Bugs Corrigidos

1. ✅ **Violações Múltiplas**: Agora retorna TODAS as violações encontradas (não apenas a primeira)
2. ✅ **Cálculo de Limite**: Corrigido cálculo incorreto que recalculava todas as transações
3. ✅ **Método save()**: Corrigido para retornar o elemento salvo corretamente
4. ✅ **API de Datas**: Migrado de `java.util.Date` para `java.time.Instant`

### Melhorias Arquiteturais

1. ✅ **Clean Architecture**: Separação clara de responsabilidades em camadas
2. ✅ **Rich Domain Model**: Lógica de negócio encapsulada nas entidades
3. ✅ **Imutabilidade**: Value objects e entidades imutáveis onde possível
4. ✅ **Thread-Safety**: Repositório thread-safe usando `AtomicReference`
5. ✅ **Inversão de Dependências**: Domain não depende de outras camadas
6. ✅ **Testabilidade**: Dependências injetadas facilitam testes

### Recursos Modernos

1. ✅ **Java 21**: Migração completa do Java 11
2. ✅ **Records**: Para DTOs e value objects
3. ✅ **Sealed Classes**: Para hierarquias controladas
4. ✅ **Virtual Threads**: Paralelismo eficiente
5. ✅ **Pattern Matching**: Validações mais elegantes

## 🎨 Padrões de Design

O projeto utiliza os seguintes padrões:

1. **Strategy Pattern** - Validadores de transação
2. **Chain of Responsibility** - Cadeia de validações
3. **Factory Pattern** - Criação de handlers
4. **Repository Pattern** - Abstração de persistência
5. **Use Case Pattern** - Casos de uso isolados
6. **Value Object Pattern** - Objetos de valor imutáveis
7. **Dependency Injection** - Injeção via construtores

## 📚 Documentação Adicional

- [Análise e Melhorias](./ANALISE_E_MELHORIAS.md) - Análise detalhada dos problemas encontrados
- [Refatoração Completa](./REFATORACAO_COMPLETA.md) - Documentação técnica da refatoração

## 🧪 Testes

Execute os testes com:

```bash
mvn clean test
```

Os testes cobrem:
- Criação de contas
- Autorização de transações
- Validação de violações
- Cálculo de limites
- Detecção de fraudes

## 📄 Licença

Este projeto foi desenvolvido como teste técnico.

## 👤 Autor

**Anderson Silva**

---

## 🔄 Histórico de Versões

### v2.0.0 (Refatoração Completa)
- Migração para Java 21
- Implementação de Clean Architecture
- Rich Domain Model
- Correção de todos os bugs críticos
- Adição de paralelismo
- Melhorias de arquitetura e design

### v1.0.0 (Versão Original)
- Implementação inicial em Java 11
- Arquitetura em camadas básica
- Funcionalidades principais implementadas
