# insurance-claims-validator

A full-stack app that checks insurance claims against a set of business rules. Claims that pass are approved automatically, broken ones are rejected, and borderline ones go to a reviewer.

**Stack:** Java 21 · Spring Boot 3 · Spring Data JPA · PostgreSQL · Flyway · React (Vite) · Docker Compose · GitHub Actions

## How it works

When a claim is submitted, every rule runs against it. Each rule can return a finding with a severity:

| Rule | Severity | Fires when |
|---|---|---|
| `POLICY_INACTIVE` | ERROR | the policy is not active |
| `OUTSIDE_COVERAGE` | ERROR | the service date falls outside the policy period |
| `FUTURE_SERVICE_DATE` | ERROR | the service date is after today |
| `FILING_DEADLINE` | ERROR | the claim is filed more than 365 days after service |
| `COVERAGE_LIMIT` | ERROR | the amount is more than the coverage left after approved claims |
| `POSSIBLE_DUPLICATE` | WARNING | a non-rejected claim has the same policy, date, and amount |
| `HIGH_AMOUNT` | WARNING | the amount is $5,000 or more |

The status comes from the most severe finding: any ERROR → `REJECTED`, any WARNING → `NEEDS_REVIEW`, none → `APPROVED`. A reviewer can approve or reject a `NEEDS_REVIEW` claim once. Approving re-checks the coverage limit, since other claims may have used it up in the meantime.

Each rule is a Spring `@Component` that implements `ClaimRule`. `ClaimValidator` receives all of them through constructor injection, so adding a rule means adding one class. The current date comes from an injected `Clock`, which keeps the date-based rules testable.

```
backend/src/main/java/com/saikrishv/claims
├── claim/        Claim entity, service, controller, DTOs
├── policy/       Policy entity, service, controller
├── validation/   ClaimRule, ClaimValidator, Finding
│   └── rules/    one class per rule
├── web/          exceptions + global error handler
└── config/       Clock bean
```

## API

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/claims` | submit and validate a claim |
| `GET` | `/api/claims?status=NEEDS_REVIEW` | list claims, optionally by status |
| `GET` | `/api/claims/{id}` | get one claim with its findings |
| `POST` | `/api/claims/{id}/review` | `{"decision": "APPROVED" \| "REJECTED", "note": "..."}` |
| `GET` | `/api/policies` | list policies with remaining coverage |
| `GET` | `/api/policies/{policyNumber}` | get one policy |
| `POST` | `/api/policies` | create a policy |

```bash
curl -X POST localhost:8080/api/claims -H 'Content-Type: application/json' -d '{
  "policyNumber": "POL-1001", "claimantName": "Maria Lopez",
  "serviceDate": "2026-05-10", "amount": 7500, "description": "MRI scan"
}'
# -> 201, "status": "NEEDS_REVIEW", findings: [HIGH_AMOUNT]
```

Invalid input returns `400` with per-field messages, unknown IDs return `404`, and reviewing a claim that's already decided returns `409`.

## Running it

**With Docker:**

```bash
docker compose up --build
```

The UI runs at http://localhost:3000 and the API at http://localhost:8080. Four sample policies (`POL-1001` to `POL-1004`) are seeded by a Flyway migration.

**Without Docker** (needs Java 21, Maven, Node 22, and a local Postgres with a `claims` user and database):

```bash
cd backend && mvn spring-boot:run      # API on :8080
cd frontend && npm install && npm run dev   # UI on :5173, proxies /api to :8080
```

## Tests

```bash
cd backend && mvn verify      # rule unit tests + MockMvc API tests on in-memory H2
cd frontend && npm test       # Vitest + Testing Library
```

CI runs both on every push.
