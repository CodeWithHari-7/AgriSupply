# AgriSupply – Testing Results

## Automated integration tests

`backend/src/test/java/com/agrisupply/AgriSupplyIntegrationTests.java`
runs the full workflow against an in-memory H2 database (no MySQL password
needed) and is executed by GitHub Actions on every push to `development`
and `main` (`.github/workflows/ci.yml`).

Covered cases:

| # | Case | Expected |
|---|---|---|
| 1 | GET /api/health | 200, status UP |
| 2 | Register farmer | 201 |
| 3 | Duplicate phone number | 409 |
| 4 | Invalid phone number | 400 |
| 5 | View + update farmer | 200 |
| 6 | Missing farmer | 404 |
| 7 | Add fertilizer, view availability | 201 / 200 |
| 8 | Request with missing farmer / fertilizer | 404 |
| 9 | Create request | 201, PENDING |
| 10 | Approve request | 200, APPROVED, stock 15 → 10 |
| 11 | Repeated approval | 409, stock unchanged |
| 12 | Low-stock detection (10 ≤ minimum 10) | listed |
| 13 | Approve with insufficient stock | 409 |
| 14 | Reject with blank reason | 400 |
| 15 | Reject with reason | 200, REJECTED |
| 16 | Dashboard counts | 1 farmer, 1 fertilizer, 2 requests, 1 approved, 1 rejected, 0 pending, 1 low-stock |

Frontend JavaScript files are syntax-checked with `node --check` in CI.

## Manual verification (local)

1. Start MySQL84, run `.\run-backend.ps1`, then `.\run-frontend.ps1`.
2. Run `.\verify.ps1` – health, dashboard, farmers, fertilizers,
   low-stock, requests and the frontend page should all report OK.
3. Open http://localhost:8000 and walk through Dashboard → Farmers →
   Fertilizers → Requests (add / edit / delete / approve / reject).

## Screenshots

Add final screenshots of the five pages (home, dashboard, farmers,
fertilizers, requests) into `docs/screenshots/` after the manual run.
