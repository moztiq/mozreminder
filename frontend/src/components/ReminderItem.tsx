'use client';

import { useState } from 'react';
import { Reminder, ReminderRequest, Priority } from '@/lib/api';

interface ReminderItemProps {
  reminder: Reminder;
  onToggle: (id: number) => void;
  onDelete: (id: number) => void;
  onUpdate: (id: number, request: ReminderRequest) => void;
}

const priorityLabels: Record<Priority, string> = {
  NONE: '',
  LOW: '!',
  MEDIUM: '!!',
  HIGH: '!!!',
};

function formatDate(dateStr: string | null): string {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return `${date.getMonth() + 1}/${date.getDate()}`;
}

export default function ReminderItem({ reminder, onToggle, onDelete, onUpdate }: ReminderItemProps) {
  const [editing, setEditing] = useState(false);
  const [title, setTitle] = useState(reminder.title);
  const [memo, setMemo] = useState(reminder.memo || '');
  const [dueDate, setDueDate] = useState(reminder.dueDate || '');
  const [priority, setPriority] = useState<Priority>(reminder.priority);

  function handleSave() {
    onUpdate(reminder.id, {
      title: title.trim(),
      memo: memo.trim() || undefined,
      dueDate: dueDate || undefined,
      priority,
    });
    setEditing(false);
  }

  function handleKeyDown(e: React.KeyboardEvent) {
    if (e.key === 'Enter') handleSave();
    if (e.key === 'Escape') setEditing(false);
  }

  if (editing) {
    return (
      <div className="px-4 py-3 border-b border-gray-200 space-y-2">
        <input
          type="text"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          onKeyDown={handleKeyDown}
          autoFocus
          className="w-full text-base text-gray-900 focus:outline-none"
        />
        <input
          type="text"
          value={memo}
          onChange={(e) => setMemo(e.target.value)}
          placeholder="메모"
          className="w-full text-sm text-gray-500 focus:outline-none"
        />
        <div className="flex gap-3 items-center">
          <input
            type="date"
            value={dueDate}
            onChange={(e) => setDueDate(e.target.value)}
            className="text-sm text-gray-500 border border-gray-200 rounded px-2 py-1"
          />
          <select
            value={priority}
            onChange={(e) => setPriority(e.target.value as Priority)}
            className="text-sm text-gray-500 border border-gray-200 rounded px-2 py-1"
          >
            <option value="NONE">없음</option>
            <option value="LOW">낮음</option>
            <option value="MEDIUM">보통</option>
            <option value="HIGH">높음</option>
          </select>
          <button onClick={handleSave} className="text-sm text-blue-500 hover:text-blue-600">저장</button>
          <button onClick={() => setEditing(false)} className="text-sm text-gray-400 hover:text-gray-600">취소</button>
        </div>
      </div>
    );
  }

  return (
    <div className="flex items-start gap-3 px-4 py-3 border-b border-gray-200">
      <button
        onClick={() => onToggle(reminder.id)}
        className={`mt-0.5 w-6 h-6 rounded-full border-2 flex-shrink-0 flex items-center justify-center transition-colors ${
          reminder.completed
            ? 'bg-blue-500 border-blue-500 text-white'
            : 'border-gray-300 hover:border-blue-400'
        }`}
      >
        {reminder.completed && (
          <svg className="w-3.5 h-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={3}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
          </svg>
        )}
      </button>

      <div className="flex-1 min-w-0 cursor-pointer" onClick={() => setEditing(true)}>
        <div className="flex items-center gap-2">
          <span className={`text-base ${reminder.completed ? 'line-through text-gray-400' : 'text-gray-900'}`}>
            {reminder.title}
          </span>
          {priorityLabels[reminder.priority] && (
            <span className="text-blue-500 font-semibold text-sm">
              {priorityLabels[reminder.priority]}
            </span>
          )}
        </div>
        {(reminder.memo || reminder.dueDate) && (
          <div className="text-sm text-gray-400 mt-0.5">
            {reminder.memo && <span>{reminder.memo}</span>}
            {reminder.memo && reminder.dueDate && <span> · </span>}
            {reminder.dueDate && <span>{formatDate(reminder.dueDate)}</span>}
          </div>
        )}
      </div>

      <button
        onClick={() => onDelete(reminder.id)}
        className="mt-0.5 text-gray-400 hover:text-red-500 transition-colors"
      >
        <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M6 18L18 6M6 6l12 12" />
        </svg>
      </button>
    </div>
  );
}
