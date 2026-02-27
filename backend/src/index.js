import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import { connectDB } from './config/db.js';
import { initializeFirebase } from './config/firebase.js';
import { requestLogger } from './middleware/requestLogger.js';
import { logger } from './utils/logger.js';
import authRoutes from './routes/auth.js';
import membersRoutes from './routes/members.js';
import sosRoutes from './routes/sos.js';
import safeZonesRoutes from './routes/safeZones.js';
import emergencyRoutes from './routes/emergency.js';
import volunteersRoutes from './routes/volunteers.js';

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());
app.use(morgan('dev'));
app.use(requestLogger);

app.get('/health', (req, res) => res.json({ status: 'ok' }));

app.use(authRoutes);
// Public routes (no auth) – must be mounted before any router that uses authMiddleware globally
app.use(safeZonesRoutes);
app.use(emergencyRoutes);
app.use(membersRoutes);
app.use(sosRoutes);
app.use(volunteersRoutes);

app.use((err, req, res, next) => {
  logger.error('Unhandled error', { error: err.message, stack: err.stack });
  res.status(500).json({ error: 'Internal server error' });
});

async function start() {
  await connectDB();
  initializeFirebase();
  app.listen(PORT, () => {
    logger.info(`BioShield backend running on http://localhost:${PORT}`, { port: PORT });
  });
}

start().catch((e) => {
  console.error('Startup failed:', e);
  process.exit(1);
});
