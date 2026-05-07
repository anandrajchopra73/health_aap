import { initializeApp } from 'firebase/app';
import { getAuth } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';
import { getDatabase } from 'firebase/database';
import { getStorage } from 'firebase/storage';

const firebaseConfig = {
  apiKey: "AIzaSyB991XnnXQNaGrYgYJLCfWt50hYbYOtP80",
  authDomain: "healthora-e3fe9.firebaseapp.com",
  projectId: "healthora-e3fe9",
  storageBucket: "healthora-e3fe9.firebasestorage.app",
  messagingSenderId: "543992374773",
  appId: "1:543992374773:web:47eb243f9d392e11726cbc",
  databaseURL: "https://healthora-e3fe9-default-rtdb.firebaseio.com"
};

const app = initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);
export const rtdb = getDatabase(app);
export const storage = getStorage(app);

export default app;
