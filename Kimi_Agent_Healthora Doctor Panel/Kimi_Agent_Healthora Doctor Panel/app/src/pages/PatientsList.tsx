import { useState, useMemo, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, CardContent } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Search, Filter, UserPlus, ChevronRight, Heart, Droplets, Zap } from 'lucide-react';
import { format } from 'date-fns';
import { useAuth } from '@/contexts/AuthContext';
import { collection, query, onSnapshot } from 'firebase/firestore';
import { db } from '@/lib/firebase';

export default function PatientsList() {
  const navigate = useNavigate();
  const { doctorData } = useAuth();
  const [searchQuery, setSearchQuery] = useState('');
  const [diseaseFilter, setDiseaseFilter] = useState('all');
  const [riskFilter, setRiskFilter] = useState('all');
  const [patients, setPatients] = useState<any[]>([]);

  // Fetch real patients from Firebase
  useEffect(() => {
    if (!doctorData) {
      console.log('❌ No doctorData available');
      return;
    }
    
    console.log('🔍 Fetching patients for doctor:', doctorData.id);
    
    const patientsQuery = query(
      collection(db, 'patients')
    );
    
    const unsubscribePatients = onSnapshot(patientsQuery, (snapshot) => {
      const patientsData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      console.log('📋 Real patients fetched:', patientsData.length, 'patients');
      console.log('📋 Patient details:', patientsData);
      console.log('📋 First patient structure:', patientsData[0]);
      console.log('📋 All patient keys:', patientsData[0] ? Object.keys(patientsData[0]) : 'No patients');
      setPatients(patientsData);
    }, (error) => {
      console.error('❌ Error fetching patients:', error);
    });

    return () => unsubscribePatients();
  }, [doctorData]);

  // Get unique diseases for filter
  const diseases = useMemo(() => {
    const uniqueDiseases = [...new Set(patients.map((p: any) => p.disease || p.diseaseType).filter(Boolean))];
    return uniqueDiseases.sort();
  }, [patients]);

  // Filter patients
  const filteredPatients = useMemo(() => {
    const filtered = patients.filter((patient: any) => {
      // More lenient search - if patient has basic info, show them
      const hasBasicInfo = patient.email || patient.phone || patient.disease;
      if (!hasBasicInfo) return false;
      
      const matchesSearch = !searchQuery || 
        (patient.name && patient.name.toLowerCase().includes(searchQuery.toLowerCase())) ||
        ((patient.disease || patient.diseaseType) && (patient.disease || patient.diseaseType).toLowerCase().includes(searchQuery.toLowerCase())) ||
        (patient.email && patient.email.toLowerCase().includes(searchQuery.toLowerCase())) ||
        (patient.phone && patient.phone.toLowerCase().includes(searchQuery.toLowerCase()));
      
      const matchesDisease = diseaseFilter === 'all' || (patient.disease || patient.diseaseType) === diseaseFilter;
      const matchesRisk = riskFilter === 'all' || patient.riskLevel === riskFilter;
      
      return matchesSearch && matchesDisease && matchesRisk;
    });
    console.log('🔍 Filter logic:', {
      totalPatients: patients.length,
      searchQuery,
      diseaseFilter,
      riskFilter,
      filteredCount: filtered.length,
      firstPatient: patients[0]
    });
    return filtered;
  }, [patients, searchQuery, diseaseFilter, riskFilter]);

  const getRiskBadge = (risk: string) => {
    const styles = {
      low: 'bg-green-100 text-green-700 hover:bg-green-100',
      medium: 'bg-yellow-100 text-yellow-700 hover:bg-yellow-100',
      high: 'bg-orange-100 text-orange-700 hover:bg-orange-100',
      critical: 'bg-red-100 text-red-700 hover:bg-red-100',
    };
    return styles[risk as keyof typeof styles] || styles.low;
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Patients</h2>
          <p className="text-gray-500">Manage and monitor your patients</p>
        </div>
        <Button className="bg-blue-600 hover:bg-blue-700">
          <UserPlus className="h-4 w-4 mr-2" />
          Add New Patient
        </Button>
      </div>

      {/* Filters */}
      <Card className="border-0 shadow-sm">
        <CardContent className="p-4">
          <div className="flex flex-col md:flex-row gap-4">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-gray-400" />
              <Input
                placeholder="Search patients by name, disease, or email..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="pl-10"
              />
            </div>
            <div className="flex gap-4">
              <Select value={diseaseFilter} onValueChange={setDiseaseFilter}>
                <SelectTrigger className="w-48">
                  <Filter className="h-4 w-4 mr-2" />
                  <SelectValue placeholder="Filter by disease" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Diseases</SelectItem>
                  {diseases.map((disease) => (
                    <SelectItem key={disease} value={disease}>{disease}</SelectItem>
                  ))}
                </SelectContent>
              </Select>

              <Select value={riskFilter} onValueChange={setRiskFilter}>
                <SelectTrigger className="w-40">
                  <Filter className="h-4 w-4 mr-2" />
                  <SelectValue placeholder="Filter by risk" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Risk Levels</SelectItem>
                  <SelectItem value="low">Low</SelectItem>
                  <SelectItem value="medium">Medium</SelectItem>
                  <SelectItem value="high">High</SelectItem>
                  <SelectItem value="critical">Critical</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Results Count */}
      <div className="flex items-center justify-between">
        <p className="text-sm text-gray-500">
          Showing <span className="font-medium text-gray-900">{filteredPatients.length}</span> patients
        </p>
      </div>

      {/* Patients Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
        {filteredPatients.map((patient) => (
          <Card
            key={patient.id}
            className="border-0 shadow-sm hover:shadow-md transition-all cursor-pointer group"
            onClick={() => navigate(`/dashboard/patients/${patient.id}`)}
          >
            <CardContent className="p-5">
              <div className="flex items-start justify-between mb-4">
                <div className="flex items-center">
                  <Avatar className="h-12 w-12 mr-3">
                    <AvatarFallback className="bg-blue-100 text-blue-600 font-semibold">
                      {patient.name ? patient.name.split(' ').map((n: any) => n[0]).join('') : 
                       patient.email ? patient.email.charAt(0).toUpperCase() : 'P'}
                    </AvatarFallback>
                  </Avatar>
                  <div>
                    <h3 className="font-semibold text-gray-900 group-hover:text-blue-600 transition-colors">
                      {patient.name || patient.email || 'Unknown Patient'}
                    </h3>
                    <p className="text-sm text-gray-500">
                      {patient.age ? `${patient.age} years` : 'Age unknown'}{patient.gender ? `, ${patient.gender}` : ''}
                      {patient.email && !patient.name && ` • ${patient.email}`}
                    </p>
                  </div>
                </div>
                <Badge className={getRiskBadge(patient.riskLevel || 'low')}>
                  {patient.riskLevel ? patient.riskLevel.charAt(0).toUpperCase() + patient.riskLevel.slice(1) : 'Unknown'}
                </Badge>
              </div>

              <div className="space-y-2 mb-4">
                <div className="flex items-center text-sm">
                  <span className="text-gray-500 w-20">Disease:</span>
                  <span className="font-medium text-gray-700">{patient.disease || patient.diseaseType || 'Not specified'}</span>
                </div>
                <div className="flex items-center text-sm">
                  <span className="text-gray-500 w-20">Contact:</span>
                  <span className="text-gray-700">{patient.phone || patient.email || 'No contact info'}</span>
                </div>
                <div className="flex items-center text-sm">
                  <span className="text-gray-500 w-20">Updated:</span>
                  <span className="text-gray-700">{format(new Date(patient.updatedAt || Date.now()), 'MMM d, yyyy')}</span>
                </div>
              </div>

              <div className="border-t border-gray-100 pt-4">
                <p className="text-xs text-gray-500 mb-2">Latest Vitals</p>
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-4 text-xs">
                    <span className="flex items-center text-gray-600">
                      <Heart className="h-3 w-3 mr-1 text-red-500" />
                      BP: {patient.vitals?.bp?.[patient.vitals.bp.length - 1]?.value || 'N/A'}
                    </span>
                    <span className="flex items-center text-gray-600">
                      <Droplets className="h-3 w-3 mr-1 text-blue-500" />
                      Sugar: {patient.vitals?.sugar?.[patient.vitals.sugar.length - 1]?.value || 'N/A'}
                    </span>
                    <span className="flex items-center text-gray-600">
                      <Zap className="h-3 w-3 mr-1 text-yellow-500" />
                      HR: {patient.vitals?.heartRate?.[patient.vitals.heartRate.length - 1]?.value || 'N/A'}
                    </span>
                  </div>
                  <ChevronRight className="h-5 w-5 text-gray-400 group-hover:text-blue-600 transition-colors" />
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      {filteredPatients.length === 0 && (
        <Card className="border-0 shadow-sm">
          <CardContent className="p-12 text-center">
            <div className="mx-auto w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mb-4">
              <Search className="h-8 w-8 text-gray-400" />
            </div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">No patients found</h3>
            <p className="text-gray-500">Try adjusting your search or filters</p>
          </CardContent>
        </Card>
      )}
    </div>
  );
}
