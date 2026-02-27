import { Router } from 'express';
import { EmergencyMember } from '../models/EmergencyMember.js';
import { AlertHistory } from '../models/AlertHistory.js';
import { Volunteer } from '../models/Volunteer.js';
import { authMiddleware } from '../middleware/auth.js';
import { getMessaging } from '../config/firebase.js';
import { logger } from '../utils/logger.js';

const router = Router();
router.use(authMiddleware);

// POST /trigger-sos - body: lat, lng
router.post('/trigger-sos', async (req, res) => {
  try {
    const { lat, lng } = req.body;
    if (typeof lat !== 'number' || typeof lng !== 'number') {
      return res.status(400).json({ error: 'Valid lat and lng are required' });
    }

    const user = req.user;
    // Notify ALL emergency members across the system (not just this user's contacts)
    const members = await EmergencyMember.find({ fcmToken: { $ne: null } })
      .select('name fcmToken')
      .lean();
    const memberTokens = members.map((m) => m.fcmToken).filter(Boolean);

    // Also notify all available volunteers who have an FCM token registered
    // Exclude the SOS sender themselves (they shouldn't receive their own alert)
    const volunteers = await Volunteer.find({ 
      isAvailable: true, 
      fcmToken: { $ne: null },
      userId: { $ne: user._id } // Don't send SOS to the person who triggered it
    })
      .select('fcmToken userId name')
      .lean();
    const volunteerTokens = volunteers.map((v) => v.fcmToken).filter(Boolean);

    // Merge and de-duplicate all tokens (members + volunteers)
    const tokens = Array.from(new Set([...memberTokens, ...volunteerTokens]));
    
    logger.info('SOS token collection', {
      memberCount: members.length,
      memberTokensWithFcm: memberTokens.length,
      volunteerCount: volunteers.length,
      volunteerTokensWithFcm: volunteerTokens.length,
      totalUniqueTokens: tokens.length,
      volunteerNames: volunteers.map(v => v.name || 'unknown')
    });

    const mapsUrl = `https://www.google.com/maps?q=${lat},${lng}`;
    const timestamp = new Date().toISOString();
    const title = '🚨 Emergency Alert';
    const body = `${user.name} triggered SOS. Tap to view location.`;

    await AlertHistory.create({
      userId: user._id,
      location: { lat, lng },
      status: 'triggered',
    });
    logger.info('SOS triggered', {
      userId: user._id.toString(),
      userName: user.name,
      lat,
      lng,
      memberTokens: memberTokens.length,
      volunteerTokens: volunteerTokens.length,
      totalTokens: tokens.length,
      volunteerDetails: volunteers.map(v => ({
        id: String(v._id),
        name: v.name,
        hasToken: !!v.fcmToken
      }))
    });

    let fcmSent = 0;
    if (tokens.length > 0) {
      try {
        const messaging = getMessaging();
        const message = {
          notification: { title, body },
          data: {
            type: 'sos',
            userName: user.name,
            mapsUrl,
            timestamp,
            lat: String(lat),
            lng: String(lng),
          },
          android: {
            priority: 'high',
            notification: { channelId: 'sos_alerts', priority: 'max' },
          },
          tokens,
        };
        const response = await messaging.sendEachForMulticast(message);
        fcmSent = response.successCount;
        response.responses.forEach((r, i) => {
          if (!r.success && r.error) {
            console.warn('FCM send failed for token', i, r.error.message);
          }
        });
      } catch (fcmErr) {
        console.error('FCM error:', fcmErr);
        // Still return success; alert is stored
      }
    }

    res.json({
      ok: true,
      alertStored: true,
      notificationsSent: fcmSent,
      totalMembers: tokens.length,
    });
  } catch (err) {
    console.error('Trigger SOS error:', err);
    res.status(500).json({ error: 'Failed to trigger SOS' });
  }
});

// GET /alerts - optional: get alert history for user
router.get('/alerts', async (req, res) => {
  try {
    const alerts = await AlertHistory.find({ userId: req.user._id })
      .sort({ timestamp: -1 })
      .limit(50)
      .lean();
    res.json({
      alerts: alerts.map((a) => ({
        id: String(a._id),
        location: a.location,
        timestamp: a.timestamp instanceof Date ? a.timestamp.toISOString() : a.timestamp,
        status: a.status,
      })),
    });
  } catch (err) {
    console.error('Get alerts error:', err);
    res.status(500).json({ error: 'Failed to fetch alerts' });
  }
});

// POST /alerts/:id/resolve - mark an alert as resolved ("I'm safe" check-in)
router.post('/alerts/:id/resolve', async (req, res) => {
  try {
    const { id } = req.params;
    const updated = await AlertHistory.findOneAndUpdate(
      { _id: id, userId: req.user._id },
      { status: 'resolved' },
      { new: true }
    ).lean();

    if (!updated) {
      return res.status(404).json({ error: 'Alert not found' });
    }

    res.json({
      id: String(updated._id),
      status: updated.status,
      timestamp: updated.timestamp instanceof Date ? updated.timestamp.toISOString() : updated.timestamp,
    });
  } catch (err) {
    console.error('Resolve alert error:', err);
    res.status(500).json({ error: 'Failed to resolve alert' });
  }
});

export default router;
