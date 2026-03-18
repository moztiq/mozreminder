'use client';

import { useState, useEffect, useCallback } from 'react';
import {
  Reminder, ReminderRequest, ReminderList, ReminderListRequest,
  SmartListType, SmartListCounts,
  fetchReminders, fetchSmartReminders, fetchCounts,
  createReminder, updateReminder, toggleReminder, deleteReminder,
  fetchLists, createList, deleteList,
} from '@/lib/api';
import ReminderItem from '@/components/ReminderItem';
import AddReminder from '@/components/AddReminder';
import Sidebar from '@/components/Sidebar';

const smartLabels: Record<SmartListType, string> = {
  today: '오늘',
  scheduled: '예정',
  all: '전체',
  completed: '완료됨',
};

export default function Home() {
  const [reminders, setReminders] = useState<Reminder[]>([]);
  const [lists, setLists] = useState<ReminderList[]>([]);
  const [counts, setCounts] = useState<SmartListCounts>({ today: 0, scheduled: 0, all: 0, completed: 0 });
  const [selectedListId, setSelectedListId] = useState<number | null>(null);
  const [selectedSmart, setSelectedSmart] = useState<SmartListType | null>(null);

  const loadData = useCallback(async () => {
    const [listData, countData] = await Promise.all([fetchLists(), fetchCounts()]);
    setLists(listData);
    setCounts(countData);

    let reminderData: Reminder[];
    if (selectedSmart) {
      reminderData = await fetchSmartReminders(selectedSmart);
    } else if (selectedListId) {
      reminderData = await fetchReminders(selectedListId);
    } else {
      reminderData = await fetchReminders();
    }
    setReminders(reminderData);
  }, [selectedListId, selectedSmart]);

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
  let listName: string;
  let listColor: string;
  if (selectedSmart) {
    listName = smartLabels[selectedSmart];
    listColor = '#1C1C1E';
  } else if (selectedList) {
    listName = selectedList.name;
    listColor = selectedList.color;
  } else {
    listName = '전체';
    listColor = '#1C1C1E';
  }

  const showAddForm = !selectedSmart || selectedSmart === 'all';

  return (
    <div className="flex min-h-screen bg-gray-50">
      <Sidebar
        lists={lists}
        counts={counts}
        selectedListId={selectedListId}
        selectedSmart={selectedSmart}
        onSelectList={setSelectedListId}
        onSelectSmart={setSelectedSmart}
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

        {showAddForm && <AddReminder onAdd={handleCreateReminder} />}
      </main>
    </div>
  );
}
