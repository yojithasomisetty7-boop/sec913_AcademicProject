import mongoose from 'mongoose';

const TicketLogSchema = new mongoose.Schema(
  {
    ticketId: { type: Number, required: true, index: true },
    level: { type: String, enum: ['INFO', 'WARN', 'ERROR'], default: 'INFO' },
    event: { type: String, required: true, trim: true },
    metadata: { type: mongoose.Schema.Types.Mixed, default: {} },
  },
  { timestamps: true, collection: 'ticket_logs' },
);

export default mongoose.model('TicketLog', TicketLogSchema);
