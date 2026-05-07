# Healthora Doctor Panel Integration Guide

This guide explains how the Doctor Panel dashboard is connected to the Android application via Firebase.

## Overview

The integration enables real-time communication between patients (Android app) and doctors (Doctor Panel web dashboard) using Firebase services:

- **Firebase Authentication**: Shared user authentication
- **Firestore Database**: Real-time messaging and alerts
- **Firebase Storage**: File uploads (medical records, images)
- **Firebase Realtime Database**: Patient health data (already existing)

## Architecture

```
┌─────────────────────┐         ┌─────────────────────┐
│   Android App       │         │   Doctor Panel      │
│   (Patient)         │◄───────►│   (Web Dashboard)   │
│                     │         │                     │
│ • Realtime DB       │         │ • Firestore         │
│ • Firestore         │◄───────►│ • Firebase Auth     │
│ • Firebase Auth     │         │ • Realtime DB       │
└─────────────────────┘         └─────────────────────┘
           │                              │
           └──────────┬───────────────────┘
                      │
           ┌──────────▼──────────┐
           │   Firebase Project  │
           │   healthora-e3fe9   │
           └─────────────────────┘
```

## Firebase Configuration

### Doctor Panel (`/home/moonknight/Pictures/Kimi_Agent_Healthora Doctor Panel/app/src/lib/firebase.ts`)

Updated to use the same Firebase project as the Android app:

```typescript
const firebaseConfig = {
  apiKey: "AIzaSyB991XnnXQNaGrYgYJLCfWt50hYbYOtP80",
  authDomain: "healthora-e3fe9.firebaseapp.com",
  projectId: "healthora-e3fe9",
  storageBucket: "healthora-e3fe9.firebasestorage.app",
  messagingSenderId: "543992374773",
  appId: "1:543992374773:web:abcdef1234567890",
  databaseURL: "https://healthora-e3fe9-default-rtdb.firebaseio.com"
};
```

### Android App (`/home/moonknight/AndroidStudioProjects/MyApplication (2)/MyApplication/app/google-services.json`)

Already configured with the same project (`healthora-e3fe9`).

## Firestore Collections

The following collections enable doctor-patient communication:

### 1. `doctors` - Doctor Profiles
- Stores doctor registration data from the Doctor Panel
- Accessible by doctors (own profile) and patients (read-only)

### 2. `patients` - Patient Profiles
- Stores patient data shared with doctors
- Accessible by doctors (assigned patients) and patients (own data)

### 3. `messages` - Doctor-Patient Chat
- Stores all communication between doctors and patients
- Real-time sync via Firestore listeners
- Structure:
  ```
  {
    id: string,
    patientId: string,
    doctorId: string,
    senderId: string,
    receiverId: string,
    text: string,
    timestamp: number,
    read: boolean,
    type: "TEXT"
  }
  ```

### 4. `alerts` - Doctor Alerts to Patients
- Doctors can send health alerts to patients
- Patients receive real-time notifications
- Structure:
  ```
  {
    id: string,
    doctorId: string,
    doctorName: string,
    patientId: string,
    title: string,
    message: string,
    severity: "INFO" | "WARNING" | "CRITICAL",
    timestamp: number,
    read: boolean
  }
  ```

### 5. `patientDoctorShares` - Data Sharing Relationships
- Tracks which doctors have access to which patient data
- Patients can share/revoke access
- Structure:
  ```
  {
    patientId: string,
    doctorId: string,
    sharedAt: number,
    active: boolean,
    revokedAt: number (optional)
  }
  ```

## Security Rules

Firestores security rules (`/home/moonknight/AndroidStudioProjects/MyApplication (2)/MyApplication/firestore.rules`):

- **Authentication required** for all operations
- **Doctors** can:
  - Read/write their own profile
  - Read patient data for assigned patients
  - Send messages and alerts
  
- **Patients** can:
  - Read/write their own data
  - Read doctor profiles
  - Send messages to connected doctors
  - Share/revoke data access

## Android App Integration

### New Components

1. **FirestoreRepository** (`app/src/main/java/com/example/myapplication/repository/FirestoreRepository.kt`)
   - Handles all Firestore operations
   - Methods:
     - `sendMessageToDoctor(doctorId, message)`
     - `getMessagesWithDoctor(doctorId)` - Flow for real-time messages
     - `sharePatientDataWithDoctor(doctorId)`
     - `revokePatientDataSharing(doctorId)`
     - `getDoctorAlerts()` - Flow for real-time alerts
     - `markAlertAsRead(alertId)`
     - `getConnectedDoctors()` - Flow for connected doctors

