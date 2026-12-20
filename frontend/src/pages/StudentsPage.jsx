import { useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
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
import DownloadIcon from '@mui/icons-material/Download';
import UploadIcon from '@mui/icons-material/Upload';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useRequest } from '../hooks/useRequest.js';
import { studentApi } from '../api/resources.js';
import { getApiErrorMessage } from '../utils/api.js';
import { ROLES } from '../utils/constants.js';
import { formatDate } from '../utils/formatters.js';
import { studentDetailsPath } from '../utils/routes.js';
import StudentFormDialog from './StudentFormDialog.jsx';

const PAGE_SIZE = 10;
const SORTABLE_COLUMNS = {
  rollNumber: 'rollNumber',
  fullName: 'fullName',
  email: 'email',
  admissionDate: 'admissionDate'
};

export default function StudentsPage() {
  const navigate = useNavigate();
  const { hasRole } = useAuth();
  const isAdmin = hasRole(ROLES.ADMIN);

  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [sortBy, setSortBy] = useState('id');
  const [direction, setDirection] = useState('asc');

  const [formOpen, setFormOpen] = useState(false);
  const [editingStudent, setEditingStudent] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleteError, setDeleteError] = useState('');
  const [deleting, setDeleting] = useState(false);
  const [actionError, setActionError] = useState('');
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });
  const [importing, setImporting] = useState(false);
  const importInputRef = useRef(null);

  const { data, error, loading, reload } = useRequest(
    () => studentApi.list({ search, page, size: PAGE_SIZE, sortBy, direction }),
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
    setActionError('');
    setEditingStudent(null);
    setFormOpen(true);
  };

  const openEdit = (student) => {
    setActionError('');
    setEditingStudent(student);
    setFormOpen(true);
  };

  const closeForm = () => {
    if (!deleting) {
      setFormOpen(false);
      setEditingStudent(null);
    }
  };

  const handleSaved = async (message = 'Student saved.') => {
    setFormOpen(false);
    setEditingStudent(null);
    setActionError('');
    await reload({ search, page, size: PAGE_SIZE, sortBy, direction });
    setFeedback({ open: true, message, severity: 'success' });
  };

  const handleExportCsv = async () => {
    setActionError('');
    try {
      await studentApi.exportCsv();
      setFeedback({ open: true, message: 'Student CSV downloaded.', severity: 'success' });
    } catch (requestError) {
      setActionError(getApiErrorMessage(requestError, 'Unable to export students.'));
    }
  };

  const handleImportCsv = async (event) => {
    const file = event.target.files?.[0];
    event.target.value = '';
    if (!file) return;

    setImporting(true);
    setActionError('');
    try {
      const result = await studentApi.importCsv(file);
      await reload({ search, page, size: PAGE_SIZE, sortBy, direction });
      const message = result?.skipped
        ? `Imported ${result.imported || 0} student(s); skipped ${result.skipped} row(s).`
        : `Imported ${result?.imported || 0} student(s).`;
      setFeedback({ open: true, message, severity: result?.skipped ? 'warning' : 'success' });
    } catch (requestError) {
      setActionError(getApiErrorMessage(requestError, 'Unable to import the CSV file.'));
    } finally {
      setImporting(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    setDeleteError('');
    try {
      await studentApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      const nextPage = data?.content?.length === 1 && page > 0 ? page - 1 : page;
      if (nextPage !== page) {
        setPage(nextPage);
      } else {
        await reload({ search, page, size: PAGE_SIZE, sortBy, direction });
      }
      setFeedback({ open: true, message: 'Student deleted.', severity: 'success' });
    } catch (requestError) {
      setDeleteError(getApiErrorMessage(requestError, 'Unable to delete student.'));
    } finally {
      setDeleting(false);
    }
  };

  const columns = useMemo(
    () => [
      {
        id: 'rollNumber',
        label: (
          <TableSortLabel
            active={sortBy === 'rollNumber'}
            direction={sortBy === 'rollNumber' ? direction : 'asc'}
            onClick={() => handleSort('rollNumber')}
          >
            Roll Number
          </TableSortLabel>
        ),
        render: (row) => row.rollNumber || '—'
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
        id: 'courseName',
        label: 'Course',
        render: (row) => row.courseName || '—'
      },
      {
        id: 'status',
        label: 'Status',
        render: (row) => <StatusChip value={row.status} />
      },
      {
        id: 'admissionDate',
        label: (
          <TableSortLabel
            active={sortBy === 'admissionDate'}
            direction={sortBy === 'admissionDate' ? direction : 'asc'}
            onClick={() => handleSort('admissionDate')}
          >
            Admission Date
          </TableSortLabel>
        ),
        render: (row) => formatDate(row.admissionDate)
      }
    ],
    [direction, sortBy]
  );

  return (
    <>
      <PageHeader
        title="Students"
        subtitle="Manage student records, enrollment details, and status."
        actions={
          <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
            <Button variant="outlined" startIcon={<DownloadIcon />} onClick={handleExportCsv}>
              Export CSV
            </Button>
            {isAdmin ? (
              <>
                <Button
                  variant="outlined"
                  startIcon={<UploadIcon />}
                  onClick={() => importInputRef.current?.click()}
                  disabled={importing}
                >
                  {importing ? 'Importing...' : 'Import CSV'}
                </Button>
                <input
                  ref={importInputRef}
                  type="file"
                  accept=".csv,text/csv"
                  hidden
                  onChange={handleImportCsv}
                />
                <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
                  Add Student
                </Button>
              </>
            ) : null}
          </Stack>
        }
      />

      <Paper sx={{ p: 2, mb: 2 }}>
        <Box component="form" onSubmit={handleSearchSubmit}>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} alignItems={{ sm: 'center' }}>
            <TextField
              label="Search students"
              placeholder="Name, roll number, or email"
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

      {actionError && <ErrorAlert message={actionError} />}
      <ErrorAlert message={error} onRetry={() => reload({ search, page, size: PAGE_SIZE, sortBy, direction })} />

      <Paper sx={{ p: 2 }}>
        {isAdmin || hasRole(ROLES.TEACHER) ? null : (
          <Alert severity="info" sx={{ mb: 2 }}>
            You have read-only access to student records.
          </Alert>
        )}
        <DataTable
          columns={columns}
          rows={data?.content || []}
          loading={loading}
          emptyMessage="No students found."
          page={page}
          total={data?.totalElements || 0}
          rowsPerPage={PAGE_SIZE}
          onPageChange={(_event, nextPage) => setPage(nextPage)}
          onRowsPerPageChange={() => {}}
          actions={(row) => (
            <Stack direction="row" spacing={0.5} justifyContent="flex-end">
              <Tooltip title="View">
                <IconButton size="small" aria-label={`View ${row.fullName || 'student'}`} onClick={() => navigate(studentDetailsPath(row.id))}>
                  <VisibilityOutlinedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
              {isAdmin && (
                <Tooltip title="Edit">
                  <IconButton size="small" aria-label={`Edit ${row.fullName || 'student'}`} onClick={() => openEdit(row)}>
                    <EditOutlinedIcon fontSize="small" />
                  </IconButton>
                </Tooltip>
              )}
              {isAdmin && (
                <Tooltip title="Delete">
                  <IconButton
                    size="small"
                    color="error"
                    aria-label={`Delete ${row.fullName || 'student'}`}
                    onClick={() => {
                      setDeleteError('');
                      setDeleteTarget(row);
                    }}
                  >
                    <DeleteOutlineIcon fontSize="small" />
                  </IconButton>
                </Tooltip>
              )}
            </Stack>
          )}
        />
      </Paper>

      <StudentFormDialog
        open={formOpen}
        existing={editingStudent}
        onClose={closeForm}
        onSaved={handleSaved}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete student"
        message={deleteTarget ? `Delete ${deleteTarget.fullName || 'this student'}? This action cannot be undone.` : ''}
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
