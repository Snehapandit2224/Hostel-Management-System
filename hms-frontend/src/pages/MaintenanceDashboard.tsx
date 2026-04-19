import React, { useState, useEffect } from "react";
import { maintenanceAPI } from "../api/client";
import { StatusBadge } from "../utils/statusBadges";
import { formatDate } from "../utils/formatters";
import { maintenanceTaskTransitions } from "../utils/stateTransitions";
import { Alert, AlertDescription, AlertTitle } from "../components/ui/alert";
import { Button } from "../components/ui/button";
import { Spinner } from "../components/ui/spinner";
import { Textarea } from "../components/ui/textarea";
import { FormSelect } from "../components/ui/form-select";
import { toast } from "../components/ui/toast";
import { getNotificationAudienceLabel } from "../utils/notificationAudience";

const MaintenanceDashboard: React.FC = () => {
    const [activeTab, setActiveTab] = useState<"tasks" | "notifications">("tasks");
    const [tasks, setTasks] = useState<any[]>([]);
    const [notifications, setNotifications] = useState<any[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const [formStates, setFormStates] = useState<Record<number, { status: string, notes: string, remarks: string }>>({});

    useEffect(() => {
        loadData();
    }, [activeTab]);

    useEffect(() => {
        if (error) toast.error(error);
    }, [error]);

    useEffect(() => {
        if (success) toast.success(success);
    }, [success]);

    const loadData = async () => {
        setLoading(true);
        setError(null);
        try {
            if (activeTab === "tasks") {
                const res = await maintenanceAPI.getMyTasks();
                const tasks = res.data.data || res.data || [];
                setTasks(tasks);
                const initialForms: any = {};
                tasks.forEach((t: any) => {
                    const nextStates = getNextStates(t.status);
                    // Auto-select first valid next state (or keep current if no transitions)
                    const defaultStatus = nextStates.length > 0 ? nextStates[0] : t.status;
                    initialForms[t.id] = { status: defaultStatus, notes: t.workNotes || "", remarks: t.qualityCheckRemarks || "" };
                });
                setFormStates(initialForms);
            } else {
                const res = await maintenanceAPI.getNotifications();
                const notifs = res.data.data || res.data || [];
                setNotifications(notifs);
            }
        } catch (err: any) {
            setError(err.response?.data?.message || "Failed to load data");
        } finally {
            setLoading(false);
        }
    };

    const handleUpdateTask = async (taskId: number) => {
        const form = formStates[taskId];
        try {
            setLoading(true);
            await maintenanceAPI.updateTaskStatus(taskId, {
                status: form.status,
                workNotes: form.notes,
                qualityCheckRemarks: form.remarks
            });
            setSuccess("Task updated successfully");
            // Clear form state to force re-sync after successful update
            setFormStates({...formStates, [taskId]: undefined});
            await new Promise(r => setTimeout(r, 300)); // Brief delay to ensure backend has processed
            loadData();
            setTimeout(() => setSuccess(null), 3000);
        } catch (err: any) {
            setError(err.response?.data?.message || "Failed to update task");
        } finally {
            setLoading(false);
        }
    };

    const handleMarkRead = async (id: number) => {
        try {
            await maintenanceAPI.markNotificationRead(id);
            setNotifications(notifications.map(n => n.id === id ? { ...n, isRead: true } : n));
        } catch (err: any) {
            setError("Failed to mark notification as read");
        }
    };

    const getNextStates = (current: string): string[] => {
        return (maintenanceTaskTransitions as Record<string, string[]>)[current] || [];
    };

    return (
        <div className="dashboard-shell bg-slate-50">
            <div className="max-w-4xl mx-auto">
                <header className="mb-8">
                    <h1 className="text-3xl font-extrabold text-gray-900 mb-2">Service Console</h1>
                    <p className="text-gray-500">Maintenance Management System</p>
                </header>

                <div className="flex space-x-4 mb-6">
                    <Button 
                        onClick={() => setActiveTab("tasks")}
                        variant={activeTab === "tasks" ? "default" : "outline"}
                        className="rounded-full"
                    >
                        My Tasks
                    </Button>
                    <Button 
                        onClick={() => setActiveTab("notifications")}
                        variant={activeTab === "notifications" ? "default" : "outline"}
                        className="rounded-full"
                    >
                        Notifications {notifications.filter(n => !n.isRead).length > 0 && <span className="ml-2 bg-red-500 text-white text-xs px-2 py-1 rounded-full">{notifications.filter(n => !n.isRead).length}</span>}
                    </Button>
                </div>

                {error && (
                    <Alert variant="destructive" className="mb-4">
                        <AlertTitle>Action Error</AlertTitle>
                        <AlertDescription>{error}</AlertDescription>
                    </Alert>
                )}
                {success && (
                    <Alert className="mb-4 border-emerald-200 bg-emerald-50 text-emerald-800">
                        <AlertTitle>Success</AlertTitle>
                        <AlertDescription>{success}</AlertDescription>
                    </Alert>
                )}

                {loading && (
                    <div className="flex flex-col items-center gap-3 text-center py-20 text-gray-500 font-medium">
                        <Spinner />
                        <p>Processing...</p>
                    </div>
                )}

                {!loading && activeTab === "tasks" && (
                    <div className="space-y-6">
                        {tasks.length === 0 && <div className="bg-white p-10 text-center rounded-xl border border-dashed border-gray-300">No active tasks assigned to you.</div>}
                        {tasks.map(task => {
                            const nextOptions = getNextStates(task.status);
                            const currentForm = formStates[task.id] || { status: task.status, notes: "", remarks: "" };
                            
                            return (
                                <div key={task.id} className="dashboard-card p-6 flex flex-col md:flex-row gap-6">
                                    <div className="flex-1">
                                        <div className="flex justify-between items-start mb-4">
                                            <div>
                                                <h3 className="text-xl font-bold text-gray-800">{task.complaintTitle}</h3>
                                                <p className="text-sm text-gray-500 mt-1">Location: <span className="font-semibold text-gray-700">{task.location || "N/A"}</span></p>
                                            </div>
                                            <StatusBadge status={task.status} />
                                        </div>

                                        <div className="space-y-4">
                                            <div>
                                                <label className="block text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">Work Log</label>
                                                <Textarea 
                                                    className="h-24"
                                                    placeholder="Describe progress, issues found, or steps taken..."
                                                    value={currentForm.notes}
                                                    onChange={e => setFormStates({...formStates, [task.id]: {...currentForm, notes: e.target.value}})}
                                                />
                                            </div>

                                            {(currentForm.status === "QUALITY_CHECK" || currentForm.status === "COMPLETED") && (
                                                <div>
                                                    <label className="block text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">Quality Control Remarks</label>
                                                    <Textarea 
                                                        className="bg-blue-50"
                                                        placeholder="Final verification notes..."
                                                        value={currentForm.remarks}
                                                        onChange={e => setFormStates({...formStates, [task.id]: {...currentForm, remarks: e.target.value}})}
                                                    />
                                                </div>
                                            )}
                                        </div>
                                    </div>

                                    <div className="md:w-64 border-l pl-0 md:pl-6 flex flex-col justify-between">
                                        <div>
                                            <label className="block text-xs font-bold text-gray-400 uppercase tracking-widest mb-2">Update Progress</label>
                                            <div className="flex gap-2 items-center mb-2">
                                                <span className="text-xs text-gray-600 bg-gray-100 px-2 py-1 rounded">Current: {task.status}</span>
                                            </div>
                                            <FormSelect
                                                value={currentForm.status}
                                                disabled={task.status === "COMPLETED"}
                                                onValueChange={value => setFormStates({...formStates, [task.id]: {...currentForm, status: value}})}
                                                options={nextOptions.map(opt => ({ value: opt, label: opt }))}
                                                className="mb-4"
                                            />
                                        </div>
                                        
                                        <Button 
                                            onClick={() => handleUpdateTask(task.id)}
                                            disabled={task.status === "COMPLETED"}
                                            className="w-full"
                                        >
                                            Submit Changes
                                        </Button>
                                        <p className="text-[10px] text-gray-400 mt-4 text-center">Last updated: {formatDate(task.updatedAt || task.createdAt)}</p>
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                )}

                {!loading && activeTab === "notifications" && (
                    <div className="dashboard-frame overflow-hidden">
                        {notifications.length === 0 && <div className="p-20 text-center text-gray-400">All caught up!</div>}
                        <div className="divide-y">
                            {notifications.map(n => (
                                <div key={n.id} className={`p-4 flex items-center justify-between hover:bg-gray-50 transition-colors ${!n.isRead ? "bg-blue-50/30" : ""}`}>
                                    <div className="flex-1 mr-4">
                                        <div className="flex items-center gap-2 mb-1">
                                            {!n.isRead && <span className="w-2 h-2 bg-blue-600 rounded-full"></span>}
                                            <p className={`text-sm ${!n.isRead ? "font-bold text-gray-900" : "text-gray-600"}`}>{n.message}</p>
                                        </div>
                                        <p className="text-[11px] text-slate-500">{getNotificationAudienceLabel(n)}</p>
                                        <span className="text-xs text-gray-400">{formatDate(n.createdAt)}</span>
                                    </div>
                                    {!n.isRead && (
                                        <Button 
                                            onClick={() => handleMarkRead(n.id)}
                                            variant="ghost"
                                            size="sm"
                                            className="text-xs font-bold text-blue-600 hover:text-blue-700 px-3 py-1 flex-shrink-0"
                                        >
                                            Mark read
                                        </Button>
                                    )}
                                </div>
                            ))}
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
};

export default MaintenanceDashboard;
