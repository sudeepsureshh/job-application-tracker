# Outbox

A job application tracker built with Java 21, Spring Boot 4 and PostgreSQL.

I built it after spreadsheets stopped answering the questions that matter during a job search: which applications have gone quiet, which ones are still worth a follow-up, and exactly which CV I sent to whom.

## What it does

- **Ledger of applications** with company, role, channel, tier, status, work mode and dates, with filters and dashboard counts.
- **Quiet tracking.** "Days quiet" is derived at read time from the date applied, never stored. Applications are banded as fresh (under 7 days), chase (7 to 14 days) or cold (15 days and over), so the follow-up window is obvious.
- **Timeline of events** per application: applied, follow-up sent, reply received, interview scheduled, offer, rejected and so on.
- **Document storage** for the CV and cover letter sent with each application. Files are stored on disk with a SHA-256 hash in the database, so applications can be grouped by the exact CV that was sent.
- **Saved job description** text, captured on the day of applying, because listings are taken down long before the interview.
- **Login and ownership.** Form login with Spring Security, BCrypt password hashing and CSRF protection. Every company and application belongs to a user.

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Security, Validation) |
| Database | PostgreSQL 16 |
| Migrations | Flyway |
| Views | Thymeleaf, plain CSS and JavaScript |
| Build | Maven |
| Deployment | Docker (multi-stage build, runs as a non-root user), hosted on Railway |

## Design decisions

- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so the application refuses to start if the entities and the schema disagree.
- **CHECK constraints instead of Postgres enums** for status, channel and tier, because a CHECK can be changed in one migration.
- **`TIMESTAMPTZ` everywhere**, with Hibernate set to UTC.
- **Only file metadata in the database.** The bytes live on disk behind a `DocumentStore` interface, so the storage can move to object storage later without touching the rest of the code.
- **Package by feature** (`application`, `company`, `document`, `event`, `user`) instead of by layer.
- **Uploads are restricted** to PDF and DOCX, with a 5 MB limit per file.

## Run it locally

You need Java 21 and Docker.

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Set the first user and the folder for uploaded files
export OUTBOX_ADMIN_USERNAME=admin
export OUTBOX_ADMIN_PASSWORD=choose-a-password
export OUTBOX_STORAGE_ROOT=/absolute/path/to/outbox-files

# 3. Run the app
./mvnw spring-boot:run
```

Open http://localhost:8080 and sign in. The admin user is created only when the users table is empty.

## Status

In active development and used for my own job search.
