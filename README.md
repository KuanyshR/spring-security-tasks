# Spring Security tasks

Two Spring Boot MVC apps (Java 21, Spring Boot 3.5.x, Maven) + PostgreSQL.

| App | Port | Tasks |
|---|---|---|
| `secure-app` | 8080 | 1-11 (REST endpoints, Spring Security, DB users, BCrypt, permissions, login/logout pages, brute-force protection, blocked users) |
| `secret-providers` | 8081 | 12-13 (one-time secret links, `STANDARD` permission) |

## Run everything in Docker

```bash
docker compose up --build
```

Reset the database (e.g. after changing the schema): `docker compose down -v`

## Demo users (seeded on startup - demo only)

**secure-app** - http://localhost:8080

| Email | Password | Permissions |
|---|---|---|
| alice@example.com | Alice#2026 | VIEW_INFO, VIEW_ADMIN |
| bob@example.com | Bob#2026 | VIEW_INFO |
| carol@example.com | Carol#2026 | VIEW_ADMIN |

**secret-providers** - http://localhost:8081

| Email | Password | Permissions |
|---|---|---|
| sender@example.com | Sender#2026 | STANDARD |
| recipient@example.com | Recipient#2026 | STANDARD |
| guest@example.com | Guest#2026 | (none -> 403) |

## secure-app endpoints

| Endpoint | Access |
|---|---|
| `GET /about` | public |
| `GET /info` | `VIEW_INFO` |
| `GET /admin` | `VIEW_ADMIN` |
| `GET /admin/blocked-users` | `VIEW_ADMIN` - lists blocked e-mails and seconds remaining |
| `GET /login`, `GET /logout` (confirmation page), `POST /logout` | custom pages |

Brute force: 3 failed logins for an e-mail -> blocked for 5 minutes (even the correct password is refused).
Try it: fail 3 times as `bob@example.com`, then log in as `carol@example.com` and open `/admin/blocked-users`.

## Passwords: salt + hash

`BCryptPasswordEncoder` generates a random salt per password and stores `algorithm + cost + salt + hash`
in one string (`$2a$10$...`), so no separate salt column is needed.

## secret-providers flow

1. Sender logs in -> `/` -> types a secret -> gets `http://localhost:8081/s/<token>`.
2. Recipient opens the link, logs in (STANDARD), clicks **Reveal** -> secret is shown once and deleted.
3. Any later visit shows "Secret not available".

Design notes: the token is 256 random bits and only its SHA-256 hash is stored; reveal uses
`SELECT ... FOR UPDATE` + delete in one transaction, so concurrent requests can't both read it; opening the link
(GET) does not consume it, only the button (POST) does, so link previews can't burn the secret; unread secrets
expire after 24 h (`secrets.ttl`). For production also consider encrypting `content` at rest and HTTPS.

## Run / test without Docker

```bash
docker run -d --name pg -p 5432:5432 -e POSTGRES_USER=app -e POSTGRES_PASSWORD=app -e POSTGRES_DB=secureapp postgres:16-alpine
docker exec pg psql -U app -d secureapp -c "CREATE DATABASE secrets"

cd secure-app       && mvn spring-boot:run
cd secret-providers && mvn spring-boot:run

mvn test    # in each folder - tests use in-memory H2, no PostgreSQL needed
```
