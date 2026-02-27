import { Router } from 'express';
import { Volunteer } from '../models/Volunteer.js';
import { authMiddleware } from '../middleware/auth.js';
import { logger } from '../utils/logger.js';

const router = Router();

router.post('/volunteers/register', authMiddleware, async (req, res) => {
  try {
    const { name, phone, fcmToken } = req.body;
    const userId = req.user._id;
    const existing = await Volunteer.findOne({ userId });
    
    logger.info('Volunteer register request', {
      userId: userId.toString(),
      userName: req.user.name,
      hasFcmToken: !!fcmToken,
      fcmTokenLength: fcmToken?.length || 0,
      isUpdate: !!existing
    });
    
    if (existing) {
      // Already registered - update FCM token and ensure availability
      const updateData = { isAvailable: true };
      if (fcmToken) updateData.fcmToken = fcmToken;
      if (name) updateData.name = name;
      if (phone) updateData.phone = phone;
      
      const updated = await Volunteer.findOneAndUpdate(
        { userId },
        updateData,
        { new: true }
      );
      logger.info('Volunteer updated (already registered)', { 
        userId: userId.toString(), 
        volunteerId: updated._id.toString(),
        fcmTokenUpdated: !!fcmToken,
        fcmTokenStored: !!updated.fcmToken,
        isAvailable: updated.isAvailable
      });
      return res.json({ 
        id: String(updated._id), 
        name: updated.name, 
        phone: updated.phone, 
        isAvailable: updated.isAvailable 
      });
    }
    
    // New registration
    const volunteer = await Volunteer.create({
      userId,
      name: name || req.user.name,
      phone: phone || req.user.phone,
      isAvailable: true,
      fcmToken: fcmToken || null,
    });
    logger.info('Volunteer registered', { 
      userId: userId.toString(), 
      volunteerId: volunteer._id.toString(),
      hasFcmToken: !!volunteer.fcmToken,
      isAvailable: volunteer.isAvailable
    });
    res.status(201).json({ id: String(volunteer._id), name: volunteer.name, phone: volunteer.phone, isAvailable: volunteer.isAvailable });
  } catch (err) {
    logger.error('volunteers/register error', { error: err.message });
    res.status(500).json({ error: 'Failed to register as volunteer' });
  }
});

router.put('/volunteers/me/availability', authMiddleware, async (req, res) => {
  try {
    const { isAvailable } = req.body;
    const volunteer = await Volunteer.findOneAndUpdate(
      { userId: req.user._id },
      { isAvailable: Boolean(isAvailable) },
      { new: true }
    );
    if (!volunteer) return res.status(404).json({ error: 'Not registered as volunteer' });
    res.json({ isAvailable: volunteer.isAvailable });
  } catch (err) {
    logger.error('volunteers/availability error', { error: err.message });
    res.status(500).json({ error: 'Failed to update availability' });
  }
});

router.get('/volunteers/nearby', authMiddleware, async (req, res) => {
  try {
    const { lat, lng, limit = 20 } = req.query;
    const latN = Number(lat);
    const lngN = Number(lng);
    const hasLocation = !Number.isNaN(latN) && !Number.isNaN(lngN);
    
    // Fetch all available volunteers (not just those with location data)
    const volunteers = await Volunteer.find({ isAvailable: true })
      .select('name phone isAvailable lastLat lastLng lastLocationAt')
      .limit(Number(limit) || 20)
      .lean();
    
    const withDist = volunteers.map((v) => {
      const result = { 
        id: String(v._id), 
        name: v.name, 
        phone: v.phone, 
        isAvailable: v.isAvailable 
      };
      
      // Calculate distance only if volunteer has location AND user provided location
      if (hasLocation && v.lastLat != null && v.lastLng != null) {
        const hoursSinceLocation = v.lastLocationAt 
          ? (Date.now() - new Date(v.lastLocationAt).getTime()) / (1000 * 60 * 60)
          : 999;
        
        // Only include distance if location is less than 24 hours old
        if (hoursSinceLocation < 24) {
          const d = Math.hypot((v.lastLat - latN) * 111, (v.lastLng - lngN) * 111);
          result.distanceKm = Math.round(d * 10) / 10;
        }
      }
      
      return result;
    });
    
    // Sort: volunteers with distance first (by distance), then those without distance
    if (hasLocation) {
      withDist.sort((a, b) => {
        if (a.distanceKm != null && b.distanceKm != null) {
          return a.distanceKm - b.distanceKm;
        }
        if (a.distanceKm != null) return -1;
        if (b.distanceKm != null) return 1;
        return 0;
      });
    }
    
    logger.info('GET /volunteers/nearby', { count: withDist.length, withLocation: withDist.filter(v => v.distanceKm != null).length });
    res.json({ volunteers: withDist });
  } catch (err) {
    logger.error('volunteers/nearby error', { error: err.message });
    res.status(500).json({ error: 'Failed to fetch volunteers' });
  }
});

export default router;
