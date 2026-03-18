const API_BASE = 'http://localhost:8080/api';

export type Priority = 'NONE' | 'LOW' | 'MEDIUM' | 'HIGH';

export type SmartListType = 'today' | 'scheduled' | 'all' | 'completed';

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
  listId: number | null;
}

export interface ReminderRequest {
  title: string;
  memo?: string;
  dueDate?: string;
  priority?: Priority;
  listId?: number;
}

export interface ReminderList {
  id: number;
  name: string;
  color: string;
  default: boolean;
  reminderCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface ReminderListRequest {
  name: string;
  color?: string;
}

export interface SmartListCounts {
  today: number;
  scheduled: number;
  all: number;
  completed: number;
}

// Reminder API
export async function fetchReminders(listId?: number): Promise<Reminder[]> {
  const params = listId ? `?listId=${listId}` : '';
  const res = await fetch(`${API_BASE}/reminders${params}`);
  return res.json();
}

export async function fetchSmartReminders(type: SmartListType): Promise<Reminder[]> {
  const urlMap: Record<SmartListType, string> = {
    today: '/reminders/today',
    scheduled: '/reminders/scheduled',
    all: '/reminders?completed=false',
    completed: '/reminders?completed=true',
  };
  const res = await fetch(`${API_BASE}${urlMap[type]}`);
  return res.json();
}

export async function fetchCounts(): Promise<SmartListCounts> {
  const res = await fetch(`${API_BASE}/reminders/counts`);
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
  const res = await fetch(`${API_BASE}/reminders/${id}/toggle`, { method: 'PATCH' });
  return res.json();
}

export async function deleteReminder(id: number): Promise<void> {
  await fetch(`${API_BASE}/reminders/${id}`, { method: 'DELETE' });
}

// ReminderList API
export async function fetchLists(): Promise<ReminderList[]> {
  const res = await fetch(`${API_BASE}/lists`);
  return res.json();
}

export async function createList(request: ReminderListRequest): Promise<ReminderList> {
  const res = await fetch(`${API_BASE}/lists`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });
  return res.json();
}

export async function updateList(id: number, request: ReminderListRequest): Promise<ReminderList> {
  const res = await fetch(`${API_BASE}/lists/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });
  return res.json();
}

export async function deleteList(id: number): Promise<void> {
  await fetch(`${API_BASE}/lists/${id}`, { method: 'DELETE' });
}
