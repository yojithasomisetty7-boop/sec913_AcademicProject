import express from 'express';
import TicketEmbedding from '../models/TicketEmbedding.js';
import { cosineSimilarity, createEmbedding } from '../services/embeddingService.js';

const router = express.Router();

router.post('/semantic', async (req, res) => {
  const { query, limit = 5 } = req.body;
  if (!query) {
    return res.status(400).json({ message: 'query is required' });
  }
  const queryVector = createEmbedding(query);
  const embeddings = await TicketEmbedding.find();
  const results = embeddings
    .map((embedding) => ({
      ticketId: embedding.ticketId,
      title: embedding.title,
      category: embedding.category,
      text: embedding.text,
      score: Number(cosineSimilarity(queryVector, embedding.vector).toFixed(4)),
    }))
    .sort((left, right) => right.score - left.score)
    .slice(0, Number(limit));
  return res.json({ query, results });
});

export default router;
