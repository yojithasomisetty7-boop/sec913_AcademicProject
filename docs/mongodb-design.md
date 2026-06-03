# MongoDB Design

The Node.js service stores flexible support data that does not fit the relational ticket core.

## Collections

- `ticket_conversations`: ticket thread messages, sender metadata, timestamps.
- `ticket_logs`: operational events such as created, indexed, escalated, or failed notifications.
- `ticket_embeddings`: ticket text plus a deterministic embedding vector used for local cosine similarity search.

## Semantic Search Flow

1. The frontend or gateway posts ticket text to `POST /api/embeddings`.
2. Node.js creates a normalized vector with `createEmbedding`.
3. `POST /api/search/semantic` embeds the query.
4. The service ranks all stored vectors with cosine similarity.

This implementation is local and deterministic, so it works without paid model keys. It can be replaced later with OpenAI embeddings or MongoDB Atlas Vector Search while keeping the same API shape.
