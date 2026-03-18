'use client';

import { useState } from 'react';
import { ReminderListRequest } from '@/lib/api';
import ColorPicker from './ColorPicker';

interface ListFormProps {
  onSubmit: (request: ReminderListRequest) => void;
  onCancel: () => void;
  initial?: { name: string; color: string };
}

export default function ListForm({ onSubmit, onCancel, initial }: ListFormProps) {
  const [name, setName] = useState(initial?.name || '');
  const [color, setColor] = useState(initial?.color || '#007AFF');

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim()) return;
    onSubmit({ name: name.trim(), color });
  }

  return (
    <form onSubmit={handleSubmit} className="p-3 space-y-3">
      <input
        type="text"
        value={name}
        onChange={(e) => setName(e.target.value)}
        placeholder="목록 이름"
        autoFocus
        className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-900 placeholder-gray-400 focus:outline-none focus:ring-1 focus:ring-blue-500"
      />
      <ColorPicker selected={color} onChange={setColor} />
      <div className="flex gap-2 justify-end">
        <button type="button" onClick={onCancel} className="px-3 py-1.5 text-sm text-gray-500">
          취소
        </button>
        <button type="submit" className="px-3 py-1.5 text-sm bg-blue-500 text-white rounded-lg">
          {initial ? '수정' : '추가'}
        </button>
      </div>
    </form>
  );
}
