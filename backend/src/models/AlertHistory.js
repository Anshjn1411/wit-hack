import mongoose from 'mongoose';

const alertHistorySchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  location: {
    lat: { type: Number, required: true },
    lng: { type: Number, required: true },
  },
  timestamp: { type: Date, default: Date.now },
  status: { type: String, enum: ['triggered', 'resolved'], default: 'triggered' },
});

alertHistorySchema.index({ userId: 1, timestamp: -1 });

export const AlertHistory = mongoose.model('AlertHistory', alertHistorySchema);
