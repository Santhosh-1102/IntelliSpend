# IntelliSpend AI — Personal Finance Intelligence Platform

> **Your money. Your data. Your AI financial intelligence.**

IntelliSpend AI is a microservices-based personal finance intelligence backend combining Java 21 / Spring Boot 3.5, Spring Cloud Gateway, Apache Kafka, PostgreSQL + pgvector, Gemini AI / Context Engine, Apache PDFBox RAG, and a Python FastAPI + Scikit-learn ML engine.

## Microservices Architecture

| Service | Port | Tech Stack | Responsibility |
| --- | --- | --- | --- |
| `frontend` | `3000` (Docker) / `5173` (dev) | React 18, TypeScript, Tailwind CSS, Recharts | Dark-glass landing page, auth modal, dashboard, NLP/CSV/PDF extraction, What-If simulator, Copilot & RAG UI |
| `api-gateway` | `8080` | Spring Cloud Gateway (WebFlux) | Unified routing, CORS, JWT pre-validation, `X-User-Id` & `X-Correlation-Id` propagation |
| `auth-user-service` | `8081` | Spring Boot, Security, BCrypt, JJWT, JPA | Registration, JWT login, RBAC (`ROLE_USER`, `ROLE_ADMIN`), profile & password management |
| `finance-core-service` | `8082` | Spring Boot, JPA, Kafka Producer | Multi-account management, atomic transfers, transactions CRUD/search, budgets & AI allocation suggestions, savings goals, subscription/price-hike detection, analytics, What-If simulator |
| `ai-intelligence-service` | `8083` | Spring Boot, Gemini REST, PDFBox, Kafka Consumer | AI Financial Copilot, NLP/CSV/PDF transaction extraction, user-isolated RAG knowledge base, automation rules & notifications |
| `ml-intelligence-service` | `8000` | Python 3.12, FastAPI, Scikit-learn, Pandas, NumPy | Isolation Forest + statistical anomaly alerts, Ridge/Pandas next-month & cash-flow forecasting, budget exhaustion days predictor |
| `intellispend-common` | library | Java 21 | Shared DTOs, enums, Kafka event contracts, exceptions, `GlobalExceptionHandler`, `JwtTokenProvider` |

## Running All Automated Tests

Java microservices (isolated H2 PostgreSQL-mode test profile, no external DB/Kafka required):

```powershell
.\mvnw.cmd test
```

Python ML service:

```powershell
cd ml-intelligence-service
.\.venv\Scripts\python.exe -m pytest -v
```

Frontend (Vitest + TypeScript + Vite build):

```powershell
cd frontend
npm test
npm run build
```

## Security & Database Migrations

- **Required `JWT_SECRET`**: No weak fallback secret is embedded in `application.yml`. Services fail fast on startup if `JWT_SECRET` is unset or shorter than 32 bytes.
- **Schema Migrations (Flyway)**: `auth-user-service`, `finance-core-service`, and `ai-intelligence-service` manage schemas via `db/migration/V1__init_schema.sql` with `spring.jpa.hibernate.ddl-auto=validate`.

## Running with Docker Compose

1. Copy `.env.example` to `.env` and fill in strong values for `POSTGRES_PASSWORD` and `JWT_SECRET` (and optionally `GEMINI_API_KEY`):

   ```powershell
   Copy-Item .env.example .env
   ```

2. Start the full stack:

   ```powershell
   docker compose up --build
   ```

3. Swagger / OpenAPI UIs:
   - Auth & User Service: `http://localhost:8081/swagger-ui.html`
   - Finance Core Service: `http://localhost:8082/swagger-ui.html`
   - AI Intelligence Service: `http://localhost:8083/swagger-ui.html`
   - Python ML Service: `http://localhost:8000/docs`
