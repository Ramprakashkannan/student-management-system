import { useMemo, useState } from 'react';
import AddIcon from '@mui/icons-material/Add';
import AssignmentIndOutlinedIcon from '@mui/icons-material/AssignmentIndOutlined';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import SearchIcon from '@mui/icons-material/Search';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import IconButton from '@mui/material/IconButton';
import InputAdornment from '@mui/material/InputAdornment';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import Typography from '@mui/material/Typography';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useRequest } from '../hooks/useRequest.js';
import { subjectApi } from '../api/resources.js';
import { getApiErrorMessage } from '../utils/api.js';
import SubjectAssignmentsDialog from './SubjectAssignmentsDialog.jsx';
import SubjectFormDialog from './SubjectFormDialog.jsx';

const DEFAULT_QUERY = {
  search: '',
  page: 0,
  size: 10,
  sortBy: 'id',
  direction: 'asc'
};

export default function SubjectsPage() {
  const { hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN');

  const [query, setQuery] = useState(DEFAULT_QUERY);
  const [searchInput, setSearchInput] = useState('');

  const [formOpen, setFormOpen] = useState(false);
  const [editingSubject, setEditingSubject] = useState(null);
  const [formError, setFormError] = useState('');
  const [formLoading, setFormLoading] = useState(false);

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleteError, setDeleteError] = useState('');
  const [deleteLoading, setDeleteLoading] = useState(false);

  const [assignmentsSubject, setAssignmentsSubject] = useState(null);
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const { data, loading, error, reload } = useRequest(
    () => subjectApi.list(query),
    [query.search, query.page, query.size, query.sortBy, query.direction]
  );

  const rows = data?.content || [];
  const total = data?.totalElements || 0;

  const columns = useMemo(
    () => [
      { id: 'code', label: 'Code' },
      { id: 'name', label: 'Name' },
      { id: 'courseName', label: 'Course', render: (row) => row.courseName || '—' },
      { id: 'semester', label: 'Semester', render: (row) => (row.semester ? `Sem ${row.semester}` : '—') },
      { id: 'credits', label: 'Credits' },
      {
        id: 'status',
        label: 'Status',
        render: (row) => <StatusChip value={row.status} />
      }
    ],
    []
  );

  function handleSearchSubmit(event) {
    event.preventDefault();
    setQuery((prev) => ({ ...prev, page: 0, search: searchInput.trim() }));
  }

  function handleSearchChange(event) {
    const value = event.target.value;
    setSearchInput(value);
    if (value === '') {
      setQuery((prev) => ({ ...prev, page: 0, search: '' }));
    }
  }

  function openCreate() {
    setEditingSubject(null);
    setFormError('');
    setFormOpen(true);
  }

  function openEdit(subject) {
    setEditingSubject(subject);
    setFormError('');
    setFormOpen(true);
  }

  function closeForm() {
    if (formLoading) return;
    setFormOpen(false);
    setEditingSubject(null);
    setFormError('');
  }

  async function handleSave(payload) {
    setFormLoading(true);
    setFormError('');
    try {
      if (editingSubject?.id) {
        await subjectApi.update(editingSubject.id, payload);
      } else {
        await subjectApi.create(payload);
      }
      const message = editingSubject?.id ? 'Subject updated.' : 'Subject created.';
      setFormOpen(false);
      setEditingSubject(null);
      await reload();
      setFeedback({ open: true, message, severity: 'success' });
    } catch (requestError) {
      setFormError(getApiErrorMessage(requestError, 'Unable to save subject.'));
    } finally {
      setFormLoading(false);
    }
  }

  function openDelete(subject) {
    setDeleteTarget(subject);
    setDeleteError('');
  }

  function closeDelete() {
    if (deleteLoading) return;
    setDeleteTarget(null);
    setDeleteError('');
  }

  async function handleDelete() {
    if (!deleteTarget?.id) return;
    setDeleteLoading(true);
    setDeleteError('');
    try {
      await subjectApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      const isLastOnPage = rows.length === 1 && query.page > 0;
      if (isLastOnPage) {
        setQuery((prev) => ({ ...prev, page: prev.page - 1 }));
      } else {
        await reload();
      }
      setFeedback({ open: true, message: 'Subject deleted.', severity: 'success' });
    } catch (requestError) {
      setDeleteError(getApiErrorMessage(requestError, 'Unable to delete subject.'));
    } finally {
      setDeleteLoading(false);
    }
  }

  return (
    <>
      <PageHeader
        title="Subjects"
        subtitle={
          isAdmin
            ? 'Manage subjects, course mapping, and assignments.'
            : 'View subjects available to you.'
        }
        actions={
          isAdmin ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
              Add subject
            </Button>
          ) : null
        }
      />

      <Paper sx={{ p: 2.5 }}>
        <Stack
          direction={{ xs: 'column', sm: 'row' }}
          spacing={2}
          justifyContent="space-between"
          alignItems={{ xs: 'stretch', sm: 'center' }}
          sx={{ mb: 2 }}
        >
          <Box component="form" onSubmit={handleSearchSubmit} sx={{ width: { xs: '100%', sm: 360 } }}>
            <TextField
              size="small"
              fullWidth
              placeholder="Search by code or name"
              value={searchInput}
              onChange={handleSearchChange}
              InputProps={{
                startAdornment: (
                  <InputAdornment position="start">
                    <SearchIcon fontSize="small" />
                  </InputAdornment>
                )
              }}
            />
          </Box>
          <Typography variant="body2" color="text.secondary">
            {total} total
          </Typography>
        </Stack>

        <ErrorAlert message={error} onRetry={() => reload()} />

        <DataTable
          columns={columns}
          rows={rows}
          loading={loading}
          emptyMessage="No subjects found."
          page={query.page}
          total={total}
          rowsPerPage={query.size}
          onPageChange={(_event, newPage) => setQuery((prev) => ({ ...prev, page: newPage }))}
          onRowsPerPageChange={(event) =>
            setQuery((prev) => ({
              ...prev,
              page: 0,
              size: Number(event.target.value)
            }))
          }
          actions={
            isAdmin
              ? (row) => (
                  <Stack direction="row" spacing={0.5} justifyContent="flex-end">
                    <Tooltip title="Assignments">
                      <IconButton
                        size="small"
                        color="primary"
                        aria-label="Manage assignments"
                        onClick={() => setAssignmentsSubject(row)}
                      >
                        <AssignmentIndOutlinedIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                    <Tooltip title="Edit">
                      <IconButton size="small" aria-label="Edit subject" onClick={() => openEdit(row)}>
                        <EditOutlinedIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                    <Tooltip title="Delete">
                      <IconButton
                        size="small"
                        color="error"
                        aria-label="Delete subject"
                        onClick={() => openDelete(row)}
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

      {isAdmin && (
        <SubjectFormDialog
          open={formOpen}
          subject={editingSubject}
          loading={formLoading}
          error={formError}
          onClose={closeForm}
          onSubmit={handleSave}
        />
      )}

      {isAdmin && (
        <SubjectAssignmentsDialog
          open={Boolean(assignmentsSubject)}
          subject={assignmentsSubject}
          onClose={() => setAssignmentsSubject(null)}
        />
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete subject"
        message={
          deleteTarget
            ? `Delete "${deleteTarget.name}" (${deleteTarget.code})? This action cannot be undone.`
            : ''
        }
        confirmLabel="Delete"
        loading={deleteLoading}
        error={deleteError}
        onCancel={closeDelete}
        onConfirm={handleDelete}
      />
      <FeedbackSnackbar open={feedback.open} message={feedback.message} severity={feedback.severity} onClose={() => setFeedback((c) => ({ ...c, open: false }))} />
    </>
  );
}
