# FinSight Backend

[![Backend CI](https://github.com/CodeBuaters/Finance-BackEnd/actions/workflows/ci.yml/badge.svg)](https://github.com/CodeBuaters/Finance-BackEnd/actions/workflows/ci.yml)

**FinSight** is a personal finance web application that helps users keep track of their income, expenses and budgets. Users can import bank transactions from a CSV file, have them categorized automatically, set monthly budgets per category and follow their spending on a customizable dashboard. Users can also form a family and view a shared dashboard of the whole family's finances.

This repository contains the Spring Boot REST API. The user interface lives in the [Finance-FrontEnd](https://github.com/CodeBuaters/Finance-FrontEnd) repository.

FinSight is developed as part of the Software Project 2 course at Haaga-Helia University of Applied Sciences.

## Links

| What | Link |
| --- | --- |
| Backlog (GitHub Projects) | https://github.com/orgs/CodeBuaters/projects/2/views/1 |
| Frontend (production) | https://finance-frontend-ztla.onrender.com/ |
| Backend (production) | https://finance-back-end-codebuaters.2.rahtiapp.fi |
| Swagger documentation | https://finance-back-end-codebuaters.2.rahtiapp.fi/swagger-ui/index.html |
| Frontend repository | https://github.com/CodeBuaters/Finance-FrontEnd |

## Features

* **Authentication** – registration, login and logout. The API is stateless and protected with JWT access tokens.
* **User profile** – view and update the profile, change the password and delete the account together with its data.
* **Transactions** – create, read, update and delete income, expense and transfer transactions. Users can only see and modify their own transactions.
* **CSV import** – upload a bank statement CSV file. The rows are parsed and categorized automatically with merchant-based rules.
* **Categories** – shared default categories plus the user's own categories.
* **Budgets** – monthly spending limits per category (one budget per category per month).
* **Dashboard statistics** – income, expenses and balance of the current month, monthly spending and expenses by category.
* **Dashboard layout** – the frontend's dashboard layout is saved to the user's profile as JSON.
* **Family** – create a family or join one with an invite code, and view the family's combined dashboard and transactions.

## Technologies

* **Language:** Java 17
* **Framework:** Spring Boot 4 (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation)
* **Database:** PostgreSQL in production, H2 (in-memory) in tests
* **Authentication:** JWT with [JJWT](https://github.com/jwtk/jjwt)
* **CSV parsing:** Apache Commons CSV
* **API documentation:** springdoc-openapi (Swagger UI)
* **Server-side pages:** Thymeleaf (simple admin/test pages, the main UI is the React frontend)
* **Build tool:** Maven (Maven Wrapper included)
* **CI:** GitHub Actions (tests and build on every push and pull request)
* **Hosting:** CSC Rahti (OpenShift) using the included `Dockerfile`, PostgreSQL also on Rahti

## API documentation

All REST endpoints are documented with Swagger UI:

* Production: https://finance-back-end-codebuaters.2.rahtiapp.fi/swagger-ui/index.html
* Locally: http://localhost:8080/swagger-ui/index.html
* Raw OpenAPI specification: `/v3/api-docs`

To call protected endpoints, log in with `POST /api/auth/login`, copy the `accessToken` from the response, click **Authorize** and paste the token.

### Endpoints overview

| Area | Endpoints |
| --- | --- |
| Authentication | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout` |
| Profile | `GET/PUT/DELETE /api/profile`, `PUT /api/profile/password`, `GET/PUT /api/profile/dashboard` |
| Transactions | `GET/POST /api/transactions`, `GET/PUT/DELETE /api/transactions/{id}`, `PUT /api/transactions/{id}/category`, `POST /api/import` |
| Categories | `GET/POST /api/categories`, `PUT/DELETE /api/categories/{categoryId}` |
| Budgets | `GET/POST /api/budgets`, `GET/PUT/DELETE /api/budgets/{id}` |
| Dashboard | `GET /api/dashboard/summary`, `GET /api/dashboard/monthly`, `GET /api/dashboard/categories` |
| Family | `GET/POST /api/family`, `GET /api/family/transactions`, `POST /api/family/join`, `POST /api/family/leave` |

Swagger UI has the request and response bodies of every endpoint.

## Automated tests

The tests are written with **JUnit 5**, **Mockito**, **Spring Boot Test**, **MockMvc** and **Spring Security Test**. They use an in-memory **H2** database (`src/test/resources/application.properties`), so no PostgreSQL is needed to run them.

| Test type | What is tested | Location |
| --- | --- | --- |
| Unit tests | CSV parsing and automatic categorization (`CsvImportServiceTest`), dashboard summary calculations with mocked repositories (`SummaryServiceTest`) | `src/test/.../Service` |
| Repository integration tests | Transaction queries by user and date range against the H2 database | `src/test/.../Repository` |
| API integration tests | REST endpoints through the full Spring context with MockMvc: transaction CRUD and ownership checks, authentication and invalid tokens, data isolation between users, dashboard layout saving, family creation/joining/leaving, public Swagger documentation | `src/test/.../Controller/api` |
| Smoke test | The application context starts | `FinanceBackendApplicationTests` |

The tests are run automatically by GitHub Actions ([ci.yml](.github/workflows/ci.yml)) on every push and pull request.

## Getting started

### Prerequisites

* Java 17 (JDK)
* PostgreSQL (for running the application locally; not needed for the tests)

### 1. Clone the repository

```bash
git clone https://github.com/CodeBuaters/Finance-BackEnd.git
cd Finance-BackEnd
```

### 2. Create a database

```sql
CREATE DATABASE finsight;
```

Hibernate creates and updates the tables automatically (`ddl-auto=update`). `schema.sql` contains the same schema as SQL.

### 3. Configure environment variables

The application reads the database connection and the JWT signing secret from environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/finsight
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your-password
export JWT_SECRET=a-random-secret-that-is-at-least-32-characters-long
```

Alternatively, values can be put in `src/main/resources/application-local.properties`, which is git-ignored and imported automatically.

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The backend starts at http://localhost:8080 and Swagger UI is at http://localhost:8080/swagger-ui/index.html.

### Commands

```bash
./mvnw spring-boot:run                       # Start the application
./mvnw test                                  # Run all tests
./mvnw test -Dtest=TransactionCrudIntegrationTest   # Run a single test class
./mvnw package                               # Run the tests and build target/finance-backend-0.0.1-SNAPSHOT.jar
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

### Deployment

The application is deployed to CSC Rahti as a container built from the `Dockerfile`. In Rahti, the `rahti` Spring profile is used (`application-rahti.properties`), and the database connection is given with the `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables together with `JWT_SECRET`. The PostgreSQL database is defined in `postgres.yaml`.

## Data model

The data is stored in a PostgreSQL database. The application has five entities:

* **User** – an application user. A user can belong to at most one family and stores their dashboard layout as JSON.
* **Transaction** – an income, expense or transfer of a user. A transaction can have a category.
* **Category** – used to classify transactions and budgets. A category is either a shared default category (no user) or a user's own category.
* **Budget** – a user's monthly spending limit for one category. A user can have only one budget per category per month.
* **Family** – a group of users who share their dashboard. Users join a family with its unique invite code.

```mermaid
erDiagram
    FAMILY |o--o{ USER : contains
    USER ||--o{ TRANSACTION : owns
    USER |o--o{ CATEGORY : creates
    USER ||--o{ BUDGET : owns
    CATEGORY |o--o{ TRANSACTION : categorizes
    CATEGORY ||--o{ BUDGET : has

    USER {
        Long id PK
        String username UK
        String firstName
        String lastName
        String email UK
        String passwordHash
        LocalDateTime createdAt
        String dashboardLayout
        Long family_id FK
    }

    FAMILY {
        Long id PK
        String name
        String code UK
    }

    TRANSACTION {
        Long id PK
        BigDecimal amount
        LocalDate transactionDate
        String merchant
        String description
        TransactionType transactionType
        Long category_id FK
        Long user_id FK
    }

    CATEGORY {
        Long id PK
        String name
        Long user_id FK
    }

    BUDGET {
        Long id PK
        Long category_id FK
        BigDecimal amount
        String budget_month
        Long user_id FK
    }
```

`TransactionType` is one of `INCOME`, `EXPENSE` or `TRANSFER`, and `budget_month` is in the format `YYYY-MM`. The full description of the tables, their columns and constraints is in [DATA_MODEL.md](DATA_MODEL.md).

## Project structure

```text
src/main/java/com/example/finance/finance_backend
├── Config       # JWT authentication filter, OpenAPI config, categorization rules
├── Controller   # REST controllers (api/) and Thymeleaf page controllers
├── Dto          # Response objects
├── Model        # JPA entities
├── Repository   # Spring Data JPA repositories
├── Request      # Request bodies with validation
├── Service      # Business logic (transactions, CSV import, budgets, dashboard, JWT, ...)
└── SecurityConfig.java
```

## Development workflow

* Create feature branches from `develop`.
* Open a pull request to `develop` and get it reviewed before merging.
* `develop` is merged to `main` for releases.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
