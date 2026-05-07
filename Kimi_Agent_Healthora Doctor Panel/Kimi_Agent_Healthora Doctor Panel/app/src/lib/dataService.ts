import type { Patient, Alert, Message, DashboardStats } from '@/types';

export const mockPatients: Patient[] = [
  {
    id: 'p1',
    name: 'John Smith',
    age: 58,
    gender: 'Male',
    email: 'john.smith@email.com',
    phone: '+1 (555) 123-4567',
    disease: 'Hypertension',
    riskLevel: 'high',
    lastUpdated: new Date('2024-03-20'),
    personalInfo: {
      address: '123 Main St, New York, NY 10001',
      bloodGroup: 'A+',
      height: 175,
      weight: 85,
      allergies: ['Penicillin'],
    },
    medicalHistory: [
      { condition: 'Hypertension', diagnosedDate: new Date('2020-01-15'), notes: 'Stage 2 hypertension, on medication' },
      { condition: 'Type 2 Diabetes', diagnosedDate: new Date('2021-06-20'), notes: 'Controlled with diet and medication' },
    ],
    reports: [
      { id: 'r1', name: 'Blood Test Report', url: '#', uploadedAt: new Date('2024-03-15'), type: 'Lab Report' },
      { id: 'r2', name: 'ECG Report', url: '#', uploadedAt: new Date('2024-03-10'), type: 'Cardiology' },
    ],
    symptomLogs: [
      { date: new Date('2024-03-20'), symptoms: ['Headache', 'Dizziness'], severity: 7, notes: 'BP elevated' },
      { date: new Date('2024-03-18'), symptoms: ['Fatigue'], severity: 5, notes: '' },
    ],
    medicineAdherence: [
      { medicine: 'Lisinopril', schedule: 'Once daily', taken: [true, true, true, false, true, true, true], missedDates: [new Date('2024-03-16')] },
      { medicine: 'Metformin', schedule: 'Twice daily', taken: [true, true, true, true, true, true, true], missedDates: [] },
    ],
    vitals: {
      bp: [
        { date: new Date('2024-03-20'), value: '150/95' },
        { date: new Date('2024-03-19'), value: '145/90' },
        { date: new Date('2024-03-18'), value: '148/92' },
        { date: new Date('2024-03-17'), value: '152/98' },
        { date: new Date('2024-03-16'), value: '155/100' },
        { date: new Date('2024-03-15'), value: '149/94' },
        { date: new Date('2024-03-14'), value: '146/91' },
      ],
      sugar: [
        { date: new Date('2024-03-20'), value: 145 },
        { date: new Date('2024-03-19'), value: 138 },
        { date: new Date('2024-03-18'), value: 142 },
        { date: new Date('2024-03-17'), value: 150 },
        { date: new Date('2024-03-16'), value: 155 },
        { date: new Date('2024-03-15'), value: 140 },
        { date: new Date('2024-03-14'), value: 135 },
      ],
      heartRate: [
        { date: new Date('2024-03-20'), value: 82 },
        { date: new Date('2024-03-19'), value: 78 },
        { date: new Date('2024-03-18'), value: 80 },
        { date: new Date('2024-03-17'), value: 85 },
        { date: new Date('2024-03-16'), value: 88 },
        { date: new Date('2024-03-15'), value: 79 },
        { date: new Date('2024-03-14'), value: 76 },
      ],
    },
    emergencyContact: { name: 'Mary Smith', phone: '+1 (555) 987-6543', relation: 'Wife' },
  },
  {
    id: 'p2',
    name: 'Sarah Johnson',
    age: 45,
    gender: 'Female',
    email: 'sarah.j@email.com',
    phone: '+1 (555) 234-5678',
    disease: 'Diabetes Type 2',
    riskLevel: 'medium',
    lastUpdated: new Date('2024-03-21'),
    personalInfo: {
      address: '456 Oak Ave, Los Angeles, CA 90001',
      bloodGroup: 'O+',
      height: 165,
      weight: 70,
      allergies: [],
    },
    medicalHistory: [
      { condition: 'Type 2 Diabetes', diagnosedDate: new Date('2022-03-10'), notes: 'Managing well with lifestyle changes' },
    ],
    reports: [
      { id: 'r3', name: 'HbA1c Report', url: '#', uploadedAt: new Date('2024-03-18'), type: 'Lab Report' },
    ],
    symptomLogs: [
      { date: new Date('2024-03-21'), symptoms: ['Mild fatigue'], severity: 3, notes: '' },
    ],
    medicineAdherence: [
      { medicine: 'Metformin', schedule: 'Twice daily', taken: [true, true, true, true, true, true, true], missedDates: [] },
    ],
    vitals: {
      bp: [
        { date: new Date('2024-03-21'), value: '125/80' },
        { date: new Date('2024-03-20'), value: '122/78' },
        { date: new Date('2024-03-19'), value: '124/79' },
        { date: new Date('2024-03-18'), value: '126/82' },
        { date: new Date('2024-03-17'), value: '123/77' },
        { date: new Date('2024-03-16'), value: '125/80' },
        { date: new Date('2024-03-15'), value: '121/76' },
      ],
      sugar: [
        { date: new Date('2024-03-21'), value: 128 },
        { date: new Date('2024-03-20'), value: 132 },
        { date: new Date('2024-03-19'), value: 125 },
        { date: new Date('2024-03-18'), value: 130 },
        { date: new Date('2024-03-17'), value: 135 },
        { date: new Date('2024-03-16'), value: 129 },
        { date: new Date('2024-03-15'), value: 126 },
      ],
      heartRate: [
        { date: new Date('2024-03-21'), value: 72 },
        { date: new Date('2024-03-20'), value: 74 },
        { date: new Date('2024-03-19'), value: 71 },
        { date: new Date('2024-03-18'), value: 73 },
        { date: new Date('2024-03-17'), value: 75 },
        { date: new Date('2024-03-16'), value: 72 },
        { date: new Date('2024-03-15'), value: 70 },
      ],
    },
    emergencyContact: { name: 'Robert Johnson', phone: '+1 (555) 876-5432', relation: 'Husband' },
  },
  {
    id: 'p3',
    name: 'Michael Chen',
    age: 67,
    gender: 'Male',
    email: 'm.chen@email.com',
    phone: '+1 (555) 345-6789',
    disease: 'Heart Disease',
    riskLevel: 'critical',
    lastUpdated: new Date('2024-03-22'),
    personalInfo: {
      address: '789 Pine St, Chicago, IL 60601',
      bloodGroup: 'B+',
      height: 170,
      weight: 78,
      allergies: ['Sulfa drugs'],
    },
    medicalHistory: [
      { condition: 'Coronary Artery Disease', diagnosedDate: new Date('2019-08-15'), notes: 'Had stent placement in 2020' },
      { condition: 'Atrial Fibrillation', diagnosedDate: new Date('2021-02-20'), notes: 'On anticoagulants' },
    ],
    reports: [
      { id: 'r4', name: 'Cardiac MRI', url: '#', uploadedAt: new Date('2024-03-20'), type: 'Imaging' },
      { id: 'r5', name: 'Stress Test', url: '#', uploadedAt: new Date('2024-03-15'), type: 'Cardiology' },
    ],
    symptomLogs: [
      { date: new Date('2024-03-22'), symptoms: ['Chest pain', 'Shortness of breath'], severity: 9, notes: 'Urgent attention required' },
      { date: new Date('2024-03-20'), symptoms: ['Palpitations'], severity: 6, notes: '' },
    ],
    medicineAdherence: [
      { medicine: 'Warfarin', schedule: 'Once daily', taken: [true, false, true, true, true, false, true], missedDates: [new Date('2024-03-19'), new Date('2024-03-16')] },
      { medicine: 'Atorvastatin', schedule: 'Once daily at bedtime', taken: [true, true, true, true, true, true, true], missedDates: [] },
    ],
    vitals: {
      bp: [
        { date: new Date('2024-03-22'), value: '165/105' },
        { date: new Date('2024-03-21'), value: '160/100' },
        { date: new Date('2024-03-20'), value: '162/102' },
        { date: new Date('2024-03-19'), value: '158/98' },
        { date: new Date('2024-03-18'), value: '161/101' },
        { date: new Date('2024-03-17'), value: '159/99' },
        { date: new Date('2024-03-16'), value: '163/103' },
      ],
      sugar: [
        { date: new Date('2024-03-22'), value: 118 },
        { date: new Date('2024-03-21'), value: 115 },
        { date: new Date('2024-03-20'), value: 120 },
        { date: new Date('2024-03-19'), value: 117 },
        { date: new Date('2024-03-18'), value: 119 },
        { date: new Date('2024-03-17'), value: 116 },
        { date: new Date('2024-03-16'), value: 118 },
      ],
      heartRate: [
        { date: new Date('2024-03-22'), value: 95 },
        { date: new Date('2024-03-21'), value: 92 },
        { date: new Date('2024-03-20'), value: 88 },
        { date: new Date('2024-03-19'), value: 90 },
        { date: new Date('2024-03-18'), value: 87 },
        { date: new Date('2024-03-17'), value: 89 },
        { date: new Date('2024-03-16'), value: 91 },
      ],
    },
    emergencyContact: { name: 'Lisa Chen', phone: '+1 (555) 765-4321', relation: 'Daughter' },
  },
  {
    id: 'p4',
    name: 'Emily Davis',
    age: 32,
    gender: 'Female',
    email: 'emily.d@email.com',
    phone: '+1 (555) 456-7890',
    disease: 'Asthma',
    riskLevel: 'low',
    lastUpdated: new Date('2024-03-19'),
    personalInfo: {
      address: '321 Elm St, Boston, MA 02101',
      bloodGroup: 'AB+',
      height: 168,
      weight: 62,
      allergies: ['Dust', 'Pollen'],
    },
    medicalHistory: [
      { condition: 'Asthma', diagnosedDate: new Date('2015-05-10'), notes: 'Well controlled with inhaler' },
    ],
    reports: [
      { id: 'r6', name: 'Pulmonary Function Test', url: '#', uploadedAt: new Date('2024-03-10'), type: 'Pulmonology' },
    ],
    symptomLogs: [
      { date: new Date('2024-03-19'), symptoms: ['Mild wheezing'], severity: 2, notes: 'Triggered by pollen' },
    ],
    medicineAdherence: [
      { medicine: 'Albuterol', schedule: 'As needed', taken: [true, false, false, true, false, false, false], missedDates: [] },
    ],
    vitals: {
      bp: [
        { date: new Date('2024-03-19'), value: '115/75' },
        { date: new Date('2024-03-18'), value: '112/72' },
        { date: new Date('2024-03-17'), value: '114/74' },
        { date: new Date('2024-03-16'), value: '116/76' },
        { date: new Date('2024-03-15'), value: '113/73' },
        { date: new Date('2024-03-14'), value: '115/75' },
        { date: new Date('2024-03-13'), value: '111/71' },
      ],
      sugar: [
        { date: new Date('2024-03-19'), value: 95 },
        { date: new Date('2024-03-18'), value: 92 },
        { date: new Date('2024-03-17'), value: 94 },
        { date: new Date('2024-03-16'), value: 96 },
        { date: new Date('2024-03-15'), value: 93 },
        { date: new Date('2024-03-14'), value: 95 },
        { date: new Date('2024-03-13'), value: 91 },
      ],
      heartRate: [
        { date: new Date('2024-03-19'), value: 68 },
        { date: new Date('2024-03-18'), value: 70 },
        { date: new Date('2024-03-17'), value: 69 },
        { date: new Date('2024-03-16'), value: 71 },
        { date: new Date('2024-03-15'), value: 68 },
        { date: new Date('2024-03-14'), value: 70 },
        { date: new Date('2024-03-13'), value: 67 },
      ],
    },
    emergencyContact: { name: 'David Davis', phone: '+1 (555) 654-3210', relation: 'Father' },
  },
  {
    id: 'p5',
    name: 'Robert Wilson',
    age: 72,
    gender: 'Male',
    email: 'r.wilson@email.com',
    phone: '+1 (555) 567-8901',
    disease: ' COPD',
    riskLevel: 'high',
    lastUpdated: new Date('2024-03-21'),
    personalInfo: {
      address: '654 Maple Dr, Seattle, WA 98101',
      bloodGroup: 'O-',
      height: 178,
      weight: 82,
      allergies: ['Codeine'],
    },
    medicalHistory: [
      { condition: 'COPD', diagnosedDate: new Date('2018-11-20'), notes: 'Former smoker, on oxygen therapy' },
      { condition: 'Hypertension', diagnosedDate: new Date('2017-04-15'), notes: 'Controlled with medication' },
    ],
    reports: [
      { id: 'r7', name: 'Chest X-Ray', url: '#', uploadedAt: new Date('2024-03-18'), type: 'Imaging' },
      { id: 'r8', name: 'Blood Gas Analysis', url: '#', uploadedAt: new Date('2024-03-12'), type: 'Lab Report' },
    ],
    symptomLogs: [
      { date: new Date('2024-03-21'), symptoms: ['Shortness of breath', 'Cough'], severity: 7, notes: 'Exacerbation' },
      { date: new Date('2024-03-19'), symptoms: ['Fatigue'], severity: 5, notes: '' },
    ],
    medicineAdherence: [
      { medicine: 'Spiriva', schedule: 'Once daily', taken: [true, true, false, true, true, true, false], missedDates: [new Date('2024-03-19'), new Date('2024-03-16')] },
      { medicine: 'Advair', schedule: 'Twice daily', taken: [true, true, true, true, true, true, true], missedDates: [] },
    ],
    vitals: {
      bp: [
        { date: new Date('2024-03-21'), value: '140/90' },
        { date: new Date('2024-03-20'), value: '138/88' },
        { date: new Date('2024-03-19'), value: '142/92' },
        { date: new Date('2024-03-18'), value: '139/89' },
        { date: new Date('2024-03-17'), value: '141/91' },
        { date: new Date('2024-03-16'), value: '137/87' },
        { date: new Date('2024-03-15'), value: '140/90' },
      ],
      sugar: [
        { date: new Date('2024-03-21'), value: 105 },
        { date: new Date('2024-03-20'), value: 102 },
        { date: new Date('2024-03-19'), value: 108 },
        { date: new Date('2024-03-18'), value: 104 },
        { date: new Date('2024-03-17'), value: 106 },
        { date: new Date('2024-03-16'), value: 103 },
        { date: new Date('2024-03-15'), value: 107 },
      ],
      heartRate: [
        { date: new Date('2024-03-21'), value: 85 },
        { date: new Date('2024-03-20'), value: 82 },
        { date: new Date('2024-03-19'), value: 88 },
        { date: new Date('2024-03-18'), value: 84 },
        { date: new Date('2024-03-17'), value: 86 },
        { date: new Date('2024-03-16'), value: 83 },
        { date: new Date('2024-03-15'), value: 87 },
      ],
    },
    emergencyContact: { name: 'Susan Wilson', phone: '+1 (555) 543-2109', relation: 'Wife' },
  },
];

