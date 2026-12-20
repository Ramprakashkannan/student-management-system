import { useMemo, useState } from 'react';
import AddIcon from '@mui/icons-material/Add';
import LockResetIcon from '@mui/icons-material/LockReset';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import IconButton from '@mui/material/IconButton';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TableSortLabel from '@mui/material/TableSortLabel';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import { userApi } from '../api/resources.js';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useRequest } from '../hooks/useRequest.js';
import { formatDateTime } from '../utils/formatters.js';
import ResetPasswordDialog from './ResetPasswordDialog.jsx';
import UserFormDialog from './UserFormDialog.jsx';

const PAGE_SIZE = 10;
const SORTABLE_COLUMNS = {
  email: 'email',
  role: 'role',
  createdAt: 'createdAt'
};

export default function UsersPage() {
  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [sortBy, setSortBy] = useState('id');
  const [direction, setDirection] = useState('asc');
  const [formOpen, setFormOpen] = useState(false);
  const [resetTarget, setResetTarget] = useState(null);
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const { data, error, loading, reload } = useRequest(
    () => userApi.list({ search, page, size: PAGE_SIZE, sortBy, direction }),
    [search, page, sortBy, direction]
  );

  const handleSort = (columnId) => {
    if (!SORTABLE_COLUMNS[columnId]) return;
    if (sortBy === columnId) {
      setDirection((current) => (current === 'asc' ? 'desc' : 'asc'));
    } else {
      setSortBy(columnId);
      setDirection('asc');
    }
    setPage(0);
  };

  const handleSearchSubmit = (event) => {
    event.preventDefault();
    setPage(0);
    setSearch(searchInput.trim());
  };

  const handleSearchClear = () => {
    setSearchInput('');
    setSearch('');
    setPage(0);
  };

  const handleSaved = async (message = 'Account created.') => {
    setFormOpen(false);
    setResetTarget(null);
    await reload({ search, page, size: PAGE_SIZE, sortBy, direction });
    setFeedback({ open: true, message, severity: 'success' });
  };

  const columns = useMemo(
    () => [
      {
        id: 'email',
        label: (
          <TableSortLabel
            active={sortBy === 'email'}
            direction={sortBy === 'email' ? direction : 'asc'}
            onClick={() => handleSort('email')}
          >
            Login email
          </TableSortLabel>
        ),
        render: (row) => row.email || '-'
      },
      {
        id: 'role',
        label: (
          <TableSortLabel
            active={sortBy === 'role'}
            direction={sortBy === 'role' ? direction : 'asc'}
            onClick={() => handleSort('role')}
          >
            Role
          </TableSortLabel>
        ),
        render: (row) => <StatusChip value={row.role} />
      },
      {
        id: 'profile',
        label: 'Linked profile',
        render: (row) => {
          if (!row.studentId && !row.teacherId) return '—';
          const code = row.rollNumber || row.teacherCode;
          return `${row.studentId ? 'Student' : 'Teacher'}${code ? ` · ${code}` : ''}${row.fullName ? ` · ${row.fullName}` : ''}`;
        }
      },
      {
        id: 'enabled',
        label: 'Account',
        render: (row) => <StatusChip value={row.enabled ? 'ENABLED' : 'DISABLED'} />
      },
      {
        id: 'lastLoginAt',
        label: 'Last login',
        render: (row) => formatDateTime(row.lastLoginAt)
      },
      {
        id: 'createdAt',
        label: (
          <TableSortLabel
            active={sortBy === 'createdAt'}
            direction={sortBy === 'createdAt' ? direction : 'asc'}
            onClick={() => handleSort('createdAt')}
          >
            Created
          </TableSortLabel>
        ),
        render: (row) => formatDateTime(row.createdAt)
      }
    ],
    [direction, sortBy]
  );

  return (
    <>
      <PageHeader
        title="Users"
        subtitle="Create and review login accounts. Passwords are never shown."
        actions={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setFormOpen(true)}>
            Add Account
          </Button>
        }
      />

      <Paper sx={{ p: 2, mb: 2 }}>
        <Box component="form" onSubmit={handleSearchSubmit}>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} alignItems={{ sm: 'center' }}>
            <TextField
              label="Search accounts"
              placeholder="Login email"
              value={searchInput}
              onChange={(event) => setSearchInput(event.target.value)}
              size="small"
              fullWidth
            />
            <Stack direction="row" spacing={1}>
              <Button type="submit" variant="contained">
                Search
              </Button>
              <Button type="button" variant="outlined" onClick={handleSearchClear} disabled={!search && !searchInput}>
                Clear
              </Button>
            </Stack>
          </Stack>
        </Box>
      </Paper>

      <ErrorAlert message={error} onRetry={() => reload({ search, page, size: PAGE_SIZE, sortBy, direction })} />

      <Paper sx={{ p: 2 }}>
        <DataTable
          columns={columns}
          rows={data?.content || []}
          loading={loading}
          emptyMessage="No accounts found."
          page={page}
          total={data?.totalElements || 0}
          rowsPerPage={PAGE_SIZE}
          onPageChange={(_event, nextPage) => setPage(nextPage)}
          onRowsPerPageChange={() => {}}
          actions={(row) => (
            <Tooltip title="Reset password">
              <IconButton
                size="small"
                aria-label={`Reset password for ${row.email}`}
                onClick={() => setResetTarget(row)}
              >
                <LockResetIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          )}
        />
      </Paper>

      <UserFormDialog open={formOpen} onClose={() => setFormOpen(false)} onSaved={handleSaved} />
      <ResetPasswordDialog
        open={Boolean(resetTarget)}
        account={resetTarget}
        onClose={() => setResetTarget(null)}
        onSaved={handleSaved}
      />

      <FeedbackSnackbar
        open={feedback.open}
        message={feedback.message}
        severity={feedback.severity}
        onClose={() => setFeedback((current) => ({ ...current, open: false }))}
      />
    </>
  );
}
