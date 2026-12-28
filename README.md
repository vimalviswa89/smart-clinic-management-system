# Smart Clinic Management System

Capstone project for a role-based clinic application with Admin, Doctor, and Patient portals.

This repository is being built in phases. Phase 2 provides the Spring Boot 3 / Maven skeleton only. Portals, persistence, JWT login, Docker, and CI are not implemented yet.

## Current status

- Java 17, Spring Boot 3.5.16, Maven Wrapper
- Package structure under `com.smartclinic`
- Placeholder home page at `/`
- MySQL and MongoDB are required to start the application; they are not installed on the current machine

## Prerequisites

- JDK 17
- MySQL 8.x
- MongoDB 8.x
- Git

Maven does not need to be installed globally. Use `mvnw.cmd` on Windows.

## Configure

1. Copy `.env.example` to `.env`.
2. Set database credentials and `JWT_SECRET`.
3. Export those values in your shell before starting the app. Spring Boot does not load `.env` automatically unless a later phase adds that support.

Example (PowerShell):

```powershell
$env:MYSQL_PASSWORD = "your_local_password"
$env:JWT_SECRET = "replace_with_a_long_random_secret_at_least_32_chars"
```

## Build and test

```powershell
.\mvnw.cmd clean verify
```

## Run

The application will not start until MySQL and MongoDB are available and the schema from Phase 3 exists.

```powershell
.\mvnw.cmd spring-boot:run
```

## Academic integrity

Follow your Coursera / university rules for AI assistance. You are responsible for understanding, testing, and submitting the work.
