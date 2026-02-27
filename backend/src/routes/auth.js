import { Router } from 'express';
import { User } from '../models/User.js';
import { signToken } from '../middleware/auth.js';
import { logger } from '../utils/logger.js';

const router = Router();

function validateEmail(email) {
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return re.test(String(email).toLowerCase());
}

function validatePhone(phone) {
  return typeof phone === 'string' && phone.trim().length >= 10;
}

// POST /register - expects: name, email, phone, firebaseUID (from Firebase Auth)
router.post('/register', async (req, res) => {
  try {
    const { name, email, phone, firebaseUID } = req.body;
    if (!name?.trim()) {
      return res.status(400).json({ error: 'Name is required' });
    }
    if (!email?.trim()) {
      return res.status(400).json({ error: 'Email is required' });
    }
    if (!validateEmail(email)) {
      return res.status(400).json({ error: 'Invalid email format' });
    }
    if (!validatePhone(phone)) {
      return res.status(400).json({ error: 'Valid phone number is required' });
    }
    if (!firebaseUID?.trim()) {
      return res.status(400).json({ error: 'Firebase UID is required' });
    }

    const existing = await User.findOne({ $or: [{ email: email.toLowerCase() }, { firebaseUID }] });
    if (existing) {
      return res.status(409).json({ error: 'User with this email or Firebase UID already exists' });
    }

    const user = await User.create({
      name: name.trim(),
      email: email.toLowerCase().trim(),
      phone: phone.trim(),
      firebaseUID: firebaseUID.trim(),
    });

    logger.info('User registered', { email: user.email, userId: user._id.toString() });
    const token = signToken(user._id);
    res.status(201).json({
      token,
      user: {
        id: String(user._id),
        name: user.name,
        email: user.email,
        phone: user.phone,
        createdAt: user.createdAt,
      },
    });
  } catch (err) {
    console.error('Register error:', err);
    res.status(500).json({ error: 'Registration failed' });
  }
});

// POST /login - expects: firebaseUID (after Firebase Auth sign-in)
router.post('/login', async (req, res) => {
  try {
    const { firebaseUID } = req.body;
    if (!firebaseUID?.trim()) {
      return res.status(400).json({ error: 'Firebase UID is required' });
    }

    const user = await User.findOne({ firebaseUID: firebaseUID.trim() });
    if (!user) {
      logger.warn('Login failed: user not found', { firebaseUID: firebaseUID.slice(0, 8) + '...' });
      return res.status(404).json({ error: 'User not found. Please register first.' });
    }
    logger.info('User logged in', { email: user.email, userId: user._id.toString() });
    const token = signToken(user._id);
    res.json({
      token,
      user: {
        id: String(user._id),
        name: user.name,
        email: user.email,
        phone: user.phone,
        createdAt: user.createdAt,
      },
    });
  } catch (err) {
    console.error('Login error:', err);
    res.status(500).json({ error: 'Login failed' });
  }
});

export default router;
