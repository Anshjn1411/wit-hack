import mongoose from 'mongoose';

const emergencyMemberSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  name: { type: String, required: true, trim: true },
  email: { type: String, required: true, trim: true },
  phone: { type: String, required: true, trim: true },
  fcmToken: { type: String, default: null },
});

emergencyMemberSchema.index({ userId: 1 });

export const EmergencyMember = mongoose.model('EmergencyMember', emergencyMemberSchema);
