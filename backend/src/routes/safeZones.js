import { Router } from 'express';
import { SafeZone } from '../models/SafeZone.js';
import { logger } from '../utils/logger.js';

const router = Router();

router.get('/safe-zones', async (req, res) => {
  try {
    const { lat, lng, limit = 50, type } = req.query;
    const filter = { isActive: true };
    if (type) filter.type = type;
    let query = SafeZone.find(filter).lean();
    if (lat != null && lng != null) {
      const latN = Number(lat);
      const lngN = Number(lng);
      if (!Number.isNaN(latN) && !Number.isNaN(lngN)) {
        filter.lat = { $gte: latN - 0.5, $lte: latN + 0.5 };
        filter.lng = { $gte: lngN - 0.5, $lte: lngN + 0.5 };
      }
    }
    const zones = await SafeZone.find(filter).limit(Number(limit) || 50).lean();
    logger.info('GET /safe-zones', { count: zones.length });
    res.json({ safeZones: zones.map((z) => ({ id: z._id, name: z.name, type: z.type, address: z.address, lat: z.lat, lng: z.lng, phone: z.phone })) });
  } catch (err) {
    logger.error('safe-zones error', { error: err.message });
    res.status(500).json({ error: 'Failed to fetch safe zones' });
  }
});

export default router;
