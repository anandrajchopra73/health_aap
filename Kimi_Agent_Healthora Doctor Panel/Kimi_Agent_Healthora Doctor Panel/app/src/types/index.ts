export interface Doctor {
  id: string;
  fullName: string;
  age: number;
  gender: string;
  email: string;
  specialization: string;
  yearsOfExperience: number;
  medicalDegreeUrl?: string;
  profilePhotoUrl?: string;
  createdAt: Date;
  updatedAt: Date;
}

export interface Patient {
  id: string;
  name: string;
  age: number;
  gender: string;
  email: string;
  phone: string;
  disease: string;
  riskLevel: 'low' | 'medium' | 'high' | 'critical';
  lastUpdated: Date;
  personalInfo: {
    address: string;
    bloodGroup: string;
    height: number;
    weight: number;
    allergies: string[];
  };
  medicalHistory: {
    condition: string;
    diagnosedDate: Date;
    notes: string;
  }[];
  reports: {
    id: string;
    name: string;
    url: string;
    uploadedAt: Date;
    type: string;
  }[];
  symptomLogs: {
    date: Date;
    symptoms: string[];
    severity: number;
    notes: string;
  }[];
  medicineAdherence: {
    medicine: string;
    schedule: string;
    taken: boolean[];
    missedDates: Date[];
  }[];
  vitals: {
    bp: { date: Date; value: string }[];
    sugar: { date: Date; value: number }[];
    heartRate: { date: Date; value: number }[];
  };
  emergencyContact: {
    name: string;
    phone: string;
    relation: string;
  };
}

export interface Alert {
  id: string;
  patientId: string;
  patientName: string;
  type: 'high_risk' | 'missed_medicine' | 'emergency' | 'abnormal_vitals';
  message: string;
  severity: 'low' | 'medium' | 'high' | 'critical';
  createdAt: Date;
  isRead: boolean;
}

export interface Message {
  id: string;
  senderId: string;
  senderName: string;
  senderType: 'doctor' | 'patient';
  receiverId: string;
  content: string;
  timestamp: Date;
  isRead: boolean;
}

export interface DashboardStats {
  totalPatients: number;
  highRiskPatients: number;
  activeAlerts: number;
  newMessages: number;
}

export type Specialization = 
  | 'Cardiology'
  | 'Dermatology'
  | 'Endocrinology'
  | 'Gastroenterology'
  | 'General Medicine'
  | 'Neurology'
  | 'Oncology'
  | 'Orthopedics'
  | 'Pediatrics'
  | 'Psychiatry'
  | 'Pulmonology'
  | 'Urology';
