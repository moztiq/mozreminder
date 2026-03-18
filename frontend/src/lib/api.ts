const API_BASE = 'http://localhost:8080/api';

export type Priority = 'NONE' | 'LOW' | 'MEDIUM' | 'HIGH';

export interface Reminder {
  id: number;
  title: string;
  memo: string | null;
  dueDate: string | null;
  priority: Priority;
  completed: boolean;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ReminderRequest {
  title: string;
  memo?: string;
  dueDate?: string;
  priority?: Priority;
}

export async function fetchReminders(): Promise<Reminder[]> {
  const res = await fetch(`${API_BASE}/reminders`);
  return res.json();
}

export async function createReminder(request: ReminderRequest): Promise<Reminder> {
  const res = await fetch(`${API_BASE}/reminders`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });
  return res.json();
}

export async function updateReminder(id: number, request: ReminderRequest): Promise<Reminder> {
  const res = await fetch(`${API_BASE}/reminders/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });
  return res.json();
}

export async function toggleReminder(id: number): Promise<Reminder> {
  const res = await fetch(`${API_BASE}/reminders/${id}/toggle`, {
    method: 'PATCH',
  });
  return res.json();
}

export async function deleteReminder(id: number): Promise<void> {
  await fetch(`${API_BASE}/reminders/${id}`, {
    method: 'DELETE',
  });
}
