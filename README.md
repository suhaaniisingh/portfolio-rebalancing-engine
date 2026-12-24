# Portfolio Rebalancing Engine with Pre-Trade Compliance

[![CI](https://github.com/suhaaniisingh/portfolio-rebalancing-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/suhaaniisingh/portfolio-rebalancing-engine/actions/workflows/ci.yml)

A Java 17 + Spring Boot 3 backend for a financial advisor. It checks whether a client's portfolio has drifted from its target mix, proposes the trades needed to rebalance it, runs every proposed trade through a pre-trade compliance check, executes only the approved trades, and records every trade in an append-only audit log.

A small React dashboard in [`frontend/`](frontend) shows each client's allocation and a rebalance preview with the compliance result for every trade.

![Dashboard showing a CONSERVATIVE client's allocation with drift highlighted, and a rebalance preview with one approved SELL and one BUY flagged by the suitability rule](screenshots/dashboard.png)

## The workflow

```mermaid
flowchart LR
    A[Client holdings<br/>+ risk profile] --> B[Drift detected<br/>current % vs target %]
    B --> C[RebalancingEngine<br/>proposes BUY / SELL trades]
    C --> D[PreTradeComplianceService<br/>runs every rule on every trade]
    D --> E[APPROVED]
    D --> F[FLAGGED<br/>+ violations]
    E --> G[Executed<br/>holdings updated]
    F --> H[Not executed]
    G --> I[(Audit log<br/>every trade)]
    H --> I
```

1. **Drift detected.** Each client has a risk profile that sets a target asset mix. The app values the portfolio and compares the current % in each asset class with the target.
2. **Trades proposed.** The `RebalancingEngine` proposes the BUY and SELL trades that would bring every class back to its target. It only proposes trades; it doesn't judge them.
3. **Pre-trade compliance check.** The `PreTradeComplianceService` runs every compliance rule against every proposed trade. A trade is **APPROVED** if no rule is violated, otherwise **FLAGGED** with every violation listed in plain English.
4. **Execution.** On request, only the APPROVED trades are applied to the client's holdings, all in one database transaction.
5. **Audit log.** Every trade from an execution, approved or flagged, is written to an append-only audit log that is never updated or deleted.

The two parts are separate components with one job each, and neither knows about the other.

## A simplified model

The target mixes, risk ratings and compliance rules are a **simplified model I designed** to show the architecture. Real wealth management rules are much more complex (suitability questionnaires, account types, tax lots, trade minimums, cash settlement, regulatory limits). Each rule lives in one clearly named place so it's easy to explain and change.

| Risk profile | Equity | Fixed income | Cash | Max product risk rating |
|---|---|---|---|---|
| CONSERVATIVE | 30% | 60% | 10% | 2 |
| BALANCED | 60% | 35% | 5% | 3 |
| GROWTH | 85% | 15% | 0% | 4 |

These live in the [`RiskProfile`](src/main/java/com/portfolio/engine/model/RiskProfile.java) enum.

**Rebalancing rules** ([`RebalancingEngine`](src/main/java/com/portfolio/engine/rebalancing/RebalancingEngine.java)):
- Asset classes within **5 percentage points** of their target are left alone.
- **Overweight** class: sell the excess from that class's holdings, in proportion to their value.
- **Underweight** class: buy the client's lowest-risk holding in that class. If they hold nothing in it, buy the lowest-risk product in that class from the catalogue.
- Quantity = dollar amount ÷ current price, **rounded down** to 4 decimal places (fractional units allowed).

**Compliance rules** ([`compliance`](src/main/java/com/portfolio/engine/compliance) package):
- **`SuitabilityRule`**: a BUY is a violation if the product's risk rating is above the client's max. A SELL is never a violation, because selling lowers exposure.
- **`ConcentrationRule`**: a BUY is a violation if, after the trade, that one product would be more than **40%** of the client's portfolio. The portfolio total is treated as unchanged, because a rebalance moves money between products rather than adding new money. Added as a single new class, with no changes to the compliance service or the engine.

## Tech stack

Java 17 · Spring Boot 3.5 (Web, Data JPA, Validation) · H2 in-memory database · Maven (via the Maven Wrapper) · JUnit 5, Mockito, MockMvc · GitHub Actions

Dashboard: React 19 · TypeScript · Vite · plain CSS (no UI libraries) · Vitest + React Testing Library

## How to run

You need **Java 17+**. Nothing else needs installing, because the Maven Wrapper downloads Maven on first run.

```bash
git clone https://github.com/suhaaniisingh/portfolio-rebalancing-engine.git
cd portfolio-rebalancing-engine

./mvnw spring-boot:run      # starts the API on http://localhost:8080
./mvnw test                 # runs all tests
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

By default the database is in-memory H2, so it's created and seeded fresh on every start. Anyone can clone and run the project with no setup, and every run starts from the same demo data. To browse it, open the **H2 console** at http://localhost:8080/h2-console with JDBC URL `jdbc:h2:mem:portfolio`, user `sa` and an empty password.

### Optional: keep data between restarts

An audit trail that disappears on restart isn't much of an audit trail, so there's an optional `persistent` profile that stores the database in a local file (`./data/`):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=persistent
```

The demo data is loaded only the first time, when the database is empty. After that, executed trades and the audit log survive restarts. Delete the `data/` folder to start fresh. In the H2 console, use JDBC URL `jdbc:h2:file:./data/portfolio`.

All data access goes through Spring Data JPA, so moving to a production database such as PostgreSQL is a configuration change, not a code change.

### Seed data

[`data.sql`](src/main/resources/data.sql) loads 8 fictional products (4 equity, 3 fixed income, 1 cash, risk ratings 1–5) and four demo clients, each showing a different outcome:

| id | Client | Profile | Rebalance preview |
|---|---|---|---|
| 1 | Avery Morgan | CONSERVATIVE | Drifted. SELL FIGOV is approved; BUY EQGRO is **flagged by suitability** (risk 4 > max 2) |
| 2 | Jordan Blake | BALANCED | On target, so no trades |
| 3 | Sam Rivera | GROWTH | Drifted. Three SELLs and a BUY of FIGOV, all **approved** |
| 4 | Casey Lin | BALANCED | Drifted. SELL FICOR is approved; BUY EQIDX is **flagged by concentration** (would be 60% of the portfolio) |

## Dashboard (front end)

A single-page React + TypeScript app that uses the API above. It doesn't need any endpoints of its own. You also need **Node.js 20.19+** to run it.

Run the back end and front end together, in two terminals:

```bash
# Terminal 1: the API on http://localhost:8080
./mvnw spring-boot:run

# Terminal 2: the dashboard on http://localhost:5173
cd frontend
npm install        # first time only
npm run dev

# Front end tests (no backend needed)
npm test
```

Then open http://localhost:5173. The dashboard has:

- **Client picker:** a dropdown of clients from `GET /api/clients`.
- **Allocation:** current %, target % and drift per asset class from `GET /api/clients/{id}/allocation`. Drift beyond the 5-point tolerance is highlighted, since that's what triggers the engine to trade.
- **Rebalance preview:** the *Preview rebalance* button calls `POST /api/clients/{id}/rebalance/preview` and lists the proposed trades (ticker, side, quantity, amount) with an APPROVED/FLAGGED badge and the violation messages for flagged trades.
- **Loading, empty-portfolio and error states:** for example, a client with no holdings shows the API's own message, and a stopped back end shows *"Can't reach the API"*.

The browser blocks a page on `localhost:5173` from calling an API on `localhost:8080` unless the API opts in. [`CorsConfig`](src/main/java/com/portfolio/engine/CorsConfig.java) allows only the origins listed in `app.cors.allowed-origins` (by default just the dashboard). It was the only backend change the dashboard needed. To point the dashboard at a different API, set `VITE_API_BASE_URL`.

**How it's structured.** All HTTP calls go through one function in [`api.ts`](frontend/src/api.ts), which turns the backend's `{status, message, timestamp}` errors into an `ApiError`, so components show the server's own message. State flows down from `App`, which loads the client list and holds the selected client id. `App` renders `ClientDashboard` with `key={clientId}`, so switching client mounts a fresh dashboard: it loads that client's allocation and drops the previous client's preview. `AllocationTable` and `TradesTable` only display the props they're given. Each API call's state is an `AsyncState` union (`idle | loading | success | error`), so TypeScript won't let a component read the data before the call has succeeded.

## API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/clients` | Create a client (`name`, `riskProfile`) |
| `GET` | `/api/clients` | List clients |
| `GET` | `/api/clients/{id}` | Get one client |
| `GET` | `/api/products` | List the product catalogue |
| `POST` | `/api/clients/{id}/holdings` | Add units of a product (`ticker`, `quantity` > 0). Tops up an existing holding |
| `GET` | `/api/clients/{id}/holdings` | List a client's holdings with market values |
| `DELETE` | `/api/clients/{id}/holdings/{holdingId}` | Remove a holding |
| `GET` | `/api/clients/{id}/allocation` | Current % vs target % and drift per asset class, plus total value |
| `POST` | `/api/clients/{id}/rebalance/preview` | Proposed trades with compliance status. **Changes nothing** |
| `POST` | `/api/clients/{id}/rebalance/execute` | Applies only APPROVED trades, in one transaction, and audits every trade |
| `GET` | `/api/clients/{id}/audit-log` | Every audited trade for the client, newest first |

### Example requests

**Check a client's allocation**

```bash
curl http://localhost:8080/api/clients/1/allocation
```

```json
{
  "clientId": 1,
  "riskProfile": "CONSERVATIVE",
  "totalValue": 9114.00,
  "allocations": [
    { "assetClass": "EQUITY",       "currentValue": 884.00,  "currentPercent": 9.70,  "targetPercent": 30.00, "drift": -20.30 },
    { "assetClass": "FIXED_INCOME", "currentValue": 7230.00, "currentPercent": 79.33, "targetPercent": 60.00, "drift": 19.33 },
    { "assetClass": "CASH",         "currentValue": 1000.00, "currentPercent": 10.97, "targetPercent": 10.00, "drift": 0.97 }
  ]
}
```

Equity and fixed income are more than 5 points off target, so they'll be rebalanced. Cash is within tolerance.

**Preview a rebalance**

```bash
curl -X POST http://localhost:8080/api/clients/1/rebalance/preview
```

```json
{
  "clientId": 1,
  "riskProfile": "CONSERVATIVE",
  "trades": [
    {
      "ticker": "FIGOV", "side": "SELL", "quantity": 73.0954, "amount": 1761.60,
      "status": "APPROVED", "violations": []
    },
    {
      "ticker": "EQGRO", "side": "BUY", "quantity": 20.9298, "amount": 1850.19,
      "status": "FLAGGED",
      "violations": [
        { "ruleName": "SUITABILITY", "message": "Product risk 4 exceeds max 2 for CONSERVATIVE client." }
      ]
    }
  ]
}
```

The engine proposed buying more of the client's only equity holding. Compliance caught that it's too risky for a conservative client.

**Execute the rebalance, then read the audit log**

```bash
curl -X POST http://localhost:8080/api/clients/1/rebalance/execute
```

```json
{
  "clientId": 1,
  "riskProfile": "CONSERVATIVE",
  "executedCount": 1,
  "flaggedCount": 1,
  "trades": [
    { "ticker": "FIGOV", "side": "SELL", "quantity": 73.0954, "amount": 1761.60, "status": "APPROVED", "violations": [] },
    { "ticker": "EQGRO", "side": "BUY",  "quantity": 20.9298, "amount": 1850.19, "status": "FLAGGED",
      "violations": [ { "ruleName": "SUITABILITY", "message": "Product risk 4 exceeds max 2 for CONSERVATIVE client." } ] }
  ]
}
```

FIGOV drops from 300 to 226.9046 units. EQGRO stays at 10, because the flagged buy was not executed.

```bash
curl http://localhost:8080/api/clients/1/audit-log
```

```json
[
  { "id": 2, "ticker": "EQGRO", "side": "BUY", "quantity": 20.9298, "status": "FLAGGED",
    "violations": [ { "ruleName": "SUITABILITY", "message": "Product risk 4 exceeds max 2 for CONSERVATIVE client." } ],
    "createdAt": "2026-12-21T02:45:59.673959Z" },
  { "id": 1, "ticker": "FIGOV", "side": "SELL", "quantity": 73.0954, "status": "APPROVED",
    "violations": [], "createdAt": "2026-12-21T02:45:59.665286Z" }
]
```

**Create a client and add a holding**

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{"name": "Riley Chen", "riskProfile": "BALANCED"}'

curl -X POST http://localhost:8080/api/clients/4/holdings \
  -H "Content-Type: application/json" \
  -d '{"ticker": "EQIDX", "quantity": 25.5}'
```

**Errors** always use the same JSON shape:

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{"name": "", "riskProfile": "AGGRESSIVE"}'
```

```json
{
  "status": 400,
  "message": "riskProfile: 'AGGRESSIVE' is not valid, expected one of [CONSERVATIVE, BALANCED, GROWTH]",
  "timestamp": "2026-12-20T22:16:46.424772Z"
}
```

| Status | When |
|---|---|
| 400 | Validation failure, malformed JSON, invalid enum, or allocation/preview/execute on an empty portfolio |
| 404 | Client, product (ticker) or holding not found |

## Key design decisions

**`BigDecimal` for all money, prices and quantities, never `double`.**
`double` is binary floating point and can't represent values like 0.1 exactly (`0.1 + 0.2 != 0.3`), so money calculations slowly drift. `BigDecimal` is exact, and it forces every rounding step to be explicit: quantities are rounded *down* to 4 decimal places so a trade never oversells or overspends.

**The rebalancer and compliance are separate components.**
The `RebalancingEngine` only proposes trades, and the `PreTradeComplianceService` only checks them. Neither imports the other; `RebalancingService` is the only class that connects them. Rebalancing maths and compliance rules change for different reasons (and in a real firm are owned by different teams), so each can change or be replaced without touching the other. The engine is also a pure calculation with no database access, which makes it easy to unit test.

**Compliance rules share one interface (strategy pattern).**
Every rule implements `ComplianceRule` and is a Spring `@Component`. The service asks Spring for a `List<ComplianceRule>` and runs all of them, without knowing which rules exist. Adding a rule means writing one new class: no changes to the service or the rebalancer (the open/closed principle). Each rule receives a `ComplianceContext` (the client and their holdings), so rules that need the whole portfolio fit the same interface. Every rule runs on every trade, so the advisor sees all problems at once.

**Preview doesn't change any data.**
In wealth management, an advisor reviews proposed trades and their compliance results *before* anything is executed. The preview is a read-only transaction, so it can be called any number of times safely. Executing is a separate, deliberate request.

**Execution is all-or-nothing, and only approved trades run.**
`execute` re-runs the same engine and compliance steps as `preview` (one shared method), then applies the APPROVED trades and writes the audit entries inside a single `@Transactional` method. If anything fails part-way, every holding change and audit entry is rolled back, so a client can never end up half-rebalanced. The server recomputes the trades itself rather than accepting them from the request, so a caller can't execute a trade that compliance never saw.

**The audit log is append-only.**
`AuditEntry` has no setters, every column is non-updatable, and Hibernate's `@Immutable` ignores any attempted update. `AuditEntryRepository` extends Spring Data's bare `Repository` interface instead of `JpaRepository`, so it exposes only `save` and a query: there is no delete method to call. Each entry stores the ticker as text rather than a link to the product, so the record stays accurate even if the catalogue changes.

**Other choices.**
Controllers return DTOs, never JPA entities, so the API is independent of the database schema. A single `@RestControllerAdvice` gives every error the same JSON shape. Allocation and rebalancing share one `PortfolioValuation` class so their numbers always agree.

## Class diagram

```mermaid
classDiagram
    direction TB

    class Client {
        Long id
        String name
        RiskProfile riskProfile
        Instant createdAt
    }
    class Product {
        Long id
        String ticker
        String name
        AssetClass assetClass
        int riskRating
        BigDecimal currentPrice
    }
    class Holding {
        Long id
        BigDecimal quantity
        marketValue() BigDecimal
    }
    class RiskProfile {
        <<enumeration>>
        CONSERVATIVE
        BALANCED
        GROWTH
        targetPercentFor(AssetClass) BigDecimal
        getMaxRiskRating() int
    }
    class AssetClass {
        <<enumeration>>
        EQUITY
        FIXED_INCOME
        CASH
    }
    class PortfolioValuation {
        of(List~Holding~) PortfolioValuation
        getTotalValue() BigDecimal
        percentOf(AssetClass) BigDecimal
    }

    class RebalancingService {
        preview(Long clientId) RebalancePreviewResponse
        execute(Long clientId) RebalanceExecutionResponse
    }
    class RebalancingEngine {
        propose(Client, List~Holding~, List~Product~) List~ProposedTrade~
    }
    class ProposedTrade {
        <<record>>
        Product product
        TradeSide side
        BigDecimal quantity
        BigDecimal amount
    }

    class PreTradeComplianceService {
        List~ComplianceRule~ rules
        check(ProposedTrade, ComplianceContext) ComplianceResult
    }
    class ComplianceRule {
        <<interface>>
        name() String
        check(ProposedTrade, ComplianceContext) Optional~Violation~
    }
    class SuitabilityRule
    class ConcentrationRule
    class ComplianceContext {
        <<record>>
        Client client
        List~Holding~ holdings
    }
    class ComplianceResult {
        <<record>>
        ProposedTrade trade
        ComplianceStatus status
        List~Violation~ violations
    }
    class Violation {
        <<record>>
        String ruleName
        String message
    }

    Client --> RiskProfile
    Product --> AssetClass
    Holding "*" --> "1" Client
    Holding "*" --> "1" Product
    PortfolioValuation ..> Holding

    RebalancingService --> RebalancingEngine
    RebalancingService --> PreTradeComplianceService
    RebalancingEngine ..> PortfolioValuation
    RebalancingEngine ..> ProposedTrade : creates
    ProposedTrade --> Product

    PreTradeComplianceService o-- "1..*" ComplianceRule
    ComplianceRule <|.. SuitabilityRule
    ComplianceRule <|.. ConcentrationRule
    ComplianceRule ..> ComplianceContext
    PreTradeComplianceService ..> ComplianceResult : creates
    ComplianceResult --> ProposedTrade
    ComplianceResult --> "*" Violation

    class AuditEntry {
        <<immutable>>
        Long id
        String ticker
        TradeSide side
        BigDecimal quantity
        ComplianceStatus status
        List~AuditViolation~ violations
        Instant createdAt
    }
    AuditEntry "*" --> "1" Client
    RebalancingService ..> AuditEntry : records
```

## Project structure

```
src/main/java/com/portfolio/engine
├── controller    REST endpoints (return DTOs only)
├── service       Use cases and transactions; RebalancingService connects engine + compliance
├── rebalancing   RebalancingEngine, ProposedTrade, TradeSide
├── compliance    ComplianceRule, SuitabilityRule, PreTradeComplianceService, results
├── repository    Spring Data JPA repositories
├── model         JPA entities, enums, PortfolioValuation
├── dto           Request/response records
└── exception     Custom exceptions + GlobalExceptionHandler

frontend/src
├── api.ts        Every HTTP call, and ApiError
├── types.ts      TypeScript mirrors of the backend DTOs
├── App.tsx       Loads clients, holds the selected client
└── components    ClientPicker, ClientDashboard, AllocationTable, TradesTable, StatusMessage
```

## Tests

`./mvnw test` runs 33 tests, also run by GitHub Actions on every push:

- **`RebalancingEngineTest`**: on target, within tolerance (including exactly 5 points), proportional sells, lowest-risk buys from holdings and from the catalogue, rounding down, empty portfolio.
- **`SuitabilityRuleTest`**: above max, equal to max (boundary), sells.
- **`ConcentrationRuleTest`**: above 40%, exactly 40% (boundary), a product not yet held, sells.
- **`PreTradeComplianceServiceTest`**: with mocked rules: approved, flagged, multiple violations listed.
- **`ClientControllerTest`** (MockMvc): 201, 400 and 404 responses.
- **`CorsConfigTest`** (MockMvc): the dashboard's origin is allowed and any other origin is refused.
- **`RebalancePreviewIntegrationTest`**: the full flow on seed data, and that preview doesn't change holdings.
- **`RebalanceExecutionIntegrationTest`**: flagged trades aren't applied, every trade gets an audit entry, a fully sold position is removed, an on-target client executes and logs nothing. Each test rolls back so it can't affect the others.

`cd frontend && npm test` runs 24 front end tests with Vitest and React Testing Library. They render components into a simulated browser DOM and stub the `api` module, so no backend is needed. They query by what a user sees (roles, labels, text) rather than component internals. GitHub Actions runs them with lint and a type-checked build, in a separate job from the backend tests.

- **`api.test.ts`**: correct URL and method, the server's error message is passed through, non-JSON error bodies, an unreachable backend.
- **`AllocationTable.test.tsx`**: values and total shown, drift beyond 5 points highlighted as over/underweight, within tolerance not highlighted, exactly 5 points not highlighted (boundary, matching the engine).
- **`TradesTable.test.tsx`**: trade details, APPROVED badge with no violations, FLAGGED badge with its message, several violations all listed.
- **`ClientDashboard.test.tsx`**: loading then allocation, empty portfolio (400) shown as a message without a preview button, other errors, preview on click, button disabled while running, no trades needed, preview failure.
- **`App.test.tsx`**: clients loaded and the first selected, switching client reloads the allocation and clears the old preview, clients failing to load, no clients.
