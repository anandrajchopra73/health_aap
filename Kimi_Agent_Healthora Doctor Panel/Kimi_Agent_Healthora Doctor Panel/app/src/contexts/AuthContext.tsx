import { createContext, useContext, useState, useEffect, type ReactNode } from 'react';
import { 
  createUserWithEmailAndPassword, 
  signInWithEmailAndPassword, 
  signOut, 
  onAuthStateChanged,
  updateProfile,
  type User as FirebaseUser
} from 'firebase/auth';
import { doc, setDoc, getDoc, updateDoc, serverTimestamp } from 'firebase/firestore';
import { ref, uploadBytes, getDownloadURL } from 'firebase/storage';
import { auth, db, storage } from '@/lib/firebase';
import type { Doctor } from '@/types';

interface AuthContextType {
  currentUser: FirebaseUser | null;
  doctorData: Doctor | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (data: RegistrationData) => Promise<void>;
  logout: () => Promise<void>;
  updateDoctorProfile: (data: Partial<Doctor>, files?: { profilePhoto?: File; medicalDegree?: File }) => Promise<void>;
  refreshDoctorData: () => Promise<void>;
}

interface RegistrationData {
  fullName: string;
  age: number;
  gender: string;
  email: string;
  password: string;
  specialization: string;
  yearsOfExperience: number;
  profilePhoto?: File;
  medicalDegree?: File;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [currentUser, setCurrentUser] = useState<FirebaseUser | null>(null);
  const [doctorData, setDoctorData] = useState<Doctor | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, async (user) => {
      setCurrentUser(user);
      if (user) {
        await fetchDoctorData(user.uid);
      } else {
        setDoctorData(null);
      }
      setLoading(false);
    });

    return unsubscribe;
  }, []);

  async function fetchDoctorData(userId: string) {
    try {
      const docRef = doc(db, 'doctors', userId);
      const docSnap = await getDoc(docRef);
      if (docSnap.exists()) {
        const data = docSnap.data();
        setDoctorData({
          id: docSnap.id,
          ...data,
          createdAt: data.createdAt?.toDate(),
          updatedAt: data.updatedAt?.toDate(),
        } as Doctor);
      }
    } catch (error) {
      console.error('Error fetching doctor data:', error);
    }
  }

  async function register(data: RegistrationData) {
    try {
      const userCredential = await createUserWithEmailAndPassword(auth, data.email, data.password);
      const user = userCredential.user;

      await updateProfile(user, {
        displayName: data.fullName,
      });

      let profilePhotoUrl = '';
      let medicalDegreeUrl = '';

      if (data.profilePhoto) {
        const photoRef = ref(storage, `doctors/${user.uid}/profile-photo`);
        await uploadBytes(photoRef, data.profilePhoto);
        profilePhotoUrl = await getDownloadURL(photoRef);
      }

      if (data.medicalDegree) {
        const degreeRef = ref(storage, `doctors/${user.uid}/medical-degree`);
        await uploadBytes(degreeRef, data.medicalDegree);
        medicalDegreeUrl = await getDownloadURL(degreeRef);
      }

      const doctorData: Omit<Doctor, 'id'> = {
        fullName: data.fullName,
        age: data.age,
        gender: data.gender,
        email: data.email,
        specialization: data.specialization,
        yearsOfExperience: data.yearsOfExperience,
        profilePhotoUrl,
        medicalDegreeUrl,
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      await setDoc(doc(db, 'doctors', user.uid), {
        ...doctorData,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });

      await fetchDoctorData(user.uid);
    } catch (error) {
      console.error('Registration error:', error);
      throw error;
    }
  }

  async function login(email: string, password: string) {
    try {
      await signInWithEmailAndPassword(auth, email, password);
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  }

  async function logout() {
    try {
      await signOut(auth);
    } catch (error) {
      console.error('Logout error:', error);
      throw error;
    }
  }

  async function updateDoctorProfile(data: Partial<Doctor>, files?: { profilePhoto?: File; medicalDegree?: File }) {
    if (!currentUser) throw new Error('No user logged in');

    try {
      const updateData: any = { ...data, updatedAt: serverTimestamp() };

      if (files?.profilePhoto) {
        const photoRef = ref(storage, `doctors/${currentUser.uid}/profile-photo`);
        await uploadBytes(photoRef, files.profilePhoto);
        updateData.profilePhotoUrl = await getDownloadURL(photoRef);
      }

      if (files?.medicalDegree) {
        const degreeRef = ref(storage, `doctors/${currentUser.uid}/medical-degree`);
        await uploadBytes(degreeRef, files.medicalDegree);
        updateData.medicalDegreeUrl = await getDownloadURL(degreeRef);
      }

      const docRef = doc(db, 'doctors', currentUser.uid);
      await updateDoc(docRef, updateData);

      await fetchDoctorData(currentUser.uid);
    } catch (error) {
      console.error('Update profile error:', error);
      throw error;
    }
  }

  async function refreshDoctorData() {
    if (currentUser) {
      await fetchDoctorData(currentUser.uid);
    }
  }

  const value: AuthContextType = {
    currentUser,
    doctorData,
    loading,
    login,
    register,
    logout,
    updateDoctorProfile,
    refreshDoctorData,
  };

  return (
    <AuthContext.Provider value={value}>
      {!loading && children}
    </AuthContext.Provider>
  );
}
