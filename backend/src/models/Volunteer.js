import mongoose from 'mongoose';

const volunteerSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, unique: true },
  name: { type: String, required: true },
  phone: { type: String, required: true },
  isAvailable: { type: Boolean, default: true },
  lastLat: { type: Number, default: null },
  lastLng: { type: Number, default: null },
  lastLocationAt: { type: Date, default: null },
  fcmToken: { type: String, default: null },
});

volunteerSchema.index({ isAvailable: 1 });
volunteerSchema.index({ lastLat: 1, lastLng: 1 });

export const Volunteer = mongoose.model('Volunteer', volunteerSchema);
