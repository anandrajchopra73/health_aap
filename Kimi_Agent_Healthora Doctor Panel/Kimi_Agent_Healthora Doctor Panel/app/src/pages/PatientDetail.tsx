import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import {
  ArrowLeft,
  Phone,
  Mail,
  MapPin,
  AlertTriangle,
  Heart,
  Droplets,
  Zap,
  MessageSquare,
  Bell,
  User,
} from 'lucide-react';
import { doc, onSnapshot } from 'firebase/firestore';
import { db } from '@/lib/firebase';

export default function PatientDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('overview');
  const [patient, setPatient] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  // Fetch real patient data from Firebase
  useEffect(() => {
    if (!id) return;
    
    console.log('🔍 Fetching patient details for ID:', id);
    
    const patientRef = doc(db, 'patients', id);
    
    const unsubscribe = onSnapshot(patientRef, (doc) => {
      if (doc.exists()) {
        const patientData = {
          id: doc.id,
          ...doc.data()
        };
        console.log('📋 Patient data fetched:', patientData);
        setPatient(patientData);
      } else {
        console.log('❌ Patient not found with ID:', id);
        setPatient(null);
      }
      setLoading(false);
    }, (error) => {
      console.error('❌ Error fetching patient:', error);
      setPatient(null);
      setLoading(false);
    });

    return () => unsubscribe();
  }, [id]);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!patient) {
    return (
      <div className="flex flex-col items-center justify-center h-96">
        <div className="h-16 w-16 bg-gray-100 rounded-full flex items-center justify-center mb-4">
          <User className="h-8 w-8 text-gray-400" />
        </div>
        <h2 className="text-xl font-semibold text-gray-900 mb-2">Patient not found</h2>
        <Button onClick={() => navigate('/dashboard/patients')} variant="outline">
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Patients
        </Button>
      </div>
    );
  }

  const getRiskBadge = (risk: string) => {
    const styles = {
      low: 'bg-green-100 text-green-700 hover:bg-green-100',
      medium: 'bg-yellow-100 text-yellow-700 hover:bg-yellow-100',
      high: 'bg-orange-100 text-orange-700 hover:bg-orange-100',
      critical: 'bg-red-100 text-red-700 hover:bg-red-100',
    };
    return styles[risk as keyof typeof styles] || styles.medium;
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center gap-4">
        <Button variant="outline" size="sm" onClick={() => navigate('/dashboard/patients')}>
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back
        </Button>
        <div className="flex-1">
          <div className="flex items-center gap-3">
            <Avatar className="h-12 w-12">
              <AvatarFallback className="bg-blue-100 text-blue-600 font-semibold text-lg">
                {patient.name ? patient.name.split(' ').map((n: any) => n[0]).join('') : 
                 patient.email ? patient.email.charAt(0).toUpperCase() : 'P'}
              </AvatarFallback>
            </Avatar>
            <div>
              <h2 className="text-2xl font-bold text-gray-900">{patient.name || patient.email || 'Unknown Patient'}</h2>
              <p className="text-gray-500">
                {patient.age ? `${patient.age} years` : 'Age unknown'} • 
                {patient.gender || 'Gender unknown'} • 
                {patient.disease || patient.diseaseType || 'Disease unknown'}
              </p>
            </div>
          </div>
        </div>
        <div className="flex gap-2">
          <Badge className={getRiskBadge(patient.riskLevel || 'medium')}>
            {patient.riskLevel ? `${patient.riskLevel.charAt(0).toUpperCase() + patient.riskLevel.slice(1)} Risk` : 'Medium Risk'}
          </Badge>
          <Button variant="outline" size="sm">
            <MessageSquare className="h-4 w-4 mr-2" />
            Message
          </Button>
          <Button variant="outline" size="sm">
            <Bell className="h-4 w-4 mr-2" />
            Notify Family
          </Button>
        </div>
      </div>

      <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
        <TabsList className="grid w-full grid-cols-4 lg:w-auto lg:inline-grid">
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="history">History</TabsTrigger>
          <TabsTrigger value="treatment">Treatment</TabsTrigger>
          <TabsTrigger value="vitals">Vitals</TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          {/* Personal Info */}
          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg">Personal Information</CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center">
                <Mail className="h-4 w-4 text-gray-400 mr-3" />
                <span className="text-sm text-gray-600">{patient.email || 'No email provided'}</span>
              </div>
              <div className="flex items-center">
                <Phone className="h-4 w-4 text-gray-400 mr-3" />
                <span className="text-sm text-gray-600">{patient.phone || 'No phone provided'}</span>
              </div>
              <div className="flex items-start">
                <MapPin className="h-4 w-4 text-gray-400 mr-3 mt-0.5" />
                <span className="text-sm text-gray-600">Address not provided</span>
              </div>
              <Separator />
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <p className="text-xs text-gray-500">Blood Group</p>
                  <p className="text-sm font-medium">Not specified</p>
                </div>
                <div>
                  <p className="text-xs text-gray-500">Height</p>
                  <p className="text-sm font-medium">Not specified</p>
                </div>
                <div>
                  <p className="text-xs text-gray-500">Weight</p>
                  <p className="text-sm font-medium">{patient.weightKg || 'Not specified'} kg</p>
                </div>
                <div>
                  <p className="text-xs text-gray-500">BMI</p>
                  <p className="text-sm font-medium">Not calculated</p>
                </div>
              </div>
              <Separator />
              <div>
                <p className="text-xs text-gray-500 mb-2">Allergies</p>
                <div className="flex flex-wrap gap-2">
                  <Badge variant="secondary" className="bg-red-50 text-red-700">
                    No known allergies
                  </Badge>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Emergency Contact */}
          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg flex items-center">
                <AlertTriangle className="h-5 w-5 mr-2 text-orange-600" />
                Emergency Contact
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div>
                <p className="text-xs text-gray-500">Name</p>
                <p className="text-sm font-medium">Emergency contact not provided</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">Relationship</p>
                <p className="text-sm font-medium">Not specified</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">Phone</p>
                <p className="text-sm font-medium">Not provided</p>
              </div>
              <Button className="w-full" variant="outline">
                <Phone className="h-4 w-4 mr-2" />
                Call Emergency Contact
              </Button>
            </CardContent>
          </Card>
        </TabsContent>

        {/* History Tab */}
        <TabsContent value="history" className="space-y-6">
          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg">Medical History</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <div className="p-4 bg-gray-50 rounded-lg">
                  <div className="flex items-start justify-between">
                    <div>
                      <h4 className="font-medium text-gray-900">Medical History</h4>
                      <p className="text-sm text-gray-600 mt-1">{patient.medicalHistory || 'No medical history recorded'}</p>
                    </div>
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg">Recent Reports</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                <div className="p-4 bg-gray-50 rounded-lg">
                  <p className="text-sm text-gray-500">No reports available</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Treatment Tab */}
        <TabsContent value="treatment" className="space-y-6">
          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg">Current Symptoms</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                <div className="p-4 bg-gray-50 rounded-lg">
                  <p className="text-sm text-gray-600">{patient.currentSymptoms || 'No current symptoms recorded'}</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg">Medicine Adherence</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <div className="p-4 bg-gray-50 rounded-lg">
                  <p className="text-sm text-gray-500">No medicine data available</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Vitals Tab */}
        <TabsContent value="vitals" className="space-y-6">
          <Card className="border-0 shadow-sm">
            <CardHeader>
              <CardTitle className="text-lg">Vital Signs</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div className="text-center p-4 bg-red-50 rounded-lg">
                  <Heart className="h-8 w-8 text-red-600 mx-auto mb-2" />
                  <p className="text-sm text-gray-600">Blood Pressure</p>
                  <p className="text-2xl font-bold text-gray-900">120/80</p>
                  <p className="text-xs text-gray-500">Normal</p>
                </div>
                <div className="text-center p-4 bg-blue-50 rounded-lg">
                  <Droplets className="h-8 w-8 text-blue-600 mx-auto mb-2" />
                  <p className="text-sm text-gray-600">Blood Sugar</p>
                  <p className="text-2xl font-bold text-gray-900">95</p>
                  <p className="text-xs text-gray-500">mg/dL</p>
                </div>
                <div className="text-center p-4 bg-yellow-50 rounded-lg">
                  <Zap className="h-8 w-8 text-yellow-600 mx-auto mb-2" />
                  <p className="text-sm text-gray-600">Heart Rate</p>
                  <p className="text-2xl font-bold text-gray-900">72</p>
                  <p className="text-xs text-gray-500">bpm</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}
