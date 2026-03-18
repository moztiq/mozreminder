'use client';

import { useState } from 'react';
import { Priority, ReminderRequest } from '@/lib/api';

interface AddReminderProps {
  onAdd: (request: ReminderRequest) => void;
}

export default function AddReminder({ onAdd }: AddReminderProps) {
  const [title, setTitle] = useState('');
  const [memo, setMemo] = useState('');
  const [dueDate, setDueDate] = useState('');
  const [priority, setPriority] = useState<Priority>('NONE');
  const [expanded, setExpanded] = useState(false);

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!title.trim()) return;
    onAdd({
      title: title.trim(),
      memo: memo.trim() || undefined,
      dueDate: dueDate || undefined,
      priority: priority !== 'NONE' ? priority : undefined,
    });
    setTitle('');
    setMemo('');
    setDueDate('');
    setPriority('NONE');
    setExpanded(false);
  }

  if (!expanded) {
    return (
      <button
        onClick={() => setExpanded(true)}
        className="mt-4 px-4 py-3 text-blue-500 font-medium hover:text-blue-600"
      >
        + 새로운 미리 알림
      </button>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="mt-4 bg-white rounded-xl shadow-sm p-4 space-y-3">
      <input
        type="text"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        placeholder="제목"
        autoFocus
        className="w-full px-3 py-2 border-b border-gray-200 text-gray-900 placeholder-gray-400 focus:outline-none focus:border-blue-500"
      />
      <input
        type="text"
        value={memo}
        onChange={(e) => setMemo(e.target.value)}
        placeholder="메모"
        className="w-full px-3 py-2 border-b border-gray-200 text-gray-900 placeholder-gray-400 focus:outline-none focus:border-blue-500 text-sm"
      />
      <div className="flex gap-3 items-center">
        <input
          type="date"
          value={dueDate}
          onChange={(e) => setDueDate(e.target.value)}
          className="px-3 py-1.5 border border-gray-200 rounded-lg text-sm text-gray-700 focus:outline-none focus:ring-1 focus:ring-blue-500"
        />
        <select
          value={priority}
          onChange={(e) => setPriority(e.target.value as Priority)}
          className="px-3 py-1.5 border border-gray-200 rounded-lg text-sm text-gray-700 focus:outline-none focus:ring-1 focus:ring-blue-500"
        >
          <option value="NONE">우선순위 없음</option>
          <option value="LOW">낮음</option>
          <option value="MEDIUM">보통</option>
          <option value="HIGH">높음</option>
        </select>
      </div>
      <div className="flex gap-2 justify-end">
        <button
          type="button"
          onClick={() => setExpanded(false)}
          className="px-4 py-2 text-sm text-gray-500 hover:text-gray-700"
        >
          취소
        </button>
        <button
          type="submit"
          className="px-4 py-2 text-sm bg-blue-500 text-white rounded-lg hover:bg-blue-600"
        >
          추가
        </button>
      </div>
    </form>
  );
}
