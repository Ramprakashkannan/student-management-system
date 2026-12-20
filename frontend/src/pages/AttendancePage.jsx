import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import AddIcon from '@mui/icons-material/Add';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Grid from '@mui/material/Grid2';
import IconButton from '@mui/material/IconButton';
import MenuItem from '@mui/material/MenuItem';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import Typography from '@mui/material/Typography';
import { attendanceApi, studentApi, subjectApi } from '../api/resources';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import EmptyState from '../components/EmptyState.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import FormDialog from '../components/FormDialog.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth';
import { getApiErrorMessage } from '../utils/api';
import { ATTENDANCE_STATUSES } from '../utils/academic';
import { ROLES } from '../utils/constants';
import { dateInputValue, integerOrNull, nullableString } from '../utils/form';
import { formatDate, formatNumber } from '../utils/formatters';

const EMPTY_FORM = {
  studentId: '',
  subjectId: '',
  attendanceDate: dateInputValue(new Date().toISOString()),
  status: 'PRESENT',
  remarks: ''
};

function asOptions(items, labelFn) {
  return (items || []).map((item) => ({ value: item.id, label: labelFn(item) }));
}

export default function AttendancePage() {
  const { user } = useAuth();
  const role = user?.role;
  const isStudent = role === ROLES.STUDENT;
  const isManager = role === ROLES.ADMIN || role === ROLES.TEACHER;
  const studentId = user?.studentId;

  const [rows, setRows] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [selectedSubjectId, setSelectedSubjectId] = useState('');
  const [dateFilter, setDateFilter] = useState('');

  const [summarySubjectId, setSummarySubjectId] = useState('');
  const [summaryStudentId, setSummaryStudentId] = useState('');
  const [summaryFrom, setSummaryFrom] = useState('');
  const [summaryTo, setSummaryTo] = useState('');
  const [summary, setSummary] = useState(null);
  const [summaryLoading, setSummaryLoading] = useState(false);
  const [summaryError, setSummaryError] = useState('');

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

  const subjectOptions = useMemo(
    () => asOptions(subjects, (s) => `${s.code ? `${s.code} - ` : ''}${s.name || `Subject #${s.id}`}`),
    [subjects]
  );
  const studentOptions = useMemo(
    () => asOptions(students, (s) => `${s.rollNumber ? `${s.rollNumber} - ` : ''}${s.fullName || `Student #${s.id}`}`),
    [students]
  );

  const loadReferenceData = async () => {
    try {
      const subjectRes = await subjectApi.list({ page: 0, size: 100, sortBy: 'name', direction: 'asc' });
      setSubjects(subjectRes?.content || []);

      if (isManager) {
        const studentRes = await studentApi.list({ page: 0, size: 100, sortBy: 'fullName', direction: 'asc' });
        setStudents(studentRes?.content || []);
      }
    } catch (e) {
      // Keep the page usable; the main action still shows its own error.
      setError((prev) => prev || getApiErrorMessage(e, 'Failed to load subjects or students.'));
    }
  };

  const loadAttendance = async () => {
    setLoading(true);
    setError('');
    try {
      if (isStudent) {
        if (!studentId) {
          setRows([]);
          setError('Your account is not linked to a student record yet.');
          return;
        }
        const data = await attendanceApi.byStudent(studentId);
        setRows(Array.isArray(data) ? data : []);
      } else {
        if (!selectedSubjectId) {
          setRows([]);
          return;
        }
        const data = await attendanceApi.bySubject(selectedSubjectId, dateFilter || undefined);
        setRows(Array.isArray(data) ? data : []);
      }
    } catch (e) {
      setError(getApiErrorMessage(e, 'Failed to load attendance records.'));
      setRows([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReferenceData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [role]);

  useEffect(() => {
    if (isStudent) {
      loadAttendance();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [role, studentId]);

  useEffect(() => {
    if (isManager && selectedSubjectId) {
      loadAttendance();
    }
    if (isManager && !selectedSubjectId) {
      setRows([]);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedSubjectId, dateFilter]);

  const openCreate = () => {
    setEditing(null);
    setFormError('');
    reset({
      ...EMPTY_FORM,
      subjectId: selectedSubjectId || '',
      attendanceDate: dateInputValue(new Date().toISOString())
    });
    setDialogOpen(true);
  };

  const openEdit = (row) => {
    setEditing(row);
    setFormError('');
    reset({
      studentId: row.studentId ?? '',
      subjectId: row.subjectId ?? '',
      attendanceDate: dateInputValue(row.attendanceDate),
      status: row.status || 'PRESENT',
      remarks: row.remarks || ''
    });
    setDialogOpen(true);
  };

  const onSubmit = handleSubmit(async (values) => {
    setSaving(true);
    setFormError('');
    const payload = {
      studentId: integerOrNull(values.studentId),
      subjectId: integerOrNull(values.subjectId),
      attendanceDate: values.attendanceDate,
      status: values.status,
      remarks: nullableString(values.remarks)
    };

    try {
      if (editing) {
        await attendanceApi.update(editing.id, payload);
      } else {
        await attendanceApi.create(payload);
      }
      setDialogOpen(false);
      setEditing(null);
      await loadAttendance();
      setFeedback({ open: true, message: editing ? 'Attendance updated.' : 'Attendance recorded.', severity: 'success' });
    } catch (e) {
      setFormError(getApiErrorMessage(e, 'Failed to save attendance record.'));
    } finally {
      setSaving(false);
    }
  });

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    setDeleteError('');
    try {
      await attendanceApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      await loadAttendance();
      setFeedback({ open: true, message: 'Attendance deleted.', severity: 'success' });
    } catch (e) {
      setDeleteError(getApiErrorMessage(e, 'Failed to delete attendance record.'));
    } finally {
      setDeleting(false);
    }
  };

  const loadSummary = async () => {
    const sid = isStudent ? studentId : integerOrNull(summaryStudentId);
    const subId = integerOrNull(summarySubjectId);
    if (!sid || !subId) {
      setSummaryError('Select both a student and a subject to view the summary.');
      return;
    }
    setSummaryLoading(true);
    setSummaryError('');
    try {
      const data = await attendanceApi.summary({
        studentId: sid,
        subjectId: subId,
        from: summaryFrom || undefined,
        to: summaryTo || undefined
      });
      setSummary(data);
    } catch (e) {
      setSummary(null);
      setSummaryError(getApiErrorMessage(e, 'Failed to load attendance summary.'));
    } finally {
      setSummaryLoading(false);
    }
  };

  useEffect(() => {
    if (isStudent && studentId) {
      setSummaryStudentId(String(studentId));
    }
  }, [isStudent, studentId]);

  const columns = [
    { id: 'attendanceDate', label: 'Date', render: (row) => formatDate(row.attendanceDate) },
    { id: 'studentName', label: 'Student', render: (row) => row.studentName || '—' },
    { id: 'subjectName', label: 'Subject', render: (row) => row.subjectName || '—' },
    { id: 'status', label: 'Status', render: (row) => <StatusChip value={row.status} /> },
    { id: 'remarks', label: 'Remarks', render: (row) => row.remarks || '—' }
  ];

  return (
    <>
      <PageHeader
        title="Attendance"
        subtitle={isStudent ? 'View your attendance records and summary.' : 'Record and review attendance by subject.'}
        actions={
          isManager ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate} disabled={subjects.length === 0 && students.length === 0}>
              Add attendance
            </Button>
          ) : null
        }
      />

      {error && <ErrorAlert message={error} onRetry={loadAttendance} />}

      {isManager && (
        <Paper sx={{ p: 2, mb: 2 }}>
          <Grid container spacing={2}>
            <Grid size={{ xs: 12, md: 6 }}>
              <TextField
                select
                label="Subject"
                value={selectedSubjectId}
                onChange={(e) => setSelectedSubjectId(e.target.value)}
                fullWidth
                helperText="Select a subject to load attendance records."
              >
                <MenuItem value="">Select a subject</MenuItem>
                {subjectOptions.map((option) => (
                  <MenuItem key={option.value} value={String(option.value)}>
                    {option.label}
                  </MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12, md: 3 }}>
              <TextField
                label="Date filter"
                type="date"
                value={dateFilter}
                onChange={(e) => setDateFilter(e.target.value)}
                fullWidth
                InputLabelProps={{ shrink: true }}
                helperText="Optional"
              />
            </Grid>
            <Grid size={{ xs: 12, md: 3 }} sx={{ display: 'flex', alignItems: 'center' }}>
              <Button onClick={loadAttendance} disabled={!selectedSubjectId || loading} variant="outlined">
                Refresh
              </Button>
            </Grid>
          </Grid>
        </Paper>
      )}

      {loading && rows.length === 0 ? <LoadingScreen message="Loading attendance..." minHeight={120} /> : null}

      {!loading && isManager && !selectedSubjectId ? (
        <EmptyState title="Select a subject" message="Choose a subject to view and manage attendance records." />
      ) : null}

      {!loading && (isStudent || selectedSubjectId) ? (
        <Paper sx={{ p: 2, mb: 2 }}>
          {rows.length === 0 && !error ? (
            <EmptyState title="No attendance records" message="Attendance records will appear here once they are available." />
          ) : (
            <DataTable
              columns={columns}
              rows={rows}
              emptyMessage="No attendance records found."
              actions={
                isManager
                  ? (row) => (
                      <Stack direction="row" spacing={0.5} justifyContent="flex-end">
                        <Tooltip title="Edit">
                          <IconButton size="small" onClick={() => openEdit(row)}>
                            <EditOutlinedIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Delete">
                          <IconButton size="small" color="error" onClick={() => { setDeleteError(''); setDeleteTarget(row); }}>
                            <DeleteOutlineIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      </Stack>
                    )
                  : undefined
              }
            />
          )}
        </Paper>
      ) : null}

      <Paper sx={{ p: 2 }}>
        <Typography variant="h6" component="h2" sx={{ mb: 1 }}>
          Attendance summary
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          View totals and attendance percentage for a student in a subject.
        </Typography>

        {summaryError && <Alert severity="error" sx={{ mb: 2 }}>{summaryError}</Alert>}

        <Grid container spacing={2} sx={{ mb: 2 }}>
          {!isStudent && (
            <Grid size={{ xs: 12, md: 4 }}>
              <TextField
                select
                label="Student"
                value={summaryStudentId}
                onChange={(e) => setSummaryStudentId(e.target.value)}
                fullWidth
              >
                <MenuItem value="">Select a student</MenuItem>
                {studentOptions.map((option) => (
                  <MenuItem key={option.value} value={String(option.value)}>
                    {option.label}
                  </MenuItem>
                ))}
              </TextField>
            </Grid>
          )}
          <Grid size={{ xs: 12, md: isStudent ? 4 : 3 }}>
            <TextField
              select
              label="Subject"
              value={summarySubjectId}
              onChange={(e) => setSummarySubjectId(e.target.value)}
              fullWidth
            >
              <MenuItem value="">Select a subject</MenuItem>
              {(isStudent ? asOptions(subjects, (s) => s.name || `Subject #${s.id}`) : subjectOptions).map((option) => (
                <MenuItem key={option.value} value={String(option.value)}>
                  {option.label}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, md: isStudent ? 3 : 2 }}>
            <TextField label="From" type="date" value={summaryFrom} onChange={(e) => setSummaryFrom(e.target.value)} fullWidth InputLabelProps={{ shrink: true }} />
          </Grid>
          <Grid size={{ xs: 12, md: isStudent ? 3 : 2 }}>
            <TextField label="To" type="date" value={summaryTo} onChange={(e) => setSummaryTo(e.target.value)} fullWidth InputLabelProps={{ shrink: true }} />
          </Grid>
          <Grid size={{ xs: 12, md: isStudent ? 2 : 1 }} sx={{ display: 'flex', alignItems: 'center' }}>
            <Button variant="contained" onClick={loadSummary} disabled={summaryLoading}>
              {summaryLoading ? 'Loading...' : 'View'}
            </Button>
          </Grid>
        </Grid>

        {summary ? (
          <Grid container spacing={2}>
            {[
              { label: 'Student', value: summary.studentName || '—' },
              { label: 'Subject', value: summary.subjectName || '—' },
              { label: 'Total records', value: summary.totalRecords ?? 0 },
              { label: 'Present', value: summary.present ?? 0 },
              { label: 'Absent', value: summary.absent ?? 0 },
              { label: 'Late', value: summary.late ?? 0 },
              { label: 'Attendance %', value: `${formatNumber(summary.attendancePercentage)}%` }
            ].map((item) => (
              <Grid key={item.label} size={{ xs: 6, md: 3 }}>
                <Paper variant="outlined" sx={{ p: 1.5 }}>
                  <Typography variant="caption" color="text.secondary">{item.label}</Typography>
                  <Typography variant="h6">{item.value}</Typography>
                </Paper>
              </Grid>
            ))}
          </Grid>
        ) : (
          !summaryLoading && <Typography variant="body2" color="text.secondary">No summary loaded yet.</Typography>
        )}
      </Paper>

      <FormDialog
        open={dialogOpen}
        title={editing ? 'Edit attendance' : 'Add attendance'}
        subtitle="Record attendance for a student in a subject."
        onClose={() => { if (!saving) { setDialogOpen(false); setFormError(''); } }}
        onSubmit={onSubmit}
        loading={saving}
        error={formError}
        submitLabel={editing ? 'Update' : 'Create'}
      >
        <Grid container spacing={2}>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField
              select
              label="Student"
              fullWidth
              required
              defaultValue={EMPTY_FORM.studentId}
              error={Boolean(errors.studentId)}
              helperText={errors.studentId?.message}
              {...register('studentId', { required: 'Student is required' })}
            >
              <MenuItem value="">Select a student</MenuItem>
              {studentOptions.map((option) => (
                <MenuItem key={option.value} value={String(option.value)}>
                  {option.label}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField
              select
              label="Subject"
              fullWidth
              required
              defaultValue={EMPTY_FORM.subjectId}
              error={Boolean(errors.subjectId)}
              helperText={errors.subjectId?.message}
              {...register('subjectId', { required: 'Subject is required' })}
            >
              <MenuItem value="">Select a subject</MenuItem>
              {subjectOptions.map((option) => (
                <MenuItem key={option.value} value={String(option.value)}>
                  {option.label}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField
              label="Attendance date"
              type="date"
              fullWidth
              required
              InputLabelProps={{ shrink: true }}
              error={Boolean(errors.attendanceDate)}
              helperText={errors.attendanceDate?.message}
              {...register('attendanceDate', { required: 'Date is required' })}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField
              select
              label="Status"
              fullWidth
              required
              defaultValue={EMPTY_FORM.status}
              error={Boolean(errors.status)}
              helperText={errors.status?.message}
              {...register('status', { required: 'Status is required' })}
            >
              {ATTENDANCE_STATUSES.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  {option.label}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12 }}>
            <TextField
              label="Remarks"
              fullWidth
              multiline
              minRows={2}
              {...register('remarks')}
            />
          </Grid>
        </Grid>
      </FormDialog>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete attendance record"
        message={deleteTarget ? `Delete the ${deleteTarget.status || ''} attendance record for ${deleteTarget.studentName || 'this student'} on ${formatDate(deleteTarget.attendanceDate)}?` : ''}
        confirmLabel="Delete"
        loading={deleting}
        error={deleteError}
        onCancel={() => { if (!deleting) { setDeleteTarget(null); setDeleteError(''); } }}
        onConfirm={confirmDelete}
      />
      <FeedbackSnackbar open={feedback.open} message={feedback.message} severity={feedback.severity} onClose={() => setFeedback((c) => ({ ...c, open: false }))} />
    </>
  );
}