2. **DashboardViewModel Updates**
   - Added `FirestoreRepository` instance
   - New state:
     - `doctorAlerts` - List of alerts from doctors
     - `connectedDoctors` - List of connected doctors
   - New methods:
     - `sendMessageToDoctor(doctorId, message)`
     - `shareDataWithDoctor(doctorId)`
     - `revokeDataSharing(doctorId)`
     - `markDoctorAlertRead(alertId)`

### Dependencies (already in `build.gradle.kts`)

```kotlin
// Firebase dependencies
implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.firebase:firebase-firestore-ktx")  // Already added
implementation("com.google.firebase:firebase-database-ktx")
implementation("com.google.firebase:firebase-analytics-ktx")
```

## Setup Instructions

### 1. Enable Firestore in Firebase Console

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select project `healthora-e3fe9`
3. Navigate to **Firestore Database** → **Create Database**
4. Choose **Start in production mode** or **test mode**
5. Select a location close to your users (e.g., `asia-south1` for India)

### 2. Deploy Security Rules

1. In Firebase Console, go to **Firestore Database** → **Rules**
2. Copy the contents from `/home/moonknight/AndroidStudioProjects/MyApplication (2)/MyApplication/firestore.rules`
3. Paste into the rules editor
4. Click **Publish**

### 3. Run the Doctor Panel

```bash
cd "/home/moonknight/Pictures/Kimi_Agent_Healthora Doctor Panel/app"
npm install
npm run dev
```

The Doctor Panel will be available at `http://localhost:5173`

### 4. Build Android App

```bash
cd "/home/moonknight/AndroidStudioProjects/MyApplication (2)/MyApplication"
./gradlew assembleDebug
```

## Testing the Integration

### Scenario 1: Doctor Registration
1. Open Doctor Panel (`http://localhost:5173`)
2. Register as a new doctor
3. Verify doctor profile appears in Firestore `doctors` collection

### Scenario 2: Patient Shares Data
1. Open Android app and login
2. Use `DashboardViewModel.shareDataWithDoctor(doctorId)`
3. Verify entry in `patientDoctorShares` collection
4. Doctor should see patient in their dashboard

### Scenario 3: Doctor-Patient Messaging
1. Patient sends message via `DashboardViewModel.sendMessageToDoctor()`
2. Doctor receives message in real-time on web dashboard
3. Doctor replies via Doctor Panel
4. Patient receives message via `getMessagesWithDoctor()` Flow

### Scenario 4: Doctor Alerts
1. Doctor sends alert via Doctor Panel
2. Patient receives alert via `getDoctorAlerts()` Flow
3. Patient marks alert as read via `markDoctorAlertRead()`

## Troubleshooting

### Issue: "Permission Denied" errors
- Check Firestore security rules are deployed
- Verify user is authenticated
- Ensure `google-services.json` is up to date

### Issue: Messages not syncing
- Check Firestore listeners are active
- Verify `databaseURL` in Doctor Panel config
- Check network connectivity

### Issue: Doctor not seeing patient data
- Verify `patientDoctorShares` document exists
- Check `active: true` in the share document
- Ensure correct `doctorId` and `patientId`

## Next Steps

1. **Deploy Firestore Rules**: Use the provided `firestore.rules` file
2. **Test End-to-End**: Verify all scenarios work correctly
3. **Add Notifications**: Implement FCM for push notifications
4. **Add Video Calls**: Integrate for telemedicine features
5. **Audit Logs**: Add logging for HIPAA compliance

## Files Modified/Created

### Android App
- ✅ `FirestoreRepository.kt` - New file for Firestore operations
- ✅ `DashboardViewModel.kt` - Added Firestore integration
- ✅ `firestore.rules` - Security rules for Firestore

### Doctor Panel
- ✅ `firebase.ts` - Updated to use Android app's Firebase project

## Contact

For issues or questions, check:
- Firebase Console: https://console.firebase.google.com/project/healthora-e3fe9
- Firestore Documentation: https://firebase.google.com/docs/firestore
