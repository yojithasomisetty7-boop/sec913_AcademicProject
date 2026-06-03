import os
import asyncio
from typing import Any

import httpx
from fastapi import FastAPI, HTTPException, Request
from fastapi.middleware.cors import CORSMiddleware

SPRING_URL = os.getenv("SPRING_URL", "http://localhost:8081")
NODE_URL = os.getenv("NODE_URL", "http://localhost:8090")

app = FastAPI(title="Customer Support Ticketing Portal Gateway", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=os.getenv("CORS_ORIGIN", "http://localhost:5173,http://127.0.0.1:5173").split(","),
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


async def proxy(method: str, url: str, request: Request | None = None, body: Any | None = None):
    params = dict(request.query_params) if request else None
    payload = body if body is not None else (await request.json() if request and method in {"POST", "PUT", "PATCH"} else None)
    async with httpx.AsyncClient(timeout=20) as client:
        response = await client.request(method, url, params=params, json=payload)
    if response.status_code >= 400:
        raise HTTPException(status_code=response.status_code, detail=response.json())
    return response.json() if response.content else None


@app.get("/health")
async def health():
    return {"message": "API gateway running"}


@app.api_route("/api/auth/{path:path}", methods=["GET", "POST", "PUT", "DELETE"])
async def auth_proxy(path: str, request: Request):
    return await proxy(request.method, f"{SPRING_URL}/api/auth/{path}", request)


@app.api_route("/api/tickets", methods=["GET", "POST"])
async def tickets_proxy(request: Request):
    return await proxy(request.method, f"{SPRING_URL}/api/tickets", request)


@app.api_route("/api/tickets/{ticket_id}", methods=["GET", "PUT", "DELETE"])
async def ticket_proxy(ticket_id: int, request: Request):
    return await proxy(request.method, f"{SPRING_URL}/api/tickets/{ticket_id}", request)


@app.get("/api/ticket-statuses")
async def statuses_proxy(request: Request):
    return await proxy("GET", f"{SPRING_URL}/api/ticket-statuses", request)


@app.api_route("/api/conversations", methods=["GET", "POST", "PUT", "DELETE"])
@app.api_route("/api/conversations/{path:path}", methods=["GET", "POST", "PUT", "DELETE"])
async def conversations_proxy(request: Request, path: str = ""):
    suffix = f"/{path}" if path else ""
    return await proxy(request.method, f"{NODE_URL}/api/conversations{suffix}", request)


@app.api_route("/api/logs", methods=["GET", "POST"])
async def logs_proxy(request: Request):
    return await proxy(request.method, f"{NODE_URL}/api/logs", request)


@app.api_route("/api/embeddings", methods=["GET", "POST"])
async def embeddings_proxy(request: Request):
    return await proxy(request.method, f"{NODE_URL}/api/embeddings", request)


@app.post("/api/search/semantic")
async def semantic_search(request: Request):
    return await proxy("POST", f"{NODE_URL}/api/search/semantic", request)


@app.get("/api/tickets/{ticket_id}/full")
async def full_ticket(ticket_id: int):
    async with httpx.AsyncClient(timeout=20) as client:
        ticket_request = client.get(f"{SPRING_URL}/api/tickets/{ticket_id}")
        conversation_request = client.get(f"{NODE_URL}/api/conversations/{ticket_id}")
        logs_request = client.get(f"{NODE_URL}/api/logs", params={"ticketId": ticket_id})
        responses = await asyncio.gather(ticket_request, conversation_request, logs_request)
    ticket, conversation, logs = responses
    if ticket.status_code >= 400:
        raise HTTPException(status_code=ticket.status_code, detail=ticket.json())
    return {
        "ticket": ticket.json(),
        "conversation": conversation.json() if conversation.status_code < 400 else {"messages": []},
        "logs": logs.json() if logs.status_code < 400 else [],
    }
