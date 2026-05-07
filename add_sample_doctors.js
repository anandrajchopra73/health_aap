// Script to add sample doctors to Firebase Realtime Database
// Run this with Node.js after installing firebase-admin: npm install firebase-admin

const admin = require('firebase-admin');
const serviceAccount = require('./path-to-your-service-account-key.json'); // You need to provide this

// Initialize Firebase Admin
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
  databaseURL: 'https://your-project-id.firebaseio.com' // Replace with your Firebase project URL
});

const db = admin.database();
const doctorsRef = db.ref('doctors');

// Sample doctors data
const sampleDoctors = [
  {
    uid: 'doctor_001',
    fullName: 'Dr. Sarah Johnson',
    email: 'sarah.johnson@healthora.com',
    specialization: 'General Physician',
    yearsOfExperience: '8',
    isAvailable: true,
    rating: 4.8,
    consultationFee: '500'
  },
  {
    uid: 'doctor_002',
    fullName: 'Dr. Michael Chen',
    email: 'michael.chen@healthora.com',
    specialization: 'Cardiologist',
    yearsOfExperience: '12',
    isAvailable: true,
    rating: 4.9,
    consultationFee: '800'
  },
  {
    uid: 'doctor_003',
    fullName: 'Dr. Emily Rodriguez',
    email: 'emily.rodriguez@healthora.com',
    specialization: 'Endocrinologist',
    yearsOfExperience: '6',
    isAvailable: true,
    rating: 4.7,
    consultationFee: '600'
  },
  {
    uid: 'doctor_004',
    fullName: 'Dr. James Wilson',
    email: 'james.wilson@healthora.com',
    specialization: 'Neurologist',
    yearsOfExperience: '10',
    isAvailable: true,
    rating: 4.6,
    consultationFee: '700'
  },
  {
    uid: 'doctor_005',
    fullName: 'Dr. Priya Sharma',
    email: 'priya.sharma@healthora.com',
    specialization: 'Diabetologist',
    yearsOfExperience: '7',
    isAvailable: true,
    rating: 4.8,
    consultationFee: '550'
  }
];

// Add sample doctors to database
async function addSampleDoctors() {
  try {
    console.log('Adding sample doctors...');
    
    for (const doctor of sampleDoctors) {
      await doctorsRef.child(doctor.uid).set(doctor);
      console.log(`Added doctor: ${doctor.fullName}`);
    }
    
    console.log('All sample doctors added successfully!');
    process.exit(0);
  } catch (error) {
    console.error('Error adding doctors:', error);
    process.exit(1);
  }
}

addSampleDoctors();