export const mockAlerts: Alert[] = [
  {
    id: 'a1',
    patientId: 'p3',
    patientName: 'Michael Chen',
    type: 'emergency',
    message: 'Critical BP levels detected - 165/105 mmHg',
    severity: 'critical',
    createdAt: new Date('2024-03-22T10:30:00'),
    isRead: false,
  },
  {
    id: 'a2',
    patientId: 'p3',
    patientName: 'Michael Chen',
    type: 'missed_medicine',
    message: 'Missed Warfarin dose on Mar 19 and Mar 16',
    severity: 'high',
    createdAt: new Date('2024-03-22T09:15:00'),
    isRead: false,
  },
  {
    id: 'a3',
    patientId: 'p1',
    patientName: 'John Smith',
    type: 'high_risk',
    message: 'BP consistently above 140/90 for 7 days',
    severity: 'high',
    createdAt: new Date('2024-03-21T14:20:00'),
    isRead: true,
  },
  {
    id: 'a4',
    patientId: 'p5',
    patientName: 'Robert Wilson',
    type: 'abnormal_vitals',
    message: 'Oxygen saturation dropped to 88%',
    severity: 'high',
    createdAt: new Date('2024-03-21T11:45:00'),
    isRead: false,
  },
  {
    id: 'a5',
    patientId: 'p5',
    patientName: 'Robert Wilson',
    type: 'missed_medicine',
    message: 'Missed Spiriva dose on Mar 19 and Mar 16',
    severity: 'medium',
    createdAt: new Date('2024-03-20T16:30:00'),
    isRead: true,
  },
];

