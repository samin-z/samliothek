# Samliothek

Library lending service — modular monolith. See [PROJECT.md](PROJECT.md) for the contract
and [docs/adr](docs/adr/README.md) for architecture decisions.

## Stack

Kotlin · Spring Boot 4.1 · Spring Modulith 2.1 · Spring Data JDBC · PostgreSQL 17 · RabbitMQ 4 · Flyway · Testcontainers

## Prerequisites

- JDK **25** (runtime / toolchain) and a JDK **21–24** for the Gradle daemon (detekt 1.23 cannot parse JDK 25)
- Docker (Compose v2) — required for local Postgres/RabbitMQ and for Testcontainers

```bash
# Prefer Temurin 24 for Gradle; toolchain still compiles with 25
export JAVA_HOME=$(/usr/libexec/java_home -v 24)
java -version          # 24.x for Gradle
docker compose version # v2.x
```

## First run

```bash
cp .env.example .env   # optional local overrides (gitignored)
docker compose up -d
./gradlew build
./gradlew bootRun
open http://localhost:8080/swagger-ui.html
```

DB/Rabbit credentials come from environment variables (see `.env.example`).
`application.yaml` and `compose.yaml` only keep local defaults via `${VAR:default}`.

### RabbitMQ Management UI

- URL: http://localhost:15672  
- User: `samliothek`  
- Password: `samliothek`  

Queue for notifications: `samliothek.notifications.mail`  
Run the app with `--spring.profiles.active=rabbit` (or `SPRING_PROFILES_ACTIVE=rabbit`) so checkout/return actually enqueue.

### Local email testing (no real inbox, no secrets)

Use **Mailpit** (fake SMTP in Docker). Emails never leave your machine; nobody else can use them.

```bash
docker compose up -d
# Mailpit UI: http://localhost:8025
```

In `.env` (gitignored — never push this file):

```bash
SPRING_PROFILES_ACTIVE=rabbit
SAMLIOTHEK_MAIL_ENABLED=true
SPRING_MAIL_HOST=localhost
SPRING_MAIL_PORT=1025
SAMLIOTHEK_MAIL_FROM=noreply@samliothek.local
```

Checkout a book → open http://localhost:8025 to see the message.

Do **not** put personal emails, Yahoo/Gmail passwords, or app passwords in the repo.  
`.env` is gitignored; `.env.example` only has placeholders.

OpenAPI is public — no authentication or authorisation (deliberate).

### Seed data (local demos)

Does **not** run on startup. After Compose is up and the app has migrated once:

```bash
./scripts/seed.sh
```

Sample members: `sam@example.com` (STANDARD), `alex@example.com` (PREMIUM).  
Checkout-ready barcodes: `BIB-000001`, `BIB-000002`, `BIB-000003`.  
`BIB-000004` is already on loan to Sam — return loan id `44444444-4444-4444-4444-444444444402`.  
History: `GET /api/members/{samMemberId}/history` (look up Sam’s id with `GET /api/members`).

Re-running the script is safe (same IDs are skipped).

## Local CI (before push)

`compileKotlin` only fails on **real Kotlin compile errors** (syntax/types).
It will **not** fail on style issues, unsafe casts, or architecture rules — those are
`detekt` / `ktlint` / tests. CI runs all of them via `./gradlew check`.

For a fast pre-commit gate (unit tests, no Testcontainers/Docker):

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 24)
./gradlew ciLocal          # compile + detekt + ktlint + testUnit
./gradlew check            # full suite including Testcontainers (needs Docker)
```

Install the git pre-commit hook once (runs `ciLocal` on every commit):

```bash
./scripts/install-git-hooks.sh
```
