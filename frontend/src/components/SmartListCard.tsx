'use client';

import { SmartListType } from '@/lib/api';

interface SmartListCardProps {
  type: SmartListType;
  count: number;
  selected: boolean;
  onClick: () => void;
}

const config: Record<SmartListType, { label: string; iconBg: string; icon: string }> = {
  today: { label: '오늘', iconBg: '#007AFF', icon: '📅' },
  scheduled: { label: '예정', iconBg: '#FF3B30', icon: '📆' },
  all: { label: '전체', iconBg: '#1C1C1E', icon: '📋' },
  completed: { label: '완료됨', iconBg: '#8E8E93', icon: '✓' },
};

export default function SmartListCard({ type, count, selected, onClick }: SmartListCardProps) {
  const { label, iconBg, icon } = config[type];

  return (
    <button
      onClick={onClick}
      className={`bg-white rounded-xl p-3 shadow-sm hover:shadow-md transition-shadow text-left ${
        selected ? 'ring-2 ring-blue-500' : ''
      }`}
    >
      <div className="flex items-start justify-between mb-2">
        <div
          className="w-8 h-8 rounded-full flex items-center justify-center text-white text-sm"
          style={{ backgroundColor: iconBg }}
        >
          {icon}
        </div>
        <span className="text-2xl font-bold text-gray-900">{count}</span>
      </div>
      <span className="text-sm font-medium text-gray-500">{label}</span>
    </button>
  );
}
