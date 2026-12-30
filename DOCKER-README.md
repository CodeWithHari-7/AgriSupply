# AgriSupply Docker — run locally (no GitHub Actions needed)

## Files
Put `docker-compose.yml` in the AgriSupply project root (next to `backend/` and `frontend/`).
Copy `.env.example` to `.env` in the same folder and set your own `DB_PASSWORD`.
Never commit the real `.env` to GitHub.

## Run (PowerShell, project root)
```powershell
docker compose up --build
```
Wait until backend logs show `Started AgriSupplyApplication`, then open:
- Frontend: http://localhost:8000
- Backend health: http://localhost:8081/api/health

## Stop
```powershell
docker compose down
```
Data stays in the `agrisupply-mysql-data` volume. To delete data too: `docker compose down -v`.

## Push images to Docker Hub manually (optional)
```powershell
docker login
docker build -t <your-dockerhub-username>/agrisupply-backend:latest ./backend
docker build -t <your-dockerhub-username>/agrisupply-frontend:latest ./frontend
docker push <your-dockerhub-username>/agrisupply-backend:latest
docker push <your-dockerhub-username>/agrisupply-frontend:latest
```

## GitHub Actions note
The `docker-publish.yml` workflow and Docker Hub secrets are already in the repo.
Runs were stuck in Queued on 31 Dec 2026 (account-side runner delay), so local
Docker above is the immediate way to build and run everything.
