# AgriSupply – Real-Time Fertilizer Availability and Farmer Management System

AgriSupply helps farmers check fertilizer availability and submit fertilizer
requests, while administrators manage farmers, fertilizer inventory, requests,
and dashboard counts from one web application.

## Technology stack

- Frontend: HTML, CSS, JavaScript, Bootstrap 5
- Backend: Java 21, Spring Boot 3.4.5, Spring Data JPA / Hibernate
- Database: MySQL 8.4
- API: REST API (JSON)
- Tools: VS Code, Postman, Git, GitHub

## Project structure

```text
AgriSupply/
├── frontend/          # 5 pages: index, dashboard, farmers, fertilizers, requests
│   ├── css/style.css
│   └── js/            # api.js (base URL) + one script per page
├── backend/           # Spring Boot application (com.agrisupply)
│   └── src/main/java/com/agrisupply/
│       ├── farmer/  fertilizer/  request/  dashboard/  common/  config/
├── docs/
│   ├── api-contract.md      # full API documentation
│   └── testing-results.md   # end-to-end test results
├── run-backend.ps1    # start backend on http://localhost:8081
├── run-frontend.ps1   # start frontend on http://localhost:8000
└── verify.ps1         # check health + dashboard + lists
```

## Setup (Windows)

Prerequisites: Java 21, MySQL 8.4 (service `MySQL84`), Python 3 (for the
frontend static server).

1. Make sure MySQL is running and the database exists (the backend also
   creates it automatically on first start):

   ```sql
   CREATE DATABASE IF NOT EXISTS agrisupply_db;
   ```

2. Set the database password as an environment variable. **Never** put the
   password in source code or share it in chat:

   ```powershell
   $env:DB_PASSWORD = "your-mysql-password"
   ```

   Optional overrides: `DB_URL`, `DB_USERNAME` (default `root`),
   `SERVER_PORT` (default `8081`), `FRONTEND_ORIGINS`
   (default `http://localhost:8000,http://127.0.0.1:8000`).

3. Start the backend (PowerShell, from the project root):

   ```powershell
   .\run-backend.ps1
   ```

   If `DB_PASSWORD` is not set, the script asks for it securely.
   Check: <http://localhost:8081/api/health>

4. Start the frontend in a second PowerShell window:

   ```powershell
   .\run-frontend.ps1
   ```

   Open: <http://localhost:8000>

5. Verify everything is connected:

   ```powershell
   .\verify.ps1
   ```

## Main modules

1. **Farmer Management** – add, view, update, delete farmers; 10-digit phone
   validation and duplicate-phone checking.
2. **Fertilizer Management** – add, view, update, delete fertilizers;
   low-stock detection (`availableQuantity <= minimumStockLevel`).
3. **Fertilizer Request Management** – create requests, approve (stock is
   deducted automatically, exactly once) or reject with a reason.
4. **Admin Dashboard** – total farmers/fertilizers/requests, pending,
   approved, rejected, and low-stock counts.

## API summary

Base URL: `http://localhost:8081` — full details in
[docs/api-contract.md](docs/api-contract.md).

| Method | Endpoint |
|---|---|
| GET | `/api/health` |
| POST / GET | `/api/farmers` |
| GET / PUT / DELETE | `/api/farmers/{id}` |
| POST / GET | `/api/fertilizers` |
| GET / PUT / DELETE | `/api/fertilizers/{id}` |
| GET | `/api/fertilizers/low-stock` |
| POST / GET | `/api/requests` |
| GET | `/api/requests/{id}` |
| PUT | `/api/requests/{id}/approve` |
| PUT | `/api/requests/{id}/reject` |
| GET | `/api/dashboard/summary` |

Every response uses the envelope `{ "success": true, "message": "...", "data": ... }`.

## Running tests

```powershell
cd backend
.\mvnw.cmd test
```

Integration tests run against an in-memory H2 database, so MySQL and the real
password are not needed for tests. See
[docs/testing-results.md](docs/testing-results.md).

## Team structure

- Member 1 (Hariharapandiyan S): Team leader – architecture, backend,
  integration, testing
- Members 2–3: Frontend development
- Member 4: Implementation support and documentation

## Repository

https://github.com/CodeWithHari-7/AgriSupply
