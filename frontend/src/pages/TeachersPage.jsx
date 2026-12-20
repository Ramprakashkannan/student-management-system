import { useMemo, useState } from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import IconButton from '@mui/material/IconButton';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TableSortLabel from '@mui/material/TableSortLabel';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import AddIcon from '@mui/icons-material/Add';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useRequest } from '../hooks/useRequest.js';
import { teacherApi } from '../api/resources.js';
import { getApiErrorMessage } from '../utils/api.js';
import { ROLES } from '../utils/constants.js';
import { formatDate } from '../utils/formatters.js';
import TeacherFormDialog from './TeacherFormDialog.jsx';

const PAGE_SIZE = 10;
const SORTABLE_COLUMNS = {
  teacherCode: 'teacherCode',
  fullName: 'fullName',
  email: 'email',
  department: 'department',
  hireDate: 'hireDate'
};

export default function TeachersPage() {
  const { hasRole } = useAuth();
  const isAdmin = hasRole(ROLES.ADMIN);

  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [sortBy, setSortBy] = useState('id');
  const [direction, setDirection] = useState('asc');

  const [formOpen, setFormOpen] = useState(false);
  const [editingTeacher, setEditingTeacher] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleteError, setDeleteError] = useState('');
  const [deleting, setDeleting] = useState(false);
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const { data, error, loading, reload } = useRequest(
    () => teacherApi.list({ search, page, size: PAGE_SIZE, sortBy, direction }),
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

  const openCreate = () => {
    setEditingTeacher(null);
    setFormOpen(true);
  };

  const openEdit = (teacher) => {
    setEditingTeacher(teacher);
    setFormOpen(true);
  };

  const closeForm = () => {
    if (!deleting) {
      setFormOpen(false);
      setEditingTeacher(null);
    }
  };

  const handleSaved = async (message = 'Teacher saved.') => {
    setFormOpen(false);
    setEditingTeacher(null);
    await reload({ search, page, size: PAGE_SIZE, sortBy, direction });
    setFeedback({ open: true, message, severity: 'success' });
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    setDeleteError('');
    try {
      await teacherApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      const nextPage = data?.content?.length === 1 && page > 0 ? page - 1 : page;
      if (nextPage !== page) {
        setPage(nextPage);
      } else {
        await reload({ search, page, size: PAGE_SIZE, sortBy, direction });
      }
      setFeedback({ open: true, message: 'Teacher deleted.', severity: 'success' });
    } catch (requestError) {
      setDeleteError(getApiErrorMessage(requestError, 'Unable to delete teacher.'));
    } finally {
      setDeleting(false);
    }
  };

  const columns = useMemo(
    () => [
      {
        id: 'teacherCode',
        label: (
          <TableSortLabel
            active={sortBy === 'teacherCode'}
            direction={sortBy === 'teacherCode' ? direction : 'asc'}
            onClick={() => handleSort('teacherCode')}
          >
            Code
          </TableSortLabel>
        ),
        render: (row) => row.teacherCode || '—'
      },
      {
        id: 'fullName',
        label: (
          <TableSortLabel
            active={sortBy === 'fullName'}
            direction={sortBy === 'fullName' ? direction : 'asc'}
            onClick={() => handleSort('fullName')}
          >
            Name
          </TableSortLabel>
        ),
        render: (row) => row.fullName || '—'
      },
      {
        id: 'email',
        label: (
          <TableSortLabel
            active={sortBy === 'email'}
            direction={sortBy === 'email' ? direction : 'asc'}
            onClick={() => handleSort('email')}
          >
            Email
          </TableSortLabel>
        ),
        render: (row) => row.email || '—'
      },
      {
        id: 'department',
        label: (
          <TableSortLabel
            active={sortBy === 'department'}
            direction={sortBy === 'department' ? direction : 'asc'}
            onClick={() => handleSort('department')}
          >
            Department
          </TableSortLabel>
        ),
        render: (row) => row.department || '—'
      },
      {
        id: 'employmentStatus',
        label: 'Status',
        render: (row) => <StatusChip value={row.employmentStatus} />
      },
      {
        id: 'hireDate',
        label: (
          <TableSortLabel
            active={sortBy === 'hireDate'}
            direction={sortBy === 'hireDate' ? direction : 'asc'}
            onClick={() => handleSort('hireDate')}
          >
            Hire Date
          </TableSortLabel>
        ),
        render: (row) => formatDate(row.hireDate)
      }
    ],
    [direction, sortBy]
  );

  return (
    <>
      <PageHeader
        title="Teachers"
        subtitle="Manage teacher records and employment details."
        actions={
          isAdmin ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
              Add Teacher
            </Button>
          ) : null
        }
      />

      <Paper sx={{ p: 2, mb: 2 }}>
        <Box component="form" onSubmit={handleSearchSubmit}>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} alignItems={{ sm: 'center' }}>
            <TextField
              label="Search teachers"
              placeholder="Name, code, email, or department"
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
        {!isAdmin && (
          <Alert severity="warning" sx={{ mb: 2 }}>
            Teacher management is available to administrators only.
          </Alert>
        )}
        <DataTable
          columns={columns}
          rows={data?.content || []}
          loading={loading}
          emptyMessage="No teachers found."
          page={page}
          total={data?.totalElements || 0}
          rowsPerPage={PAGE_SIZE}
          onPageChange={(_event, nextPage) => setPage(nextPage)}
          onRowsPerPageChange={() => {}}
          actions={
            isAdmin
              ? (row) => (
                  <Stack direction="row" spacing={0.5} justifyContent="flex-end">
                    <Tooltip title="Edit">
                      <IconButton size="small" aria-label={`Edit ${row.fullName || 'teacher'}`} onClick={() => openEdit(row)}>
                        <EditOutlinedIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                    <Tooltip title="Delete">
                      <IconButton
                        size="small"
                        color="error"
                        aria-label={`Delete ${row.fullName || 'teacher'}`}
                        onClick={() => {
                          setDeleteError('');
                          setDeleteTarget(row);
                        }}
                      >
                        <DeleteOutlineIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  </Stack>
                )
              : undefined
          }
        />
      </Paper>

      <TeacherFormDialog
        open={formOpen}
        existing={editingTeacher}
        onClose={closeForm}
        onSaved={handleSaved}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete teacher"
        message={deleteTarget ? `Delete ${deleteTarget.fullName || 'this teacher'}? This action cannot be undone.` : ''}
        confirmLabel="Delete"
        loading={deleting}
        error={deleteError}
        onCancel={() => {
          if (!deleting) {
            setDeleteTarget(null);
            setDeleteError('');
          }
        }}
        onConfirm={handleDelete}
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
