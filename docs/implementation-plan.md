# Implementation Plan

This plan is incremental. Each phase is complete only after a real compile or test run, not because files exist.

## Environment findings (29 Dec 2026)

| Tool | Status |
| --- | --- |
| Workspace | Git repository on `master` |
| GitHub | https://github.com/vimalviswa89/smart-clinic-management-system |
| Java | OpenJDK 17.0.10 (`JAVA_HOME` set) |
| Maven | Project uses Maven Wrapper |
| Git | 2.54.0 |
| Node.js | v24.10.0 (not required for the Spring Boot app) |
| MySQL | Not installed |
| MongoDB | Not installed |
| Docker | Not installed |

## Phases

1. Inspect environment and plan — done
2. Spring Boot structure and Maven configuration — compile and smoke test succeeded
3. Entities, repositories, `schema.sql`, `seed.sql` — compile and H2 repository tests succeeded; MySQL/MongoDB not executed
4. Services, DTOs, controllers, JWT security — compile and H2 API tests succeeded; MySQL/MongoDB not executed
5. Thymeleaf portals and dashboards — compile, H2 API tests, and MockMvc page rendering succeeded; browser walkthrough and MySQL/MongoDB not executed
6. Docker and GitHub Actions — configs written; Docker is not installed, so containers were not started
7. Database setup and Coursera evidence preparation — scripts inspected; MySQL/MongoDB not executed because they are not installed

## Manual actions required from you

1. Confirm Coursera academic-integrity rules for AI assistance before submitting.
2. Install MySQL 8.x (or approve Docker Desktop later).
3. Install MongoDB 8.x (or approve Docker Desktop later).
4. Apply `database/schema.sql`, `database/seed.sql`, and `database/stored-procedures.sql` after MySQL is installed.
5. Capture screenshots, `SHOW TABLES`, seed rows, stored-procedure output, and cURL output yourself after the app runs. Those artifacts will not be fabricated.
6. Copy `.env.example` to `.env` and set local secrets. Do not paste real passwords or tokens into chat.

## What cannot be tested yet

- Application startup against MySQL/MongoDB
- Executing `schema.sql`, `seed.sql`, `stored-procedures.sql`, and `database/evidence-queries.sql` on MySQL
- Browser walkthrough of the Thymeleaf portals against a live MySQL deployment
- Login, booking, and prescriptions against a live MySQL/MongoDB deployment
- Reports
- Docker image build and Compose startup
- GitHub Actions on GitHub
