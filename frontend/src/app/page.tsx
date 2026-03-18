'use client';

import { useState, useEffect, useCallback } from 'react';
import {
  Reminder, ReminderRequest, ReminderList, ReminderListRequest,
  fetchReminders, createReminder, updateReminder, toggleReminder, deleteReminder,
  fetchLists, createList, deleteList,
} from '@/lib/api';
import ReminderItem from '@/components/ReminderItem';
import AddReminder from '@/components/AddReminder';
import Sidebar from '@/components/Sidebar';

export default function Home() {
  const [reminders, setReminders] = useState<Reminder[]>([]);
  const [lists, setLists] = useState<ReminderList[]>([]);
  const [selectedListId, setSelectedListId] = useState<number | null>(null);

  const loadData = useCallback(async () => {
    const [reminderData, listData] = await Promise.all([
      fetchReminders(selectedListId ?? undefined),
      fetchLists(),
    ]);
    setReminders(reminderData);
    setLists(listData);
  }, [selectedListId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  async function handleCreateReminder(request: ReminderRequest) {
    await createReminder({ ...request, listId: selectedListId ?? undefined });
    await loadData();
  }

  async function handleUpdateReminder(id: number, request: ReminderRequest) {
    await updateReminder(id, request);
    await loadData();
  }

  async function handleToggle(id: number) {
    await toggleReminder(id);
    await loadData();
  }

  async function handleDeleteReminder(id: number) {
    await deleteReminder(id);
    await loadData();
  }

  async function handleCreateList(request: ReminderListRequest) {
    await createList(request);
    await loadData();
  }

  async function handleDeleteList(id: number) {
    await deleteList(id);
    if (selectedListId === id) setSelectedListId(null);
    await loadData();
  }

  const selectedList = lists.find((l) => l.id === selectedListId);
  const listName = selectedList?.name || '전체';
  const listColor = selectedList?.color || '#1C1C1E';

  return (
    <div className="flex min-h-screen bg-gray-50">
      <Sidebar
        lists={lists}
        selectedListId={selectedListId}
        onSelectList={setSelectedListId}
        onCreateList={handleCreateList}
        onDeleteList={handleDeleteList}
      />

      <main className="flex-1 pt-12 px-8">
        <h1 className="text-3xl font-bold mb-8" style={{ color: listColor }}>
          {listName}
        </h1>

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
                onDelete={handleDeleteReminder}
                onUpdate={handleUpdateReminder}
              />
            ))
          )}
        </div>

        <AddReminder onAdd={handleCreateReminder} />
      </main>
    </div>
  );
}
