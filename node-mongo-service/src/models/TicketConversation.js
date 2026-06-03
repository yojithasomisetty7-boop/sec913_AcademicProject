import mongoose from 'mongoose';

const MessageSchema = new mongoose.Schema(
  {
    senderType: { type: String, enum: ['CUSTOMER', 'AGENT', 'SYSTEM'], required: true },
    senderName: { type: String, required: true, trim: true },
    message: { type: String, required: true, trim: true },
    createdAt: { type: Date, default: Date.now },
  },
  { _id: true },
);

const TicketConversationSchema = new mongoose.Schema(
  {
    ticketId: { type: Number, required: true, index: true, unique: true },
    subject: { type: String, required: true, trim: true },
    messages: { type: [MessageSchema], default: [] },
  },
  { timestamps: true, collection: 'ticket_conversations' },
);

export default mongoose.model('TicketConversation', TicketConversationSchema);
