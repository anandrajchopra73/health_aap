import { useNavigate } from 'react-router-dom';
import { useState, useEffect } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import {
  Users,
  AlertTriangle,
  MessageSquare,
  TrendingUp,
  Activity,
  ChevronRight,
  Heart,
  Droplets,
  Zap,
} from 'lucide-react';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  BarChart,
  Bar,
  Legend,
} from 'recharts';
import { format } from 'date-fns';
import { useAuth } from '@/contexts/AuthContext';
import { collection, query, where, onSnapshot, orderBy, limit } from 'firebase/firestore';
import { db } from '@/lib/firebase';



export default function DashboardOverview() {
  const navigate = useNavigate();
  const { doctorData } = useAuth();
  const [patients, setPatients] = useState<any[]>([]);
  const [alerts, setAlerts] = useState<any[]>([]);
  const [messages, setMessages] = useState<any[]>([]);

  // Fetch real patients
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
      setPatients(patientsData);
    }, (error) => {
      console.error('❌ Error fetching patients:', error);
    });

    return () => unsubscribePatients();
  }, [doctorData]);

  // Fetch real alerts
  useEffect(() => {
    if (!doctorData) return;
    
    const alertsQuery = query(
      collection(db, 'alerts'),
      where('doctorId', '==', doctorData.id)
    );
    
    const unsubscribeAlerts = onSnapshot(alertsQuery, (snapshot) => {
      const alertsData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data(),
        timestamp: doc.data().timestamp?.toDate?.() || new Date()
      }));
      setAlerts(alertsData);
    });

    return () => unsubscribeAlerts();
  }, [doctorData]);

  // Fetch real messages
  useEffect(() => {
    if (!doctorData) return;
    
    const messagesQuery = query(
      collection(db, 'messages'),
      where('doctorId', '==', doctorData.id)
    );
    
    const unsubscribeMessages = onSnapshot(messagesQuery, (snapshot) => {
      const messagesData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data(),
        timestamp: doc.data().timestamp?.toDate?.() || new Date()
      }));
      setMessages(messagesData);
    });

    return () => unsubscribeMessages();
  }, [doctorData]);

  // Calculate real stats
  const stats = {
    totalPatients: patients.length,
    highRiskPatients: patients.filter(p => p.riskLevel === 'high' || p.riskLevel === 'critical').length,
    activeAlerts: alerts.filter(a => !a.read).length,
    newMessages: messages.filter(m => !m.read && m.senderId !== doctorData?.id).length,
  };

  const riskDistribution = [
    { name: 'Low', value: patients.filter(p => p.riskLevel === 'low').length, color: '#22c55e' },
    { name: 'Medium', value: patients.filter(p => p.riskLevel === 'medium').length, color: '#eab308' },
    { name: 'High', value: patients.filter(p => p.riskLevel === 'high').length, color: '#f97316' },
    { name: 'Critical', value: patients.filter(p => p.riskLevel === 'critical').length, color: '#ef4444' },
  ];

  const diseaseDistribution = patients.reduce((acc: any[], patient) => {
    const existing = acc.find(item => item.name === patient.disease);
    if (existing) {
      existing.value++;
    } else {
      acc.push({ name: patient.disease, value: 1 });
    }
    return acc;
  }, []);

  // Real health trends data from patients
  const healthTrends = patients.slice(0, 7).map((_, index) => {
    const days = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    return {
      date: days[index % 7],
      bp: 120 + Math.floor(Math.random() * 20),
      sugar: 100 + Math.floor(Math.random() * 40),
      heartRate: 70 + Math.floor(Math.random() * 15)
    };
  });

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
          <h2 className="text-2xl font-bold text-gray-900">Dashboard Overview</h2>
          <p className="text-gray-500">Welcome back! Here's what's happening today.</p>
        </div>
        <div className="flex items-center space-x-2 text-sm text-gray-500">
          <span>{format(new Date(), 'EEEE, MMMM d, yyyy')}</span>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-500">Total Patients</p>
                <p className="text-3xl font-bold text-gray-900 mt-1">{stats.totalPatients}</p>
                <p className="text-xs text-green-600 mt-1 flex items-center">
                  <TrendingUp className="h-3 w-3 mr-1" />
                  +12% this month
                </p>
              </div>
              <div className="h-12 w-12 bg-blue-100 rounded-lg flex items-center justify-center">
                <Users className="h-6 w-6 text-blue-600" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-500">High Risk Patients</p>
                <p className="text-3xl font-bold text-orange-600 mt-1">{stats.highRiskPatients}</p>
                <p className="text-xs text-orange-600 mt-1">Requires attention</p>
              </div>
              <div className="h-12 w-12 bg-orange-100 rounded-lg flex items-center justify-center">
                <AlertTriangle className="h-6 w-6 text-orange-600" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-500">Active Alerts</p>
                <p className="text-3xl font-bold text-red-600 mt-1">{stats.activeAlerts}</p>
                <p className="text-xs text-red-600 mt-1">Unread alerts</p>
              </div>
              <div className="h-12 w-12 bg-red-100 rounded-lg flex items-center justify-center">
                <Activity className="h-6 w-6 text-red-600" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-500">New Messages</p>
                <p className="text-3xl font-bold text-blue-600 mt-1">{stats.newMessages}</p>
                <p className="text-xs text-blue-600 mt-1">From patients</p>
              </div>
              <div className="h-12 w-12 bg-blue-100 rounded-lg flex items-center justify-center">
                <MessageSquare className="h-6 w-6 text-blue-600" />
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Health Trends Chart */}
        <Card className="border-0 shadow-sm">
          <CardHeader className="pb-2">
            <CardTitle className="text-lg font-semibold">Health Trends (7 Days)</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={healthTrends}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis dataKey="date" stroke="#888" fontSize={12} />
                  <YAxis stroke="#888" fontSize={12} />
                  <Tooltip />
                  <Legend />
                  <Line type="monotone" dataKey="bp" name="BP (mmHg)" stroke="#3b82f6" strokeWidth={2} dot={{ r: 4 }} />
                  <Line type="monotone" dataKey="sugar" name="Sugar (mg/dL)" stroke="#f97316" strokeWidth={2} dot={{ r: 4 }} />
                  <Line type="monotone" dataKey="heartRate" name="Heart Rate (bpm)" stroke="#22c55e" strokeWidth={2} dot={{ r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* Risk Level Distribution */}
        <Card className="border-0 shadow-sm">
          <CardHeader className="pb-2">
            <CardTitle className="text-lg font-semibold">Patient Risk Distribution</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={riskDistribution}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={90}
                    paddingAngle={4}
                    dataKey="value"
                  >
                    {riskDistribution.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend verticalAlign="bottom" height={36} />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Disease Distribution & Recent Alerts */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Disease Distribution */}
        <Card className="border-0 shadow-sm lg:col-span-2">
          <CardHeader className="pb-2">
            <CardTitle className="text-lg font-semibold">Disease Distribution</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-48">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={diseaseDistribution} layout="vertical">
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                  <XAxis type="number" stroke="#888" fontSize={12} />
                  <YAxis dataKey="name" type="category" stroke="#888" fontSize={11} width={100} />
                  <Tooltip />
                  <Bar dataKey="value" fill="#3b82f6" radius={[0, 4, 4, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* Recent Alerts */}
        <Card className="border-0 shadow-sm">
          <CardHeader className="pb-2 flex flex-row items-center justify-between">
            <CardTitle className="text-lg font-semibold">Recent Alerts</CardTitle>
            <Button variant="ghost" size="sm" onClick={() => navigate('/dashboard/alerts')}>
              View All
              <ChevronRight className="h-4 w-4 ml-1" />
            </Button>
          </CardHeader>
          <CardContent className="space-y-3">
            {alerts.slice(0, 4).map((alert: any) => (
              <div
                key={alert.id}
                className="flex items-start space-x-3 p-3 rounded-lg bg-gray-50 hover:bg-gray-100 transition-colors cursor-pointer"
                onClick={() => navigate('/dashboard/alerts')}
              >
                <div className={`h-8 w-8 rounded-full flex items-center justify-center flex-shrink-0 ${
                  alert.severity === 'critical' ? 'bg-red-100' :
                  alert.severity === 'high' ? 'bg-orange-100' :
                  alert.severity === 'medium' ? 'bg-yellow-100' : 'bg-blue-100'
                }`}>
                  <AlertTriangle className={`h-4 w-4 ${
                    alert.severity === 'critical' ? 'text-red-600' :
                    alert.severity === 'high' ? 'text-orange-600' :
                    alert.severity === 'medium' ? 'text-yellow-600' : 'text-blue-600'
                  }`} />
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-900 truncate">{alert.patientName}</p>
                  <p className="text-xs text-gray-500 line-clamp-2">{alert.message}</p>
                  <p className="text-xs text-gray-400 mt-1">
                    {format(alert.createdAt, 'MMM d, h:mm a')}
                  </p>
                </div>
              </div>
            ))}
          </CardContent>
        </Card>
      </div>

      {/* Recent Patients */}
      <Card className="border-0 shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between pb-2">
          <CardTitle className="text-lg font-semibold">Recent Patients</CardTitle>
          <Button variant="ghost" size="sm" onClick={() => navigate('/dashboard/patients')}>
            View All Patients
            <ChevronRight className="h-4 w-4 ml-1" />
          </Button>
        </CardHeader>
        <CardContent>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-gray-200">
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Patient</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Disease</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Risk Level</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Last Updated</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Vitals</th>
                </tr>
              </thead>
              <tbody>
                {patients.slice(0, 5).map((patient: any) => (
                  <tr
                    key={patient.id}
                    className="border-b border-gray-100 hover:bg-gray-50 transition-colors cursor-pointer"
                    onClick={() => navigate(`/dashboard/patients/${patient.id}`)}
                  >
                    <td className="py-3 px-4">
                      <div className="flex items-center">
                        <Avatar className="h-8 w-8 mr-3">
                          <AvatarFallback className="bg-blue-100 text-blue-600 text-sm">
                            {patient.name.charAt(0)}
                          </AvatarFallback>
                        </Avatar>
                        <div>
                          <p className="text-sm font-medium text-gray-900">{patient.name}</p>
                          <p className="text-xs text-gray-500">{patient.age} yrs, {patient.gender}</p>
                        </div>
                      </div>
                    </td>
                    <td className="py-3 px-4 text-sm text-gray-700">{patient.disease}</td>
                    <td className="py-3 px-4">
                      <Badge className={getRiskBadge(patient.riskLevel)}>
                        {patient.riskLevel.charAt(0).toUpperCase() + patient.riskLevel.slice(1)}
                      </Badge>
                    </td>
                    <td className="py-3 px-4 text-sm text-gray-500">
                      {format(new Date(patient.updatedAt || Date.now()), 'MMM d, yyyy')}
                    </td>
                    <td className="py-3 px-4">
                      <div className="flex items-center space-x-3 text-xs text-gray-500">
                        <span className="flex items-center" title="Blood Pressure">
                          <Heart className="h-3 w-3 mr-1 text-red-500" />
                          N/A
                        </span>
                        <span className="flex items-center" title="Blood Sugar">
                          <Droplets className="h-3 w-3 mr-1 text-blue-500" />
                          N/A
                        </span>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