export const mockMessages: Message[] = [
  {
    id: 'm1',
    senderId: 'p2',
    senderName: 'Sarah Johnson',
    senderType: 'patient',
    receiverId: 'doctor1',
    content: 'Doctor, I have been experiencing some fatigue lately. Should I be concerned?',
    timestamp: new Date('2024-03-22T08:30:00'),
    isRead: true,
  },
  {
    id: 'm2',
    senderId: 'doctor1',
    senderName: 'Dr. Smith',
    senderType: 'doctor',
    receiverId: 'p2',
    content: 'Hi Sarah, fatigue can be common. How is your blood sugar? Please check and let me know.',
    timestamp: new Date('2024-03-22T09:15:00'),
    isRead: true,
  },
  {
    id: 'm3',
    senderId: 'p2',
    senderName: 'Sarah Johnson',
    senderType: 'patient',
    receiverId: 'doctor1',
    content: 'My fasting sugar was 128 this morning.',
    timestamp: new Date('2024-03-22T09:45:00'),
    isRead: false,
  },
  {
    id: 'm4',
    senderId: 'p1',
    senderName: 'John Smith',
    senderType: 'patient',
    receiverId: 'doctor1',
    content: 'Doctor, I missed my medication yesterday. What should I do?',
    timestamp: new Date('2024-03-21T18:20:00'),
    isRead: true,
  },
  {
    id: 'm5',
    senderId: 'doctor1',
    senderName: 'Dr. Smith',
    senderType: 'doctor',
    receiverId: 'p1',
    content: 'Take today\'s dose as scheduled. Do not double the dose. Monitor your BP closely.',
    timestamp: new Date('2024-03-21T19:00:00'),
    isRead: true,
  },
];

