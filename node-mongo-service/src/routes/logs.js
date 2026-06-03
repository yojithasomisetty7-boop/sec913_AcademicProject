import express from 'express';
import TicketLog from '../models/TicketLog.js';

const router = express.Router();

router.get('/', async (req, res) => {
  const filter = req.query.ticketId ? { ticketId: Number(req.query.ticketId) } : {};
  const logs = await TicketLog.find(filter).sort({ createdAt: -1 }).limit(100);
  res.json(logs);
});

router.post('/', async (req, res) => {
  const { ticketId, level = 'INFO', event, metadata = {} } = req.body;
  if (!ticketId || !event) {
    return res.status(400).json({ message: 'ticketId and event are required' });
  }
  const log = await TicketLog.create({ ticketId, level, event, metadata });
  return res.status(201).json(log);
});

export default router;
