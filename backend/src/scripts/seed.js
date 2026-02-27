import 'dotenv/config';
import mongoose from 'mongoose';
import { SafeZone } from '../models/SafeZone.js';
import { EmergencyContact } from '../models/EmergencyContact.js';

const MONGODB_URI = process.env.MONGODB_URI || 'mongodb://localhost:27017/bioshield';

const emergencyContacts = [
  { name: 'Police', number: '100', type: 'police', countryCode: '+91', description: 'Emergency police' },
  { name: 'Ambulance', number: '102', type: 'ambulance', countryCode: '+91', description: 'Medical emergency' },
  { name: 'Fire', number: '101', type: 'fire', countryCode: '+91', description: 'Fire brigade' },
  { name: 'Women Helpline', number: '1091', type: 'women_helpline', countryCode: '+91', description: '24/7 women safety' },
  { name: 'Child Helpline', number: '1098', type: 'child_helpline', countryCode: '+91', description: 'Child in distress' },
  { name: 'Disaster Management', number: '108', type: 'other', countryCode: '+91', description: 'Disaster / emergency' },
];

const sampleSafeZones = [
  { name: 'City General Hospital', type: 'hospital', address: 'Main Street', lat: 28.6139, lng: 77.209, phone: '011-23456789' },
  { name: 'Central Police Station', type: 'police', address: 'Police Line', lat: 28.62, lng: 77.21, phone: '100' },
  { name: 'Community Center', type: 'community', address: 'Community Block A', lat: 28.61, lng: 77.22, phone: '' },
];

async function seed() {
  await mongoose.connect(MONGODB_URI);
  const ecCount = await EmergencyContact.countDocuments();
  if (ecCount === 0) {
    await EmergencyContact.insertMany(emergencyContacts);
    console.log('Seeded emergency contacts:', emergencyContacts.length);
  }
  const szCount = await SafeZone.countDocuments();
  if (szCount === 0) {
    await SafeZone.insertMany(sampleSafeZones);
    console.log('Seeded safe zones:', sampleSafeZones.length);
  }
  await mongoose.disconnect();
  console.log('Seed done.');
}

seed().catch((e) => {
  console.error(e);
  process.exit(1);
});