export const getDashboardStats = (): DashboardStats => {
  return {
    totalPatients: mockPatients.length,
    highRiskPatients: mockPatients.filter(p => p.riskLevel === 'high' || p.riskLevel === 'critical').length,
    activeAlerts: mockAlerts.filter(a => !a.isRead).length,
    newMessages: mockMessages.filter(m => !m.isRead && m.senderType === 'patient').length,
  };
};

export const getPatientById = (id: string): Patient | undefined => {
  return mockPatients.find(p => p.id === id);
};

export const searchPatients = (query: string, diseaseFilter?: string): Patient[] => {
  return mockPatients.filter(p => {
    const matchesQuery = p.name.toLowerCase().includes(query.toLowerCase()) ||
                        p.disease.toLowerCase().includes(query.toLowerCase());
    const matchesDisease = !diseaseFilter || diseaseFilter === 'all' || p.disease === diseaseFilter;
    return matchesQuery && matchesDisease;
  });
};

export const getDiseaseDistribution = () => {
  const distribution: Record<string, number> = {};
  mockPatients.forEach(p => {
    distribution[p.disease] = (distribution[p.disease] || 0) + 1;
  });
  return Object.entries(distribution).map(([name, value]) => ({ name, value }));
};

export const getRiskLevelDistribution = () => {
  const distribution: Record<string, number> = { low: 0, medium: 0, high: 0, critical: 0 };
  mockPatients.forEach(p => {
    distribution[p.riskLevel]++;
  });
  return [
    { name: 'Low', value: distribution.low, color: '#22c55e' },
    { name: 'Medium', value: distribution.medium, color: '#eab308' },
    { name: 'High', value: distribution.high, color: '#f97316' },
    { name: 'Critical', value: distribution.critical, color: '#ef4444' },
  ];
};
