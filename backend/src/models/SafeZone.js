import mongoose from 'mongoose';

const safeZoneSchema = new mongoose.Schema({
  name: { type: String, required: true },
  type: { type: String, enum: ['hospital', 'police', 'community', 'shelter', 'other'], default: 'other' },
  address: { type: String, default: '' },
  lat: { type: Number, required: true },
  lng: { type: Number, required: true },
  phone: { type: String, default: '' },
  isActive: { type: Boolean, default: true },
});

safeZoneSchema.index({ lat: 1, lng: 1 });

export const SafeZone = mongoose.model('SafeZone', safeZoneSchema);
