import { logger } from '../utils/logger.js';

export function requestLogger(req, res, next) {
  const start = Date.now();
  res.on('finish', () => {
    const ms = Date.now() - start;
    const userId = req.user?._id?.toString?.() || '-';
    logger.req(req.method, req.originalUrl || req.url, res.statusCode, ms, userId);
  });
  next();
}
