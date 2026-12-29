# Database Setup Guide (Windows)

This guide is for local assignment evidence. Software is not installed automatically. Do not invent SQL, MongoDB, or screenshot output.

MySQL 8 and MongoDB 8 were not available on the machine used to write this guide. Run the commands yourself and keep the real output.

## 1. Install MySQL 8

1. Download MySQL Installer or MySQL Community Server 8.x from the official MySQL site.
2. Install MySQL Server 8.x.
3. Set a root password and keep it private.
4. Start the Windows service, usually named `MySQL80`.
5. Add the MySQL `bin` folder to `PATH` if `mysql` is not recognized.

Confirm:

```powershell
mysql --version
```

Optional GUI: install MySQL Workbench from the same MySQL download page.

## 2. Create the application user

Open MySQL CLI as root:

```powershell
mysql -u root -p
```

Then create a local user that matches `.env.example`. Replace the password before running:

```sql
CREATE USER IF NOT EXISTS 'clinic_user'@'localhost' IDENTIFIED BY 'your_local_password';
GRANT ALL PRIVILEGES ON smart_clinic.* TO 'clinic_user'@'localhost';
FLUSH PRIVILEGES;
```

`database/schema.sql` creates the `smart_clinic` database. The grant can be applied after the schema exists, or you can grant `*.*` during first local setup.

## 3. Run the SQL scripts in order

From the project root, using MySQL CLI:

```powershell
mysql -u root -p < database\schema.sql
mysql -u root -p < database\seed.sql
mysql -u root -p < database\stored-procedures.sql
```

Or from an open MySQL session:

```sql
SOURCE C:/absolute/path/to/smart-clinic-management-system/database/schema.sql;
SOURCE C:/absolute/path/to/smart-clinic-management-system/database/seed.sql;
SOURCE C:/absolute/path/to/smart-clinic-management-system/database/stored-procedures.sql;
```

Order:

1. `database/schema.sql`
2. `database/seed.sql`
3. `database/stored-procedures.sql`

Run each script once on a fresh database. `schema.sql` uses `CREATE TABLE` without `IF NOT EXISTS`, and `seed.sql` inserts fixed ids. Re-running them on an already loaded database will fail.

### MySQL Workbench

1. Create a connection to `127.0.0.1:3306`.
2. Open `database/schema.sql` and execute it.
3. Open `database/seed.sql` and execute it.
4. Open `database/stored-procedures.sql` and execute it.
5. Open `database/evidence-queries.sql` and execute the statements.

Workbench may need **Query > Execute All** for scripts that contain `DELIMITER`.

## 4. Collect MySQL evidence

After the scripts succeed:

```powershell
mysql -u root -p smart_clinic < database\evidence-queries.sql
```

Keep the actual output for:

- `SHOW TABLES;`
- the five patient rows
- `CALL GetDailyAppointmentReportByDoctor('2026-06-15');`
- `CALL GetDoctorWithMostPatientsByMonth(6, 2026);`
- `CALL GetDoctorWithMostPatientsByYear(2026);`

Those dates and ids come from `database/seed.sql`. Expected result rows are not listed here because the procedures have not been executed in this environment.

## 5. Install and start MongoDB 8

1. Download MongoDB Community Server 8.x for Windows.
2. Install MongoDB as a Windows service, or start `mongod` manually.
3. Optional: install MongoDB Shell (`mongosh`) and MongoDB Compass.

Confirm:

```powershell
mongosh --eval "db.runCommand({ ping: 1 })"
```

Default local URI:

```text
mongodb://localhost:27017/smart_clinic
```

## 6. Environment variables

Copy `.env.example` to `.env` and replace placeholders.

Host-run application values:

| Variable | Purpose |
| --- | --- |
| `MYSQL_HOST` | `localhost` for a local MySQL install |
| `MYSQL_PORT` | `3306` |
| `MYSQL_DATABASE` | `smart_clinic` |
| `MYSQL_USER` | `clinic_user` |
| `MYSQL_PASSWORD` | password for `clinic_user` |
| `MONGODB_URI` | `mongodb://localhost:27017/smart_clinic` |
| `JWT_SECRET` | at least 32 characters |
| `JWT_EXPIRATION_MS` | token lifetime, default `86400000` |
| `JPA_DDL_AUTO` | keep `validate` |

PowerShell example:

```powershell
$env:MYSQL_HOST = "localhost"
$env:MYSQL_PORT = "3306"
$env:MYSQL_DATABASE = "smart_clinic"
$env:MYSQL_USER = "clinic_user"
$env:MYSQL_PASSWORD = "your_local_password"
$env:MONGODB_URI = "mongodb://localhost:27017/smart_clinic"
$env:JWT_SECRET = "replace_with_a_long_random_secret_at_least_32_chars"
$env:JWT_EXPIRATION_MS = "86400000"
$env:JPA_DDL_AUTO = "validate"
```

Spring Boot does not load `.env` automatically for `.\mvnw.cmd spring-boot:run`. Export the variables in the same shell.

## 7. Application schema mode

`src/main/resources/application.yml` uses:

- MySQL connection values from `MYSQL_*`
- MongoDB URI from `MONGODB_URI`
- JWT secret from `JWT_SECRET`
- Hibernate `ddl-auto=validate`

`validate` checks the existing MySQL schema. It does not create tables. Apply `schema.sql` before starting the app.

Do not set `JPA_DDL_AUTO=create` or `update` for assignment evidence. That can rewrite the schema and skip the SQL scripts.

`createDatabaseIfNotExist=true` in the JDBC URL can create an empty `smart_clinic` database. It does not load tables, seed rows, or stored procedures.

## 8. Docker Compose note

If Docker is installed later:

1. Copy `.env.example` to `.env`.
2. Run `docker compose up --build`.
3. Compose loads the three SQL scripts only when the MySQL volume is empty.

Do not also run `SOURCE schema.sql` against that same fresh Compose database. That would try to create the schema twice.

To reload Compose SQL from scratch:

```powershell
docker compose down -v
docker compose up --build
```

## 9. Verify MongoDB audit persistence

Audit logging is implemented in `AuditLog` and `AuditService`. Persistence has not been verified here.

1. Start MongoDB.
2. Set `MONGODB_URI=mongodb://localhost:27017/smart_clinic`.
3. Start the application against MySQL.
4. Trigger an audited event, for example login:

```powershell
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"email\":\"admin@smartclinic.local\",\"password\":\"Password123!\"}"
```

5. Check MongoDB:

```javascript
use smart_clinic
db.audit_logs.find().sort({ timestamp: -1 }).limit(5)
```

A stored login document should include `action: "USER_LOGIN"` and `userEmail: "admin@smartclinic.local"`.

Other audited actions:

- `USER_REGISTERED`
- `USER_LOGIN`
- `APPOINTMENT_CREATED`
- `APPOINTMENT_CANCELLED`
- `PRESCRIPTION_CREATED`

If MongoDB is down, the application logs that the audit event was not persisted. That is not proof of storage. Confirm the document in MongoDB before claiming audit persistence works.

## 10. Start the application

After MySQL is loaded and environment variables are set:

```powershell
.\mvnw.cmd spring-boot:run
```

Then open `http://localhost:8080/login`.

Demo password from `database/seed.sql`: `Password123!`

- Admin: `admin@smartclinic.local`
- Doctor: `ananya.rao@smartclinic.local`
- Patient: `meera.kapoor@smartclinic.local`
