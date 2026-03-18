'use client';

import { useState } from 'react';
import { ReminderList, ReminderListRequest } from '@/lib/api';
import ListForm from './ListForm';

interface SidebarProps {
  lists: ReminderList[];
  selectedListId: number | null;
  onSelectList: (id: number | null) => void;
  onCreateList: (request: ReminderListRequest) => void;
  onDeleteList: (id: number) => void;
}

export default function Sidebar({ lists, selectedListId, onSelectList, onCreateList, onDeleteList }: SidebarProps) {
  const [showForm, setShowForm] = useState(false);

  function handleCreate(request: ReminderListRequest) {
    onCreateList(request);
    setShowForm(false);
  }

  return (
    <aside className="w-[280px] min-h-screen bg-gray-100/80 border-r border-gray-200 p-4 flex flex-col">
      <h2 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-3">내 목록</h2>

      <nav className="space-y-1 flex-1">
        <button
          onClick={() => onSelectList(null)}
          className={`w-full flex items-center justify-between px-3 py-2 rounded-lg text-sm transition-colors ${
            selectedListId === null ? 'bg-blue-500/10 text-blue-600' : 'text-gray-700 hover:bg-gray-200/60'
          }`}
        >
          <span>전체</span>
        </button>

        {lists.map((list) => (
          <div key={list.id} className="group flex items-center">
            <button
              onClick={() => onSelectList(list.id)}
              className={`flex-1 flex items-center gap-2 px-3 py-2 rounded-lg text-sm transition-colors ${
                selectedListId === list.id ? 'bg-blue-500/10 text-blue-600' : 'text-gray-700 hover:bg-gray-200/60'
              }`}
            >
              <span className="w-3 h-3 rounded-full flex-shrink-0" style={{ backgroundColor: list.color }} />
              <span className="flex-1 text-left">{list.name}</span>
              {list.reminderCount > 0 && (
                <span className="text-gray-400 text-xs">{list.reminderCount}</span>
              )}
            </button>
            {!list.default && (
              <button
                onClick={() => onDeleteList(list.id)}
                className="opacity-0 group-hover:opacity-100 px-1 text-gray-400 hover:text-red-500 transition-opacity"
              >
                <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}>
                  <path strokeLinecap="round" strokeLinejoin="round" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            )}
          </div>
        ))}
      </nav>

      {showForm ? (
        <ListForm onSubmit={handleCreate} onCancel={() => setShowForm(false)} />
      ) : (
        <button
          onClick={() => setShowForm(true)}
          className="mt-4 px-3 py-2 text-sm text-blue-500 font-medium hover:text-blue-600"
        >
          + 목록 추가
        </button>
      )}
    </aside>
  );
}
