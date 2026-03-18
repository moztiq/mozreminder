'use client';

import { Reminder } from '@/lib/api';

interface ReminderItemProps {
  reminder: Reminder;
  onToggle: (id: number) => void;
  onDelete: (id: number) => void;
}

export default function ReminderItem({ reminder, onToggle, onDelete }: ReminderItemProps) {
  return (
    <div className="flex items-center gap-3 px-4 py-3 border-b border-gray-200">
      <button
        onClick={() => onToggle(reminder.id)}
        className={`w-6 h-6 rounded-full border-2 flex items-center justify-center transition-colors ${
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

      <span className={`flex-1 text-base ${reminder.completed ? 'line-through text-gray-400' : 'text-gray-900'}`}>
        {reminder.title}
      </span>

      <button
        onClick={() => onDelete(reminder.id)}
        className="text-gray-400 hover:text-red-500 transition-colors"
      >
        <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M6 18L18 6M6 6l12 12" />
        </svg>
      </button>
    </div>
  );
}
