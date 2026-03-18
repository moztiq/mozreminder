'use client';

import { useState, useEffect } from 'react';
import { Reminder, fetchReminders, createReminder, toggleReminder, deleteReminder } from '@/lib/api';
import ReminderItem from '@/components/ReminderItem';

export default function Home() {
  const [reminders, setReminders] = useState<Reminder[]>([]);
  const [newTitle, setNewTitle] = useState('');

  useEffect(() => {
    loadReminders();
  }, []);

  async function loadReminders() {
    const data = await fetchReminders();
    setReminders(data);
  }

  async function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    if (!newTitle.trim()) return;
    await createReminder({ title: newTitle.trim() });
    setNewTitle('');
    await loadReminders();
  }

  async function handleToggle(id: number) {
    await toggleReminder(id);
    await loadReminders();
  }

  async function handleDelete(id: number) {
    await deleteReminder(id);
    await loadReminders();
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-2xl mx-auto pt-12 px-4">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">미리 알림</h1>

        <div className="bg-white rounded-xl shadow-sm overflow-hidden">
          {reminders.length === 0 ? (
            <div className="py-12 text-center text-gray-400">
              미리 알림 없음
            </div>
          ) : (
            reminders.map((reminder) => (
              <ReminderItem
                key={reminder.id}
                reminder={reminder}
                onToggle={handleToggle}
                onDelete={handleDelete}
              />
            ))
          )}
        </div>

        <form onSubmit={handleCreate} className="mt-4 flex gap-2">
          <input
            type="text"
            value={newTitle}
            onChange={(e) => setNewTitle(e.target.value)}
            placeholder="새로운 미리 알림"
            className="flex-1 px-4 py-3 rounded-xl border border-gray-200 bg-white text-gray-900 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
          />
          <button
            type="submit"
            className="px-6 py-3 bg-blue-500 text-white rounded-xl font-medium hover:bg-blue-600 transition-colors"
          >
            추가
          </button>
        </form>
      </div>
    </div>
  );
}
