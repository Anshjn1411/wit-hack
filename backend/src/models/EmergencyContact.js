import mongoose from 'mongoose';

const emergencyContactSchema = new mongoose.Schema({
  name: { type: String, required: true },
  number: { type: String, required: true },
  type: { type: String, enum: ['police', 'ambulance', 'fire', 'women_helpline', 'child_helpline', 'other'], required: true },
  countryCode: { type: String, default: '+91' },
  description: { type: String, default: '' },
});

export const EmergencyContact = mongoose.model('EmergencyContact', emergencyContactSchema);
