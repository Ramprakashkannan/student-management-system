import Chip from '@mui/material/Chip';
import { ROLES } from '../utils/constants';

const COLORS = {
  [ROLES.ADMIN]: 'primary',
  [ROLES.TEACHER]: 'secondary',
  [ROLES.STUDENT]: 'success'
};

export default function RoleChip({ role, size = 'small' }) {
  if (!role) {
    return null;
  }

  return (
    <Chip
      label={role.charAt(0) + role.slice(1).toLowerCase()}
      color={COLORS[role] || 'default'}
      size={size}
      variant="outlined"
    />
  );
}
