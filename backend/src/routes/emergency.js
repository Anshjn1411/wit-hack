import { Router } from 'express';
import { EmergencyContact } from '../models/EmergencyContact.js';
import { logger } from '../utils/logger.js';

const router = Router();

router.get('/emergency-contacts', async (req, res) => {
  try {
    const contacts = await EmergencyContact.find({}).lean();
    logger.info('GET /emergency-contacts', { count: contacts.length });
    res.json({
      contacts: contacts.map((c) => ({
        id: c._id,
        name: c.name,
        number: c.number,
        type: c.type,
        countryCode: c.countryCode,
        description: c.description,
      })),
    });
  } catch (err) {
    logger.error('emergency-contacts error', { error: err.message });
    res.status(500).json({ error: 'Failed to fetch emergency contacts' });
  }
});

export default router;
