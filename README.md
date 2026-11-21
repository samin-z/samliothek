# Samliothek

Library lending service — modular monolith. See [PROJECT.md](PROJECT.md) for the contract.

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

OpenAPI is public — no authentication or authorisation (deliberate).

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
