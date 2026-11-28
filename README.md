# MetroOps360 — Metro Operations & Access Management System

MetroOps360 is an enterprise-grade full-stack Java and Angular application designed to manage metro operational records, station assets, and strict station-level role-based access control (RBAC).

---

## 1. Architectural Overview

```
                                  ┌───────────────────────────┐
                                  │      Angular 21 SPA       │
                                  │   (http://localhost:4200) │
                                  └─────────────┬─────────────┘
                                                │ REST / JWT (Bearer)
                                                ▼
                                  ┌───────────────────────────┐
                                  │    Spring Boot Backend    │
                                  │   (http://localhost:8080) │
                                  ├───────────────────────────┤
                                  │  - SecurityFilterChain    │
                                  │  - JwtAuthenticationFilter│
                                  │  - GlobalExceptionHandler │
                                  │  - Station Access Policy  │
                                  │  - Spring Data JPA        │
                                  └─────────────┬─────────────┘
                                                │ JDBC (Port 5432)
                                                ▼
                                  ┌───────────────────────────┐
                                  │     PostgreSQL Database   │
                                  │        (metroops360)      │
                                  │  - users                  │
                                  │  - stations               │
                                  │  - metro_records          │
                                  └───────────────────────────┘
```

---

## 2. Station-Level Authorization Policy Matrix

| Action | HTTP Endpoint | ADMIN | OPERATOR (Same Station) | OPERATOR (Cross Station) | Unauthenticated |
|---|---|---|---|---|---|
| **Login** | `POST /api/auth/login` | Allowed | Allowed | Allowed | Allowed |
| **Get Profile** | `GET /api/users/me` | Allowed | Allowed | Allowed | 401 Unauthorized |
| **List Users** | `GET /api/users` | Allowed | 403 Forbidden | 403 Forbidden | 401 Unauthorized |
| **List Stations** | `GET /api/stations` | Allowed | Allowed | Allowed | 401 Unauthorized |
| **Search / Page Records**| `GET /api/records` | Allowed | Allowed | Allowed | 401 Unauthorized |
| **Get Record by ID** | `GET /api/records/{id}` | Allowed | Allowed | Allowed | 401 Unauthorized |
| **Create Record** | `POST /api/records` | Any Station | Assigned Station Only | 403 Forbidden | 401 Unauthorized |
| **Update Record** | `PUT /api/records/{id}` | Any Record | Assigned Station Only | 403 Forbidden | 401 Unauthorized |
| **Delete Record** | `DELETE /api/records/{id}` | Any Record | Assigned Station Only | 403 Forbidden | 401 Unauthorized |

---

## 3. Seed Users & Development Credentials

| Username | Password | Role | Assigned Station | Access Scope |
|---|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | *(Unassigned)* | Unrestricted across all metro stations |
| `operator1` | `operator123` | `OPERATOR` | `AMEERPET` | Can manage only Ameerpet records |
| `operator2` | `operator123` | `OPERATOR` | `MIYAPUR` | Can manage only Miyapur records |

---

## 4. How to Run Locally

### Option A: Standard Local Setup

#### Step 1: PostgreSQL Database
Ensure PostgreSQL is running locally on port 5432 with database `metroops360`. Run the migration script if starting from scratch:
```bash
psql -U postgres -d metroops360 -f ./database/V1__init_schema_and_seed.sql
```

#### Step 2: Spring Boot Backend
Navigate to `./demo` and start the application:
```bash
cd demo
./mvnw spring-boot:run
```
Backend will start on `http://localhost:8080`.

#### Step 3: Angular Frontend
Navigate to `./metroops360-ui` and launch the development server:
```bash
cd metroops360-ui
npm install
npm start
```
Frontend will be available at `http://localhost:4200`.

---

### Option B: Docker Compose (One-Click)

