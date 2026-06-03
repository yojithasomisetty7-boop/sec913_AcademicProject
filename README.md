# Customer Support Ticketing Portal

A full-stack customer support ticketing portal with React, Spring Boot, PostgreSQL, Node.js, MongoDB, FastAPI, and Docker.

## Project Structure

```text
CustomerSupportPortal/
  backend/                 Spring Boot SQL service
  frontend/frontend/       React + CSS frontend
  node-mongo-service/      Node.js MongoDB service
  fastapi-gateway/         FastAPI gateway
  docs/                    Schema and API notes
  docker-compose.yml       Full-stack local runtime
```

## Run With Docker

```bash
docker compose up --build
```

Services:

- Frontend: `http://localhost:3000`
- FastAPI gateway: `http://localhost:8000`
- Spring Boot SQL service: `http://localhost:8081`
- Node Mongo service: `http://localhost:8090`
- PostgreSQL: `localhost:5432`
- MongoDB: `localhost:27017`

## Run Locally Without Docker

Start PostgreSQL and MongoDB first.

Spring Boot:

```bash
cd backend
./mvnw spring-boot:run
```

Node Mongo service:

```bash
cd node-mongo-service
npm install
npm run dev
```

FastAPI gateway:

```bash
cd fastapi-gateway
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

Frontend:

```bash
cd frontend/frontend
npm install
npm run dev
```

## Main Gateway APIs

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/tickets`
- `POST /api/tickets`
- `GET /api/tickets/{id}`
- `PUT /api/tickets/{id}`
- `DELETE /api/tickets/{id}`
- `GET /api/ticket-statuses`
- `POST /api/conversations`
- `GET /api/conversations/{ticketId}`
- `POST /api/logs`
- `GET /api/logs?ticketId=1`
- `POST /api/embeddings`
- `POST /api/search/semantic`
- `GET /api/tickets/{id}/full`

## Semantic Search Examples

Create embeddings from ticket text, then search:

```bash
curl -X POST http://localhost:8000/api/search/semantic ^
  -H "Content-Type: application/json" ^
  -d "{\"query\":\"Payment failed issues\",\"limit\":5}"
```

```bash
curl -X POST http://localhost:8000/api/search/semantic ^
  -H "Content-Type: application/json" ^
  -d "{\"query\":\"Login access problems\",\"limit\":5}"
```
