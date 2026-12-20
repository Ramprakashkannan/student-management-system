import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import AddIcon from '@mui/icons-material/Add';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import Button from '@mui/material/Button';
import Grid from '@mui/material/Grid2';
import IconButton from '@mui/material/IconButton';
import MenuItem from '@mui/material/MenuItem';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import Typography from '@mui/material/Typography';
import { announcementApi, courseApi } from '../api/resources.js';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import FormDialog from '../components/FormDialog.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useRequest } from '../hooks/useRequest.js';
import { getApiErrorMessage } from '../utils/api.js';
import { ROLES } from '../utils/constants.js';
import { formatDateTime } from '../utils/formatters.js';

const PAGE_SIZE = 10;
const TARGETS = ['ALL', ROLES.ADMIN, ROLES.TEACHER, ROLES.STUDENT];
const STATUSES = ['DRAFT', 'PUBLISHED', 'ARCHIVED'];

const EMPTY_FORM = {
  title: '',
  content: '',
  targetRole: 'ALL',
  courseId: '',
  status: 'PUBLISHED',
  publishedAt: '',
  expiresAt: ''
};

function inputDateTime(value) {
  return value ? String(value).slice(0, 16) : '';
}

function payloadDateTime(value) {
  return value ? `${value}:00` : null;
}

