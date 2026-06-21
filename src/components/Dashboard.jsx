import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { getUserInterviews, startInterview } from '../services/api';
import { logout, getCurrentUser } from '../services/auth';
import toast from 'react-hot-toast';
import { 
    PlusCircleIcon, 
    ArrowRightOnRectangleIcon,
    ChartBarIcon,
    CalendarIcon,
    ClockIcon,
    CheckCircleIcon
} from '@heroicons/react/24/outline';

const Dashboard = () => {
    const navigate = useNavigate();
    const [interviews, setInterviews] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showSetup, setShowSetup] = useState(false);
    const [user, setUser] = useState(null);
    const [setupData, setSetupData] = useState({
        title: '',
        interviewType: 'TECHNICAL',
        difficultyLevel: 'INTERMEDIATE',
        numberOfQuestions: 3
    });

    useEffect(() => {
        const currentUser = getCurrentUser();
        setUser(currentUser);
        loadInterviews();
    }, []);

    const loadInterviews = async () => {
        try {
            const response = await getUserInterviews();
            setInterviews(response.data);
        } catch (error) {
            toast.error('Failed to load interviews');
        } finally {
            setLoading(false);
        }
    };

    const handleStartInterview = async (e) => {
        e.preventDefault();
        if (!setupData.title.trim()) {
            toast.error('Please enter a title');
            return;
        }
        try {
            const response = await startInterview(setupData);
            toast.success('Interview started! Good luck! 🎯');
            setShowSetup(false);
            navigate(`/interview/${response.data.id}`);
        } catch (error) {
            console.error('Error starting interview:', error);
            toast.error('Failed to start interview');
        }
    };

    const handleLogout = () => {
        logout();
        toast.success('Logged out successfully');
        navigate('/login');
    };

    const totalInterviews = interviews.length;
    const completedInterviews = interviews.filter(i => i.status === 'COMPLETED').length;
    const inProgressInterviews = interviews.filter(i => i.status === 'IN_PROGRESS').length;

    return (
        <div className="min-h-screen bg-gray-50">
            {/* Navbar */}
            <nav className="bg-white shadow-md sticky top-0 z-10">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="flex justify-between items-center h-16">
                        <div className="flex items-center space-x-3">
                            <div className="h-10 w-10 bg-blue-600 rounded-xl flex items-center justify-center shadow-md">
                                <span className="text-xl">🎯</span>
                            </div>
                            <h1 className="text-xl font-bold text-gray-800">Smart Interview Coach</h1>
                        </div>
                        <div className="flex items-center space-x-4">
                            <span className="text-sm text-gray-600 hidden sm:block">
                                Welcome, {user?.email || 'User'}
                            </span>
                            <button
                                onClick={handleLogout}
                                className="flex items-center gap-2 text-gray-600 hover:text-gray-900 transition-colors px-3 py-2 rounded-lg hover:bg-gray-100"
                            >
                                <ArrowRightOnRectangleIcon className="h-5 w-5" />
                                <span className="hidden sm:inline">Logout</span>
                            </button>
                        </div>
                    </div>
                </div>
            </nav>

            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Stats Cards */}
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
                    <div className="bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transition-shadow">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm text-gray-500 font-medium">Total Interviews</p>
                                <p className="text-3xl font-bold text-gray-900">{totalInterviews}</p>
                            </div>
                            <div className="h-12 w-12 bg-blue-100 rounded-xl flex items-center justify-center">
                                <ChartBarIcon className="h-6 w-6 text-blue-600" />
                            </div>
                        </div>
                    </div>

                    <div className="bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transition-shadow">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm text-gray-500 font-medium">Completed</p>
                                <p className="text-3xl font-bold text-green-600">{completedInterviews}</p>
                            </div>
                            <div className="h-12 w-12 bg-green-100 rounded-xl flex items-center justify-center">
                                <CheckCircleIcon className="h-6 w-6 text-green-600" />
                            </div>
                        </div>
                    </div>

                    <div className="bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transition-shadow">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm text-gray-500 font-medium">In Progress</p>
                                <p className="text-3xl font-bold text-yellow-600">{inProgressInterviews}</p>
                            </div>
                            <div className="h-12 w-12 bg-yellow-100 rounded-xl flex items-center justify-center">
                                <ClockIcon className="h-6 w-6 text-yellow-600" />
                            </div>
                        </div>
                    </div>

                    <div className="bg-white rounded-2xl shadow-md p-6 hover:shadow-lg transition-shadow">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm text-gray-500 font-medium">Average Score</p>
                                <p className="text-3xl font-bold text-purple-600">--</p>
                            </div>
                            <div className="h-12 w-12 bg-purple-100 rounded-xl flex items-center justify-center">
                                <ChartBarIcon className="h-6 w-6 text-purple-600" />
                            </div>
                        </div>
                    </div>
                </div>

                {/* Start Interview Button */}
                <button
                    onClick={() => setShowSetup(true)}
                    className="mb-8 bg-blue-600 text-white px-8 py-4 rounded-2xl hover:bg-blue-700 transition-all duration-200 shadow-lg hover:shadow-xl flex items-center gap-3 text-lg font-medium"
                >
                    <PlusCircleIcon className="h-6 w-6" />
                    Start New Interview
                </button>

                {/* Interview Setup Modal */}
                {showSetup && (
                    <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
                        <div className="bg-white rounded-3xl p-8 max-w-md w-full shadow-2xl animate-fadeIn">
                            <div className="text-center mb-6">
                                <div className="h-16 w-16 bg-blue-100 rounded-2xl flex items-center justify-center mx-auto mb-4">
                                    <span className="text-3xl">🎯</span>
                                </div>
                                <h2 className="text-2xl font-bold text-gray-900">Setup Interview</h2>
                                <p className="text-gray-500 text-sm">Customize your practice session</p>
                            </div>
                            <form onSubmit={handleStartInterview}>
                                <div className="space-y-4">
                                    <div>
                                        <label className="block text-sm font-medium text-gray-700 mb-1">
                                            Interview Title *
                                        </label>
                                        <input
                                            type="text"
                                            placeholder="e.g., Java Developer Interview"
                                            className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all"
                                            value={setupData.title}
                                            onChange={(e) => setSetupData({...setupData, title: e.target.value})}
                                            required
                                        />
                                    </div>
                                    <div>
                                        <label className="block text-sm font-medium text-gray-700 mb-1">
                                            Interview Type
                                        </label>
                                        <select
                                            className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all appearance-none bg-white"
                                            value={setupData.interviewType}
                                            onChange={(e) => setSetupData({...setupData, interviewType: e.target.value})}
                                        >
                                            <option value="TECHNICAL">💻 Technical</option>
                                            <option value="BEHAVIORAL">🧠 Behavioral</option>
                                            <option value="GENERAL">📋 General</option>
                                        </select>
                                    </div>
                                    <div>
                                        <label className="block text-sm font-medium text-gray-700 mb-1">
                                            Difficulty Level
                                        </label>
                                        <select
                                            className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all appearance-none bg-white"
                                            value={setupData.difficultyLevel}
                                            onChange={(e) => setSetupData({...setupData, difficultyLevel: e.target.value})}
                                        >
                                            <option value="BEGINNER">🌱 Beginner</option>
                                            <option value="INTERMEDIATE">🌿 Intermediate</option>
                                            <option value="ADVANCED">🚀 Advanced</option>
                                        </select>
                                    </div>
                                    <div>
                                        <label className="block text-sm font-medium text-gray-700 mb-1">
                                            Number of Questions
                                        </label>
                                        <input
                                            type="number"
                                            min="1"
                                            max="10"
                                            className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all"
                                            value={setupData.numberOfQuestions}
                                            onChange={(e) => setSetupData({...setupData, numberOfQuestions: parseInt(e.target.value)})}
                                        />
                                    </div>
                                </div>
                                <div className="flex gap-3 mt-6">
                                    <button
                                        type="submit"
                                        className="flex-1 bg-blue-600 text-white px-4 py-3 rounded-xl hover:bg-blue-700 transition-all font-medium"
                                    >
                                        Start Interview
                                    </button>
                                    <button
                                        type="button"
                                        onClick={() => setShowSetup(false)}
                                        className="flex-1 bg-gray-200 text-gray-800 px-4 py-3 rounded-xl hover:bg-gray-300 transition-all font-medium"
                                    >
                                        Cancel
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                )}

                {/* Interviews List */}
                <div className="bg-white rounded-2xl shadow-md overflow-hidden">
                    <div className="px-6 py-4 border-b border-gray-200 bg-gray-50/50">
                        <h2 className="text-lg font-semibold text-gray-800 flex items-center gap-2">
                            <CalendarIcon className="h-5 w-5 text-blue-600" />
                            Your Interview History
                        </h2>
                    </div>
                    <ul className="divide-y divide-gray-200">
                        {loading ? (
                            <li className="px-6 py-12 text-center text-gray-500">
                                Loading your interviews...
                            </li>
                        ) : interviews.length === 0 ? (
                            <li className="px-6 py-12 text-center">
                                <div className="text-6xl mb-4">📝</div>
                                <p className="text-gray-500 text-lg">No interviews yet</p>
                                <p className="text-gray-400 text-sm">Start your first interview to begin practicing!</p>
                            </li>
                        ) : (
                            interviews.map((interview) => (
                                <li 
                                    key={interview.id} 
                                    className="px-6 py-4 hover:bg-gray-50 cursor-pointer transition-colors"
                                    onClick={() => navigate(`/interview/${interview.id}`)}
                                >
                                    <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3">
                                        <div>
                                            <h3 className="text-lg font-medium text-gray-800">{interview.title}</h3>
                                            <div className="flex items-center gap-3 mt-1">
                                                <span className="text-sm text-gray-500">{interview.interviewType}</span>
                                                <span className="text-sm text-gray-500">•</span>
                                                <span className="text-sm text-gray-500">{interview.difficultyLevel}</span>
                                            </div>
                                        </div>
                                        <div className="text-right">
                                            <span className={`px-2 py-1 text-xs rounded-full ${
                                                interview.status === 'COMPLETED' ? 'bg-green-100 text-green-800' :
                                                interview.status === 'IN_PROGRESS' ? 'bg-yellow-100 text-yellow-800' :
                                                'bg-gray-100 text-gray-800'
                                            }`}>
                                                {interview.status}
                                            </span>
                                        </div>
                                    </div>
                                </li>
                            ))
                        )}
                    </ul>
                </div>
            </div>
        </div>
    );
};

// ✅ THIS IS THE IMPORTANT PART - Make sure this is at the end
export default Dashboard;