Run the entire stack (PostgreSQL, Spring Boot Backend, Angular Frontend) in isolated containers:
```bash
docker-compose up --build
```
Access the application at:
* **Frontend Web App**: `http://localhost:4200`
* **Backend REST API**: `http://localhost:8080`
* **PostgreSQL Database**: `localhost:5432`

---

## 5. Running Automated Tests

The backend includes comprehensive JUnit 5 and Mockito unit tests, as well as MockMvc integration tests verifying all 7 deletion scenarios, cross-station security rules, and pagination:

```bash
cd demo
./mvnw test
```

### Verified Test Scenarios (17/17 Passed):
1. `adminCanDeleteAmeerpetRecord`: ADMIN deletes Ameerpet record -> 204 No Content.
2. `adminCanDeleteMiyapurRecord`: ADMIN deletes Miyapur record -> 204 No Content.
3. `ameerpetOperatorCanDeleteAmeerpetRecord`: Ameerpet operator deletes Ameerpet record -> 204 No Content.
4. `ameerpetOperatorCannotDeleteMiyapurRecord`: Ameerpet operator attempting Miyapur record -> 403 Forbidden.
5. `miyapurOperatorCannotDeleteAmeerpetRecord`: Miyapur operator attempting Ameerpet record -> 403 Forbidden.
6. `deleteNonExistentRecordThrowsNotFound`: Nonexistent ID -> 404 Not Found.
7. `unauthenticatedUserThrowsAccessDenied`: Unauthenticated call -> 401/403.
8. `adminCanCreateRecord`: ADMIN can create records across all stations.
9. `operatorCannotCreateRecordForAnotherStation`: Cross-station creation rejected with 403.
10. `searchRecordsReturnsPagedResponse`: Dynamic criteria search with pagination and sorting.
11. `updateRecordReturnsMetroRecordResponse`: DTO boundary preservation.
12. `unauthenticatedRequestRejected`: Integration test verifying filter security.
13. `adminLoginSucceeds`: Integration test verifying JWT token generation.
14. `createRecordValidationFailureReturns400`: Jakarta Bean Validation error payload test.
15. `operatorCannotDeleteOtherStationRecord`: Integration test verifying 403 Forbidden on DELETE.
16. `searchRecordsWithPaginationSucceeds`: Integration test verifying criteria pagination.
17. `contextLoads`: Spring Boot context integrity test.

---

## 6. Postman API Testing

Import `./postman/MetroOps360.postman_collection.json` into Postman.

The collection features automatic JWT token capture scripts that save `adminToken`, `operator1Token`, and `operator2Token` directly into collection variables upon logging in.

---

## 7. Technical Interview Preparation Guide

### 1. What problem does the station-level access control solve?
In multi-tenant or multi-facility applications like metro operations, users should only be authorized to view or mutate assets belonging to their physical domain. Allowing an operator from one station to modify records from another compromises operational integrity and accountability.

### 2. Why is authorization enforced in the service layer instead of only at the controller?
Controller-level `@PreAuthorize` verifies coarse-grained role membership (e.g. `ADMIN` or `OPERATOR`). Fine-grained data ownership checks (comparing `user.getStationCode()` with `record.getStationCode()`) require loading the record from the database. Placing this check in the `@Transactional` service layer ensures business rules are enforced regardless of which controller, scheduled task, or message listener triggers the service.

### 3. How does the Global Exception Handler handle security exceptions?
Spring Security throws `AccessDeniedException` (and its subclass `AuthorizationDeniedException`). The `GlobalExceptionHandler` intercepts `AccessDeniedException`, logs the attempt, and returns a clean HTTP 403 Forbidden JSON payload without leaking internal SQL or stack traces.

### 4. Why use Spring Data JPA `Specification` over native queries for search?
Specifications build type-safe criteria queries dynamically. If a parameter (like `recordName` or `stationCode`) is null, it is excluded from the generated SQL query. This avoids SQL dialect issues (such as PostgreSQL's `lower(bytea)` type inference bug) and eliminates SQL injection risks.
