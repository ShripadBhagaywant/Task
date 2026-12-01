# Employee Export API

A layered Spring Boot API for searching employee records in MySQL, paginating results, and exporting up to 20,000 matching records to an Excel workbook.

## Features

- Spring MVC controllers, service layer, Spring Data JPA repositories, and MySQL.
- Dynamic employee filters built in `EmployeeSpecificationService`.
- Paginated employee listing with allow-listed sorting.
- Streaming Excel generation and 1,000-row database batches to keep memory use bounded.
- JWT login using Spring Security `AuthenticationManager` and `UserDetailsService`.
- Startup seed of 20,000 fictional employees from `initializer.sql`.

## Project layout

```text
src/main/java/com/demo/sheet/task/
├── auth/         JWT request filter
├── config/       Spring Security configuration
├── controller/   HTTP endpoints
├── dto/          API request and response types
├── entity/       JPA employee entity
├── enums/        Allowed employee sort fields
├── exception/    API error handling
├── repository/   Spring Data JPA repository
└── service/      Business logic, specifications, authentication, and Excel output
src/main/resources/
├── application.yml
└── initializer.sql
sql/seed-employee-data.sql   Manual MySQL seed option
postman/Employee-API.postman_collection.json
```

## Requirements

- Java 17 or newer
- MySQL 5.7+ (or compatible MariaDB)

## Setup and run

Create the database once:

```sql
CREATE DATABASE employee_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Set your local MySQL and JWT settings in the shell before starting. Do not commit real credentials or secrets.

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/employee_db"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:JWT_SECRET = "replace-with-a-private-secret-at-least-32-bytes"
./mvnw.cmd spring-boot:run
```

Hibernate creates or updates the employee table. Spring then runs `src/main/resources/initializer.sql`, inserting 20,000 fictional records. The inserts use `INSERT IGNORE`, so restarting the app skips rows with existing email addresses. Ensure the database is reachable when the app starts.

For a manual database import instead, run `sql/seed-employee-data.sql` with MySQL Workbench or the MySQL command line. It creates the database and table and inserts the same sample data.

Local login defaults are `admin` / `password`. Set `APP_USERNAME` and `APP_PASSWORD` to change them. Set a private `JWT_SECRET` outside local development.

## API endpoints

All employee endpoints require `Authorization: Bearer <accessToken>`.

### Login

`POST /api/auth/login`

Request JSON:

```json
{
  "username": "admin",
  "password": "password"
}
```

The response includes `tokenType`, `accessToken`, and `expiresInSeconds`.

### List, filter, and paginate employees

`GET /api/employees?page=0&size=50&sortBy=ID&email=employee00001%40example.com&address=1%20Maple%20Avenue%2C%20Mumbai&minSalary=30000&maxSalary=100000`

All filters are optional. Page numbering starts at zero. `size` must be between 1 and 500. `sortBy` accepts `ID`, `EMAIL`, `ADDRESS`, or `SALARY`. Email and address use exact matching; salary bounds are inclusive.

### Export to Excel

`GET /api/employees/export?minSalary=30000&maxSalary=100000`

Downloads `employees.xlsx` with up to 20,000 matching rows. The export reads records a page at a time and writes a streaming workbook. In Postman, use **Send and Download** to save the binary Excel response.

## Postman

Import `postman/Employee-API.postman_collection.json`. Run **Login** first; the collection saves the token for the employee list and export requests.

## Sample workbook

`sample-employees-20000.xlsx` is a separate workbook containing 20,000 fictional demo rows. The API export returns rows from your configured database.

## Error responses

- `400 Bad Request`: invalid filter, page, size, or sort field.
- `401 Unauthorized`: invalid credentials or missing/invalid bearer token.
- `403 Forbidden`: authenticated request without permission.
