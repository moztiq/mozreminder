'use client';

import { SmartListType, SmartListCounts } from '@/lib/api';
import SmartListCard from './SmartListCard';

interface SmartListGridProps {
  counts: SmartListCounts;
  selectedSmart: SmartListType | null;
  onSelect: (type: SmartListType | null) => void;
}

const types: SmartListType[] = ['today', 'scheduled', 'all', 'completed'];

export default function SmartListGrid({ counts, selectedSmart, onSelect }: SmartListGridProps) {
  return (
    <div className="grid grid-cols-2 gap-2 mb-4">
      {types.map((type) => (
        <SmartListCard
          key={type}
          type={type}
          count={counts[type]}
          selected={selectedSmart === type}
          onClick={() => onSelect(selectedSmart === type ? null : type)}
        />
      ))}
    </div>
  );
}
