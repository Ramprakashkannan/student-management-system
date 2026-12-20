import Chip from '@mui/material/Chip';

const COLOR_RULES = [
  {
    values: ['ACTIVE', 'ENABLED', 'PRESENT', 'APPROVED', 'PASS', 'COMPLETED', 'PAID', 'PUBLISHED'],
    color: 'success'
  },
  {
    values: ['INACTIVE', 'DISABLED', 'ABSENT', 'FAILED', 'FAIL', 'OVERDUE'],
    color: 'error'
  },
  { values: ['PENDING', 'LATE', 'EXCUSED', 'DRAFT'], color: 'warning' },
  { values: ['WAIVED'], color: 'info' }
];

function displayLabel(value) {
  return String(value)
    .replaceAll('_', ' ')
    .toLowerCase()
    .replace(/^./, (character) => character.toUpperCase());
}

export default function StatusChip({ value, fallback = '—' }) {
  if (value === null || value === undefined || value === '') {
    return fallback;
  }

  const normalized = String(value).toUpperCase();
  const rule = COLOR_RULES.find((item) => item.values.includes(normalized));

  return <Chip label={displayLabel(normalized)} color={rule?.color || 'default'} size="small" variant="outlined" />;
}
