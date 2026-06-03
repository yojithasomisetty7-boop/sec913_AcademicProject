import express from 'express';
import TicketEmbedding from '../models/TicketEmbedding.js';
import { createEmbedding } from '../services/embeddingService.js';

const router = express.Router();

router.get('/', async (_req, res) => {
  const embeddings = await TicketEmbedding.find().sort({ updatedAt: -1 });
  res.json(embeddings);
});

router.post('/', async (req, res) => {
  const { ticketId, title, category, text } = req.body;
  if (!ticketId || !title || !category || !text) {
    return res.status(400).json({ message: 'ticketId, title, category, and text are required' });
  }

  const payload = {
    ticketId,
    title,
    category,
    text,
    vector: createEmbedding(`${title} ${category} ${text}`),
  };
  const embedding = await TicketEmbedding.findOneAndUpdate({ ticketId }, payload, { upsert: true, new: true });
  return res.status(201).json(embedding);
});

export default router;
