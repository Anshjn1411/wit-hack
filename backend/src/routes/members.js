import { Router } from 'express';
import { EmergencyMember } from '../models/EmergencyMember.js';
import { authMiddleware } from '../middleware/auth.js';

const router = Router();
router.use(authMiddleware);

function validateEmail(email) {
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return re.test(String(email).toLowerCase());
}

// POST /add-member
router.post('/add-member', async (req, res) => {
  try {
    const { name, email, phone, fcmToken } = req.body;
    if (!name?.trim()) {
      return res.status(400).json({ error: 'Member name is required' });
    }
    if (!email?.trim()) {
      return res.status(400).json({ error: 'Member email is required' });
    }
    if (!validateEmail(email)) {
      return res.status(400).json({ error: 'Invalid member email format' });
    }
    if (!phone?.trim()) {
      return res.status(400).json({ error: 'Member phone is required' });
    }

    const member = await EmergencyMember.create({
      userId: req.user._id,
      name: name.trim(),
      email: email.trim().toLowerCase(),
      phone: phone.trim(),
      fcmToken: fcmToken?.trim() || null,
    });

    res.status(201).json({
      id: String(member._id),
      name: member.name,
      email: member.email,
      phone: member.phone,
      hasFcmToken: member.fcmToken != null,
    });
  } catch (err) {
    console.error('Add member error:', err);
    res.status(500).json({ error: 'Failed to add member' });
  }
});

// GET /members or GET /get-members
const getMembersHandler = async (req, res) => {
  try {
    const members = await EmergencyMember.find({ userId: req.user._id })
      .select('_id name email phone fcmToken')
      .lean();
    res.json({
      members: members.map((m) => ({
        id: String(m._id),
        name: m.name,
        email: m.email,
        phone: m.phone,
        hasFcmToken: !!m.fcmToken,
      })),
    });
  } catch (err) {
    console.error('Get members error:', err);
    res.status(500).json({ error: 'Failed to fetch members' });
  }
};
router.get('/members', getMembersHandler);
router.get('/get-members', getMembersHandler);

// PUT /members/:id/fcm - update FCM token for a member (e.g. when they log in on device)
router.put('/:id/fcm', async (req, res) => {
  try {
    const { id } = req.params;
    const { fcmToken } = req.body;
    const member = await EmergencyMember.findOne({ _id: id, userId: req.user._id });
    if (!member) {
      return res.status(404).json({ error: 'Member not found' });
    }
    member.fcmToken = fcmToken?.trim() || null;
    await member.save();
    res.json({ ok: true });
  } catch (err) {
    console.error('Update FCM error:', err);
    res.status(500).json({ error: 'Failed to update FCM token' });
  }
});

// DELETE /remove-member (body: memberId)
router.delete('/remove-member', async (req, res) => {
  try {
    const { memberId } = req.body;
    if (!memberId) {
      return res.status(400).json({ error: 'memberId is required' });
    }
    const result = await EmergencyMember.findOneAndDelete({
      _id: memberId,
      userId: req.user._id,
    });
    if (!result) {
      return res.status(404).json({ error: 'Member not found' });
    }
    res.json({ ok: true });
  } catch (err) {
    console.error('Remove member error:', err);
    res.status(500).json({ error: 'Failed to remove member' });
  }
});

export default router;
