'use client';

import { useState, useEffect } from 'react';
import { Reminder, ReminderRequest, fetchReminders, createReminder, updateReminder, toggleReminder, deleteReminder } from '@/lib/api';
import ReminderItem from '@/components/ReminderItem';
import AddReminder from '@/components/AddReminder';

export default function Home() {
  const [reminders, setReminders] = useState<Reminder[]>([]);

  useEffect(() => {
    loadReminders();
  }, []);

  async function loadReminders() {
    const data = await fetchReminders();
    setReminders(data);
  }

  async function handleCreate(request: ReminderRequest) {
    await createReminder(request);
    await loadReminders();
  }

  async function handleUpdate(id: number, request: ReminderRequest) {
    await updateReminder(id, request);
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
                onUpdate={handleUpdate}
              />
            ))
          )}
        </div>

        <AddReminder onAdd={handleCreate} />
      </div>
    </div>
  );
}
