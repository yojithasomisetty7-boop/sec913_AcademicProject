import express from 'express';
import TicketConversation from '../models/TicketConversation.js';

const router = express.Router();

router.get('/:ticketId', async (req, res) => {
  const conversation = await TicketConversation.findOne({ ticketId: Number(req.params.ticketId) });
  res.json(conversation || { ticketId: Number(req.params.ticketId), messages: [] });
});

router.post('/', async (req, res) => {
  const { ticketId, subject, senderType = 'CUSTOMER', senderName, message } = req.body;
  if (!ticketId || !subject || !senderName || !message) {
    return res.status(400).json({ message: 'ticketId, subject, senderName, and message are required' });
  }

  const conversation = await TicketConversation.findOneAndUpdate(
    { ticketId },
    {
      $setOnInsert: { ticketId, subject },
      $push: { messages: { senderType, senderName, message } },
    },
    { upsert: true, new: true },
  );
  return res.status(201).json(conversation);
});

export default router;
