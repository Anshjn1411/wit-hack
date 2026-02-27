import admin from 'firebase-admin';
import { readFileSync } from 'fs';
import { fileURLToPath } from 'url';
import { dirname, join } from 'path';

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

let firebaseInitialized = false;

export function initializeFirebase() {
  if (firebaseInitialized) return admin;

  const path = process.env.FIREBASE_SERVICE_ACCOUNT_PATH || join(__dirname, '../../firebase-service-account.json');
  try {
    const serviceAccount = JSON.parse(readFileSync(path, 'utf8'));
    admin.initializeApp({ credential: admin.credential.cert(serviceAccount) });
    firebaseInitialized = true;
    console.log('Firebase Admin initialized');
  } catch (err) {
    console.warn('Firebase Admin not initialized (missing or invalid service account):', err.message);
  }
  return admin;
}

export function getMessaging() {
  if (!firebaseInitialized) {
    throw new Error('Firebase not initialized. Set FIREBASE_SERVICE_ACCOUNT_PATH.');
  }
  return admin.messaging();
}
