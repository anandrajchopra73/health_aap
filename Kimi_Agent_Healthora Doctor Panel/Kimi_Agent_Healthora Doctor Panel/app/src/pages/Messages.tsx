import React, { useState, useRef, useEffect } from 'react';
import { Card, CardHeader } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { Badge } from '@/components/ui/badge';
import { ScrollArea } from '@/components/ui/scroll-area';
import {
  Search,
  Send,
  Phone,
  Video,
  MoreVertical,
  Paperclip,
  Smile,
  Check,
  CheckCheck,
  MessageSquare,
} from 'lucide-react';
import { format } from 'date-fns';
import { useAuth } from '@/contexts/AuthContext';
import { collection, query, where, orderBy, onSnapshot, addDoc, serverTimestamp, doc, updateDoc } from 'firebase/firestore';
import { db } from '@/lib/firebase';

interface ChatMessage {
  id: string;
  senderId: string;
  receiverId: string;
  senderName: string;
  senderType: 'doctor' | 'patient';
  content?: string;
  text?: string;
  timestamp: Date;
  read: boolean;
  type?: string;
}

interface ChatUser {
  id: string;
  name: string;
  avatar?: string;
  lastMessage: string;
  lastMessageTime: Date;
  unreadCount: number;
  isOnline: boolean;
}