export default function AnnouncementsPage() {
  const { hasRole } = useAuth();
  const isAdmin = hasRole(ROLES.ADMIN);

  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [courses, setCourses] = useState([]);

  const [dialogOpen, setDialogOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);
  const [deleteError, setDeleteError] = useState('');
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors }
  } = useForm({ defaultValues: EMPTY_FORM });

  const { data, error, loading, reload } = useRequest(
    () => announcementApi.list({ search, page, size: PAGE_SIZE, sortBy: 'publishedAt', direction: 'desc' }),
    [search, page]
  );

  useEffect(() => {
    if (!isAdmin) return undefined;
    let active = true;
    courseApi
      .list({ page: 0, size: 100, sortBy: 'name', direction: 'asc' })
      .then((result) => {
        if (active) setCourses(result?.content || []);
      })
      .catch(() => {
        // The announcement form still works without a course filter.
      });
    return () => {
      active = false;
    };
  }, [isAdmin]);

  const openCreate = () => {
    setEditing(null);
    setFormError('');
    reset(EMPTY_FORM);
    setDialogOpen(true);
  };

  const openEdit = (row) => {
    setEditing(row);
    setFormError('');
    reset({
      title: row.title || '',
      content: row.content || '',
      targetRole: row.targetRole || 'ALL',
      courseId: row.courseId ?? '',
      status: row.status || 'DRAFT',
      publishedAt: inputDateTime(row.publishedAt),
      expiresAt: inputDateTime(row.expiresAt)
    });
    setDialogOpen(true);
  };

  const onSubmit = handleSubmit(async (values) => {
    setSaving(true);
    setFormError('');
    const payload = {
      title: String(values.title || '').trim(),
      content: String(values.content || '').trim(),
      targetRole: values.targetRole,
      courseId: values.courseId === '' ? null : Number(values.courseId),
      status: values.status,
      publishedAt: payloadDateTime(values.publishedAt),
      expiresAt: payloadDateTime(values.expiresAt)
    };

    try {
      if (editing) {
        await announcementApi.update(editing.id, payload);
      } else {
        await announcementApi.create(payload);
      }
      setDialogOpen(false);
      setEditing(null);
      await reload({ search, page, size: PAGE_SIZE, sortBy: 'publishedAt', direction: 'desc' });
      setFeedback({
        open: true,
        message: editing ? 'Announcement updated.' : 'Announcement published.',
        severity: 'success'
      });
    } catch (requestError) {
      setFormError(getApiErrorMessage(requestError, 'Unable to save the announcement.'));
    } finally {
      setSaving(false);
    }
  });

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    setDeleteError('');
    try {
      await announcementApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      await reload({ search, page, size: PAGE_SIZE, sortBy: 'publishedAt', direction: 'desc' });
      setFeedback({ open: true, message: 'Announcement deleted.', severity: 'success' });
    } catch (requestError) {
      setDeleteError(getApiErrorMessage(requestError, 'Unable to delete the announcement.'));
    } finally {
      setDeleting(false);
    }
  };

  const columns = useMemo(() => [
    {
      id: 'title',
      label: 'Title',
      render: (row) => (
        <div>
          <Typography variant="body2" fontWeight={600}>{row.title || '—'}</Typography>
          <Typography variant="caption" color="text.secondary" title={row.content || ''}>
            {row.content ? `${row.content.slice(0, 90)}${row.content.length > 90 ? '…' : ''}` : ''}
          </Typography>
        </div>
      )
    },
    { id: 'targetRole', label: 'Audience', render: (row) => row.targetRole || '—' },
    { id: 'courseName', label: 'Course', render: (row) => row.courseName || 'Everyone' },
    { id: 'status', label: 'Status', render: (row) => <StatusChip value={row.status} /> },
    {
      id: 'publishedAt',
      label: 'Published',
      render: (row) => formatDateTime(row.publishedAt)
    },
    {
      id: 'expiresAt',
      label: 'Expires',
      render: (row) => formatDateTime(row.expiresAt)
    }
  ], []);

  return (
    <>
      <PageHeader
        title="Announcements"
        subtitle={
          isAdmin
            ? 'Publish notices for the whole academy or a specific audience.'
            : 'Notices published for your role and course.'
        }
        actions={isAdmin ? <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>New announcement</Button> : null}
      />

      {isAdmin && (
        <Paper sx={{ p: 2, mb: 2 }}>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
            <TextField
              label="Search announcements"
              placeholder="Title"
              value={searchInput}
              onChange={(event) => setSearchInput(event.target.value)}
              size="small"
              fullWidth
            />
            <Stack direction="row" spacing={1}>
              <Button
                variant="contained"
                onClick={() => {
                  setPage(0);
                  setSearch(searchInput.trim());
                }}
              >
                Search
              </Button>
              <Button
                variant="outlined"
                disabled={!search && !searchInput}
                onClick={() => {
                  setSearchInput('');
                  setSearch('');
                  setPage(0);
                }}
              >
                Clear
              </Button>
            </Stack>
          </Stack>
        </Paper>
      )}

      <ErrorAlert message={error} onRetry={() => reload({ search, page, size: PAGE_SIZE, sortBy: 'publishedAt', direction: 'desc' })} />

      <Paper sx={{ p: 2 }}>
        <DataTable
          columns={columns}
          rows={data?.content || []}
          loading={loading}
          emptyMessage="No announcements available."
          page={page}
          total={data?.totalElements || 0}
          rowsPerPage={PAGE_SIZE}
          onPageChange={(_event, nextPage) => setPage(nextPage)}
          onRowsPerPageChange={() => {}}
          actions={(row) => isAdmin ? (
            <Stack direction="row" spacing={0.5} justifyContent="flex-end">
              <Tooltip title="Edit">
                <IconButton size="small" aria-label={`Edit ${row.title || 'announcement'}`} onClick={() => openEdit(row)}>
                  <EditOutlinedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
              <Tooltip title="Delete">
                <IconButton
                  size="small"
                  color="error"
                  aria-label={`Delete ${row.title || 'announcement'}`}
                  onClick={() => {
                    setDeleteError('');
                    setDeleteTarget(row);
                  }}
                >
                  <DeleteOutlineIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            </Stack>
          ) : null}
        />
      </Paper>

      <FormDialog
        open={dialogOpen}
        title={editing ? 'Edit announcement' : 'New announcement'}
        subtitle="Draft announcements are only visible to administrators."
        onClose={() => setDialogOpen(false)}
        onSubmit={onSubmit}
        loading={saving}
        error={formError}
        submitLabel={editing ? 'Update' : 'Publish'}
        maxWidth="md"
      >
        <Grid container spacing={2}>
          <Grid size={12}>
            <TextField
              label="Title"
              {...register('title', { required: 'Title is required' })}
              error={Boolean(errors.title)}
              helperText={errors.title?.message}
              fullWidth
            />
          </Grid>
          <Grid size={12}>
            <TextField
              label="Content"
              {...register('content', { required: 'Content is required' })}
              error={Boolean(errors.content)}
              helperText={errors.content?.message}
              multiline
              minRows={3}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              select
              label="Audience"
              {...register('targetRole', { required: 'Audience is required' })}
              fullWidth
            >
              {TARGETS.map((target) => (
                <MenuItem key={target} value={target}>
                  {target === 'ALL' ? 'Everyone' : target}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField select label="Course (optional)" {...register('courseId')} fullWidth helperText="Leave empty for all courses.">
              <MenuItem value="">All courses</MenuItem>
              {courses.map((course) => (
                <MenuItem key={course.id} value={String(course.id)}>
                  {course.code ? `${course.code} - ` : ''}{course.name || `Course #${course.id}`}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              select
              label="Status"
              {...register('status', { required: 'Status is required' })}
              fullWidth
            >
              {STATUSES.map((status) => (
                <MenuItem key={status} value={status}>{status}</MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Published at (optional)"
              type="datetime-local"
              InputLabelProps={{ shrink: true }}
              {...register('publishedAt')}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Expires at (optional)"
              type="datetime-local"
              InputLabelProps={{ shrink: true }}
              {...register('expiresAt')}
              fullWidth
            />
          </Grid>
        </Grid>
      </FormDialog>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete announcement"
        message={deleteTarget ? `Delete "${deleteTarget.title || 'this announcement'}"? This cannot be undone.` : ''}
        confirmLabel="Delete"
        loading={deleting}
        error={deleteError}
        onCancel={() => {
          if (!deleting) {
            setDeleteTarget(null);
            setDeleteError('');
          }
        }}
        onConfirm={confirmDelete}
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
