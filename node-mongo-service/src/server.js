import cors from 'cors';
import dotenv from 'dotenv';
import express from 'express';
import mongoose from 'mongoose';
import morgan from 'morgan';
import conversationRoutes from './routes/conversations.js';
import embeddingRoutes from './routes/embeddings.js';
import logRoutes from './routes/logs.js';
import searchRoutes from './routes/search.js';

dotenv.config();

const app = express();
const port = process.env.PORT || 8090;

app.use(cors({ origin: process.env.CORS_ORIGIN?.split(',') || '*' }));
app.use(express.json({ limit: '1mb' }));
app.use(morgan('dev'));

app.get('/health', (_req, res) => res.json({ message: 'Mongo service running' }));
app.use('/api/conversations', conversationRoutes);
app.use('/api/logs', logRoutes);
app.use('/api/embeddings', embeddingRoutes);
app.use('/api/search', searchRoutes);

const mongoUri = process.env.MONGO_URI || 'mongodb://localhost:27017/customer_support_nosql';

mongoose
  .connect(mongoUri)
  .then(() => {
    app.listen(port, () => console.log(`Mongo service listening on ${port}`));
  })
  .catch((error) => {
    console.error('MongoDB connection failed', error);
    process.exit(1);
  });