export default function Messages() {
  const { doctorData } = useAuth();
  const [selectedUser, setSelectedUser] = useState<ChatUser | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [patients, setPatients] = useState<any[]>([]);
  const [newMessage, setNewMessage] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const messagesEndRef = useRef<HTMLDivElement>(null);

  // Fetch real patients from Firestore
  useEffect(() => {
    if (!doctorData) return;
    
    const patientsQuery = query(
      collection(db, 'patients')
    );
    
    const unsubscribePatients = onSnapshot(patientsQuery, (snapshot) => {
      const patientsData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      setPatients(patientsData);
    });

    return () => unsubscribePatients();
  }, [doctorData]);

  // Fetch messages for selected patient
  useEffect(() => {
    if (!selectedUser || !doctorData) return;
    
    const messagesQuery = query(
      collection(db, 'messages'),
      where('patientId', '==', selectedUser.id),
      where('doctorId', '==', doctorData.id),
      orderBy('timestamp')
    );
    
    const unsubscribeMessages = onSnapshot(messagesQuery, (snapshot) => {
      const messagesData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data(),
        timestamp: doc.data().timestamp?.toDate()
      })) as ChatMessage[];
      setMessages(messagesData);
    });

    return () => unsubscribeMessages();
  }, [selectedUser, doctorData]);

  // Generate chat users from real patients
  const chatUsers: ChatUser[] = patients.map(patient => {
    const userMessages = messages.filter(m => 
      (m.senderId === patient.id && m.receiverId === doctorData?.id) ||
      (m.senderId === doctorData?.id && m.receiverId === patient.id)
    );
    const lastMessage = userMessages[userMessages.length - 1];
    const unreadCount = userMessages.filter(m => !m.read && m.senderType === 'patient').length;

    return {
      id: patient.id,
      name: patient.name || 'Unknown Patient',
      lastMessage: lastMessage?.content || lastMessage?.text || 'No messages yet',
      lastMessageTime: lastMessage?.timestamp || new Date(),
      unreadCount,
      isOnline: Math.random() > 0.5,
    };
  }).sort((a, b) => b.lastMessageTime.getTime() - a.lastMessageTime.getTime());

  const filteredUsers = chatUsers.filter(user =>
    user.name.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const selectedUserMessages = messages.filter(m =>
    selectedUser && (
      (m.senderId === selectedUser.id && m.receiverId === doctorData?.id) ||
      (m.senderId === doctorData?.id && m.receiverId === selectedUser.id)
    )
  );

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [selectedUserMessages]);

  const sendMessage = async () => {
    if (!newMessage.trim() || !selectedUser || !doctorData) return;

    try {
      await addDoc(collection(db, 'messages'), {
        patientId: selectedUser.id,
        doctorId: doctorData.id,
        senderId: doctorData.id,
        receiverId: selectedUser.id,
        text: newMessage,
        timestamp: serverTimestamp(),
        read: false,
        type: "TEXT"
      });
      setNewMessage('');
    } catch (error) {
      console.error('Error sending message:', error);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  };

  const markAsRead = (userId: string) => {
    setMessages(prev => prev.map(m =>
      m.senderId === userId && !m.isRead ? { ...m, isRead: true } : m
    ));
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div>
        <h2 className="text-2xl font-bold text-gray-900">Messages</h2>
        <p className="text-gray-500">Communicate with your patients</p>
      </div>

      <Card className="border-0 shadow-sm h-[calc(100vh-220px)] min-h-[500px]">
        <div className="flex h-full">
          {/* Sidebar - User List */}
          <div className="w-80 border-r border-gray-200 flex flex-col">
            <CardHeader className="pb-4">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-gray-400" />
                <Input
                  placeholder="Search patients..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="pl-10"
                />
              </div>
            </CardHeader>
            <ScrollArea className="flex-1">
              <div className="space-y-1 px-2">
                {filteredUsers.map((user) => (
                  <button
                    key={user.id}
                    onClick={() => {
                      setSelectedUser(user);
                      markAsRead(user.id);
                    }}
                    className={`w-full flex items-center gap-3 p-3 rounded-lg transition-colors text-left ${
                      selectedUser?.id === user.id
                        ? 'bg-blue-50'
                        : 'hover:bg-gray-50'
                    }`}
                  >
                    <div className="relative">
                      <Avatar className="h-10 w-10">
                        <AvatarFallback className="bg-blue-100 text-blue-600 text-sm">
                          {user.name.split(' ').map(n => n[0]).join('')}
                        </AvatarFallback>
                      </Avatar>
                      {user.isOnline && (
                        <span className="absolute bottom-0 right-0 h-3 w-3 bg-green-500 border-2 border-white rounded-full"></span>
                      )}
                    </div>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center justify-between">
                        <p className={`font-medium truncate ${selectedUser?.id === user.id ? 'text-blue-900' : 'text-gray-900'}`}>
                          {user.name}
                        </p>
                        <span className="text-xs text-gray-400">
                          {format(user.lastMessageTime, 'h:mm a')}
                        </span>
                      </div>
                      <p className="text-sm text-gray-500 truncate">{user.lastMessage}</p>
                    </div>
                    {user.unreadCount > 0 && (
                      <Badge className="bg-blue-600 text-white">
                        {user.unreadCount}
                      </Badge>
                    )}
                  </button>
                ))}
              </div>
            </ScrollArea>
          </div>

          {/* Chat Area */}
          <div className="flex-1 flex flex-col">
            {selectedUser ? (
              <>
                {/* Chat Header */}
                <div className="h-16 border-b border-gray-200 flex items-center justify-between px-6">
                  <div className="flex items-center gap-3">
                    <Avatar className="h-10 w-10">
                      <AvatarFallback className="bg-blue-100 text-blue-600">
                        {selectedUser.name.split(' ').map(n => n[0]).join('')}
                      </AvatarFallback>
                    </Avatar>
                    <div>
                      <p className="font-medium text-gray-900">{selectedUser.name}</p>
                      <p className="text-xs text-green-600">
                        {selectedUser.isOnline ? 'Online' : 'Offline'}
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <Button variant="ghost" size="icon">
                      <Phone className="h-5 w-5 text-gray-600" />
                    </Button>
                    <Button variant="ghost" size="icon">
                      <Video className="h-5 w-5 text-gray-600" />
                    </Button>
                    <Button variant="ghost" size="icon">
                      <MoreVertical className="h-5 w-5 text-gray-600" />
                    </Button>
                  </div>
                </div>

                {/* Messages */}
                <ScrollArea className="flex-1 p-4">
                  <div className="space-y-4">
                    {selectedUserMessages.length === 0 ? (
                      <div className="text-center py-12">
                        <MessageSquare className="h-12 w-12 text-gray-300 mx-auto mb-4" />
                        <p className="text-gray-500">No messages yet</p>
                        <p className="text-sm text-gray-400">Start a conversation with {selectedUser.name}</p>
                      </div>
                    ) : (
                      selectedUserMessages.map((message, index) => {
                        const isDoctor = message.senderType === 'doctor';
                        const showDate = index === 0 || 
                          format(message.timestamp, 'yyyy-MM-dd') !== 
                          format(selectedUserMessages[index - 1].timestamp, 'yyyy-MM-dd');

                        return (
                          <React.Fragment key={message.id}>
                            {showDate && (
                              <div className="flex justify-center">
                                <span className="text-xs text-gray-400 bg-gray-100 px-3 py-1 rounded-full">
                                  {format(message.timestamp, 'MMMM d, yyyy')}
                                </span>
                              </div>
                            )}
                            <div className={`flex ${isDoctor ? 'justify-end' : 'justify-start'}`}>
                              <div className={`max-w-[70%] ${isDoctor ? 'order-2' : 'order-1'}`}>
                                <div
                                  className={`px-4 py-2 rounded-2xl ${
                                    isDoctor
                                      ? 'bg-blue-600 text-white rounded-br-none'
                                      : 'bg-gray-100 text-gray-900 rounded-bl-none'
                                  }`}
                                >
                                  <p className="text-sm">{message.content || message.text}</p>
                                </div>
                                <div className={`flex items-center gap-1 mt-1 ${isDoctor ? 'justify-end' : 'justify-start'}`}>
                                  <span className="text-xs text-gray-400">
                                    {format(message.timestamp, 'h:mm a')}
                                  </span>
                                  {isDoctor && (
                                    message.isRead ? (
                                      <CheckCheck className="h-3 w-3 text-blue-500" />
                                    ) : (
                                      <Check className="h-3 w-3 text-gray-400" />
                                    )
                                  )}
                                </div>
                              </div>
                            </div>
                          </React.Fragment>
                        );
                      })
                    )}
                    <div ref={messagesEndRef} />
                  </div>
                </ScrollArea>

                {/* Message Input */}
                <div className="h-20 border-t border-gray-200 p-4">
                  <div className="flex items-center gap-2">
                    <Button variant="ghost" size="icon">
                      <Paperclip className="h-5 w-5 text-gray-500" />
                    </Button>
                    <Input
                      placeholder="Type a message..."
                      value={newMessage}
                      onChange={(e) => setNewMessage(e.target.value)}
                      onKeyPress={handleKeyPress}
                      className="flex-1"
                    />
                    <Button variant="ghost" size="icon">
                      <Smile className="h-5 w-5 text-gray-500" />
                    </Button>
                    <Button onClick={sendMessage} disabled={!newMessage.trim()}>
                      <Send className="h-4 w-4 mr-2" />
                      Send
                    </Button>
                  </div>
                </div>
              </>
            ) : (
              <div className="flex-1 flex flex-col items-center justify-center text-gray-400">
                <MessageSquare className="h-16 w-16 mb-4" />
                <p className="text-lg font-medium text-gray-600">Select a patient to start messaging</p>
                <p className="text-sm">Choose from the list on the left</p>
              </div>
            )}
          </div>
        </div>
      </Card>
    </div>
  );
}
