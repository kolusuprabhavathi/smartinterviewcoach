import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getInterview, submitAnswer, completeInterview } from '../../services/api';
import toast from 'react-hot-toast';

const InterviewSession = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [interview, setInterview] = useState(null);
    const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
    const [answer, setAnswer] = useState('');
    const [loading, setLoading] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [feedback, setFeedback] = useState(null);
    const [completed, setCompleted] = useState(false);
    const [questions, setQuestions] = useState([]);

    useEffect(() => {
        loadInterview();
    }, [id]);

    const loadInterview = async () => {
        try {
            const response = await getInterview(id);
            setInterview(response.data);
            
            if (response.data.questions) {
                const qs = response.data.questions.split('\n').filter(q => q.trim());
                setQuestions(qs);
            }
        } catch (error) {
            console.error('Error loading interview:', error);
            toast.error('Failed to load interview');
            navigate('/dashboard');
        } finally {
            setLoading(false);
        }
    };

    // ✅ FIXED: submitAnswer handler
    const handleSubmitAnswer = async () => {
        console.log('Submitting answer for question index:', currentQuestionIndex);
        console.log('Question ID being sent:', currentQuestionIndex + 1);
        console.log('Answer:', answer);
        
        if (!answer.trim()) {
            toast.error('Please write your answer');
            return;
        }

        setSubmitting(true);
        try {
            const response = await submitAnswer(id, {
                questionId: currentQuestionIndex + 1,
                answer: answer
            });
            
            console.log('Response from server:', response.data);
            setFeedback(response.data);
            toast.success('Answer submitted! ✅');
        } catch (error) {
            console.error('Error submitting answer:', error);
            console.error('Error response:', error.response);
            const errorMessage = error.response?.data?.message || error.message || 'Failed to submit answer';
            toast.error(errorMessage);
        } finally {
            setSubmitting(false);
        }
    };

    const handleNextQuestion = () => {
        setFeedback(null);
        setAnswer('');
        
        if (currentQuestionIndex < questions.length - 1) {
            setCurrentQuestionIndex(currentQuestionIndex + 1);
        } else {
            handleCompleteInterview();
        }
    };

    const handleCompleteInterview = async () => {
        try {
            const response = await completeInterview(id);
            setCompleted(true);
            toast.success('Interview completed! 🎉');
            alert(`🎉 Interview Complete!\n\nScore: ${Math.round(response.data.score)}%\n\n${response.data.summary}`);
            navigate('/dashboard');
        } catch (error) {
            console.error('Error completing interview:', error);
            toast.error('Failed to complete interview');
        }
    };

    if (loading) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-xl text-gray-600">Loading interview...</div>
            </div>
        );
    }

    if (!interview) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-xl text-red-500">Interview not found</div>
            </div>
        );
    }

    if (completed) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-center bg-white p-8 rounded-xl shadow-lg">
                    <h2 className="text-2xl font-bold text-green-600 mb-4">🎉 Interview Completed!</h2>
                    <button
                        onClick={() => navigate('/dashboard')}
                        className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition"
                    >
                        Back to Dashboard
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-100 py-8">
            <div className="max-w-3xl mx-auto px-4">
                {/* Header */}
                <div className="bg-white rounded-lg shadow p-6 mb-6">
                    <h1 className="text-2xl font-bold text-gray-800">{interview.title}</h1>
                    <p className="text-gray-600 mt-1">
                        Question {currentQuestionIndex + 1} of {questions.length}
                    </p>
                    <div className="w-full bg-gray-200 rounded-full h-2.5 mt-3">
                        <div 
                            className="bg-blue-600 h-2.5 rounded-full transition-all duration-300"
                            style={{ width: `${((currentQuestionIndex + 1) / questions.length) * 100}%` }}
                        ></div>
                    </div>
                </div>

                {/* Question */}
                <div className="bg-white rounded-lg shadow p-6 mb-6">
                    <h3 className="text-lg font-semibold text-gray-700 mb-3">📝 Question:</h3>
                    <p className="text-gray-800 text-lg">{questions[currentQuestionIndex]}</p>
                </div>

                {/* Answer Area */}
                <div className="bg-white rounded-lg shadow p-6 mb-6">
                    <h3 className="text-lg font-semibold text-gray-700 mb-3">✍️ Your Answer:</h3>
                    <textarea
                        className="w-full h-40 p-4 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent resize-none"
                        placeholder="Type your answer here..."
                        value={answer}
                        onChange={(e) => setAnswer(e.target.value)}
                        disabled={!!feedback}
                    />
                    {!feedback && (
                        <button
                            onClick={handleSubmitAnswer}
                            disabled={submitting}
                            className="mt-3 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition disabled:opacity-50"
                        >
                            {submitting ? 'Submitting...' : 'Submit Answer'}
                        </button>
                    )}
                </div>

                {/* Feedback */}
                {feedback && (
                    <div className="bg-white rounded-lg shadow p-6 mb-6">
                        <h3 className="text-lg font-semibold text-gray-700 mb-3">💡 Feedback:</h3>
                        <div className="grid grid-cols-2 gap-4 mb-4">
                            <div className="bg-green-50 p-3 rounded-lg">
                                <span className="text-sm text-gray-600">Clarity</span>
                                <p className="text-xl font-bold text-green-600">{feedback.clarityScore}/10</p>
                            </div>
                            <div className="bg-blue-50 p-3 rounded-lg">
                                <span className="text-sm text-gray-600">Relevance</span>
                                <p className="text-xl font-bold text-blue-600">{feedback.relevanceScore}/10</p>
                            </div>
                            <div className="bg-purple-50 p-3 rounded-lg">
                                <span className="text-sm text-gray-600">Confidence</span>
                                <p className="text-xl font-bold text-purple-600">{feedback.confidenceScore}/10</p>
                            </div>
                            <div className="bg-yellow-50 p-3 rounded-lg">
                                <span className="text-sm text-gray-600">Technical</span>
                                <p className="text-xl font-bold text-yellow-600">{feedback.technicalAccuracy}/10</p>
                            </div>
                        </div>
                        <div className="border-t pt-4 space-y-2">
                            <p className="text-gray-700"><strong>✅ Strengths:</strong> {feedback.strengths}</p>
                            <p className="text-gray-700"><strong>📈 Improvements:</strong> {feedback.areasForImprovement}</p>
                            <p className="text-gray-700"><strong>📝 Details:</strong> {feedback.detailedFeedback}</p>
                        </div>
                        <button
                            onClick={handleNextQuestion}
                            className="mt-4 bg-green-600 text-white px-6 py-2 rounded-lg hover:bg-green-700 transition"
                        >
                            {currentQuestionIndex < questions.length - 1 ? 'Next Question →' : 'Complete Interview 🎯'}
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
};

export default InterviewSession;