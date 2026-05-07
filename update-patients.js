// Simple script to update existing patient data in Firebase
const { initializeApp } = require('firebase/app');
const { getFirestore, collection, getDocs, doc, updateDoc } = require('firebase/firestore');

// Firebase configuration (same as your app)
const firebaseConfig = {
  apiKey: "AIzaSyB991XnnXQNaGrYgYJLCfWt50hYbYOtP80",
  authDomain: "healthora-e3fe9.firebaseapp.com",
  projectId: "healthora-e3fe9",
  storageBucket: "healthora-e3fe9.firebasestorage.app",
  messagingSenderId: "543992374773",
  appId: "1:543992374773:web:47eb243f9d392e11726cbc",
  databaseURL: "https://healthora-e3fe9-default-rtdb.firebaseio.com"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const db = getFirestore(app);

async function updatePatients() {
  try {
    console.log('🔄 Updating existing patients...');
    
    const patientsSnapshot = await getDocs(collection(db, 'patients'));
    
    for (const patientDoc of patientsSnapshot.docs) {
      const patientData = patientDoc.data();
      const patientId = patientDoc.id;
      
      console.log(`📝 Updating patient: ${patientId}`);
      console.log('Current data:', patientData);
      
      // Update with default values for missing fields
      const updates = {
        age: patientData.age || '25',
        gender: patientData.gender || 'Other',
        weightKg: patientData.weightKg || '70',
        medicalHistory: patientData.medicalHistory || 'No medical history recorded',
        currentSymptoms: patientData.currentSymptoms || 'No current symptoms',
        updatedAt: Date.now()
      };
      
      await updateDoc(doc(db, 'patients', patientId), updates);
      console.log('✅ Updated successfully with:', updates);
    }
    
    console.log('🎉 All patients updated successfully!');
    
  } catch (error) {
    console.error('❌ Error updating patients:', error);
  }
}

updatePatients();
