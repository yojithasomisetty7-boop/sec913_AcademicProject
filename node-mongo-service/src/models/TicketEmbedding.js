import mongoose from 'mongoose';

const TicketEmbeddingSchema = new mongoose.Schema(
  {
    ticketId: { type: Number, required: true, index: true, unique: true },
    title: { type: String, required: true, trim: true },
    category: { type: String, required: true, trim: true },
    text: { type: String, required: true, trim: true },
    vector: { type: [Number], required: true },
  },
  { timestamps: true, collection: 'ticket_embeddings' },
);

export default mongoose.model('TicketEmbedding', TicketEmbeddingSchema);
