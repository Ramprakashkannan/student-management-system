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
import { markApi, studentApi, subjectApi } from '../api/resources';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import EmptyState from '../components/EmptyState.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import FormDialog from '../components/FormDialog.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import PageHeader from '../components/PageHeader.jsx';
import { useAuth } from '../hooks/useAuth';
import { getApiErrorMessage } from '../utils/api';
import { currentAcademicYear, EXAM_TYPES, SEMESTERS } from '../utils/academic';
import { ROLES } from '../utils/constants';
import { dateInputValue, integerOrNull, nullableString } from '../utils/form';
import { formatNumber } from '../utils/formatters';

const EMPTY_FORM = {
  studentId: '',
  subjectId: '',
  examinationType: 'INTERNAL',
  marksObtained: '',
  maximumMarks: '',
  examDate: '',
  academicYear: currentAcademicYear(),
  semester: '',
  remarks: ''
};

function asOptions(items, labelFn) {
  return (items || []).map((item) => ({ value: item.id, label: labelFn(item) }));
}

export default function MarksPage() {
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

  const loadRefs = async () => {
    if (!isManager) return;
    try {
      const [subjectRes, studentRes] = await Promise.all([
        subjectApi.list({ page: 0, size: 100, sortBy: 'name', direction: 'asc' }),
        studentApi.list({ page: 0, size: 100, sortBy: 'fullName', direction: 'asc' })
      ]);
      setSubjects(subjectRes?.content || []);
      setStudents(studentRes?.content || []);
    } catch (e) {
      setError((prev) => prev || getApiErrorMessage(e, 'Failed to load subjects or students.'));
    }
  };

  const loadMarks = async () => {
    setLoading(true);
    setError('');
    try {
      if (isStudent) {
        if (!studentId) {
          setRows([]);
          setError('Your account is not linked to a student record yet.');
          return;
        }
        const data = await markApi.byStudent(studentId);
        setRows(Array.isArray(data) ? data : []);
      } else {
        if (!selectedSubjectId) {
          setRows([]);
          return;
        }
        const data = await markApi.bySubject(selectedSubjectId);
        setRows(Array.isArray(data) ? data : []);
      }
    } catch (e) {
      setRows([]);
      setError(getApiErrorMessage(e, 'Failed to load marks.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRefs();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [role]);

  useEffect(() => {
    if (isStudent) {
      loadMarks();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [role, studentId]);

  useEffect(() => {
    if (isManager && selectedSubjectId) {
      loadMarks();
    }
    if (isManager && !selectedSubjectId) {
      setRows([]);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedSubjectId]);

  const openCreate = () => {
    setEditing(null);
    setFormError('');
    reset({
      ...EMPTY_FORM,
      subjectId: selectedSubjectId || '',
      academicYear: currentAcademicYear()
    });
    setDialogOpen(true);
  };

  const openEdit = (row) => {
    setEditing(row);
    setFormError('');
    reset({
      studentId: row.studentId ?? '',
      subjectId: row.subjectId ?? '',
      examinationType: row.examinationType || 'INTERNAL',
      marksObtained: row.marksObtained ?? '',
      maximumMarks: row.maximumMarks ?? '',
      examDate: dateInputValue(row.examDate),
      academicYear: row.academicYear || currentAcademicYear(),
      semester: row.semester ?? '',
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
      examinationType: values.examinationType,
      marksObtained: values.marksObtained === '' ? null : Number(values.marksObtained),
      maximumMarks: values.maximumMarks === '' ? null : Number(values.maximumMarks),
      examDate: values.examDate || null,
      academicYear: String(values.academicYear || '').trim(),
      semester: integerOrNull(values.semester),
      remarks: nullableString(values.remarks)
    };

    try {
      if (editing) {
        await markApi.update(editing.id, payload);
      } else {
        await markApi.create(payload);
      }
      setDialogOpen(false);
      setEditing(null);
      await loadMarks();
      setFeedback({ open: true, message: editing ? 'Marks updated.' : 'Marks recorded.', severity: 'success' });
    } catch (e) {
      setFormError(getApiErrorMessage(e, 'Failed to save mark record.'));
    } finally {
      setSaving(false);
    }
  });

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    setDeleteError('');
    try {
      await markApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      await loadMarks();
      setFeedback({ open: true, message: 'Mark record deleted.', severity: 'success' });
    } catch (e) {
      setDeleteError(getApiErrorMessage(e, 'Failed to delete mark record.'));
    } finally {
      setDeleting(false);
    }
  };

  const columns = [
    { id: 'studentName', label: 'Student', render: (row) => row.studentName || '—' },
    { id: 'subjectName', label: 'Subject', render: (row) => row.subjectName || '—' },
    { id: 'examinationType', label: 'Exam type', render: (row) => row.examinationType || '—' },
    {
      id: 'marks',
      label: 'Marks',
      render: (row) => `${formatNumber(row.marksObtained)} / ${formatNumber(row.maximumMarks)}`
    },
    { id: 'percentage', label: '%', render: (row) => `${formatNumber(row.percentage)}%` },
    { id: 'academicYear', label: 'Academic year', render: (row) => row.academicYear || '—' },
    { id: 'semester', label: 'Semester', render: (row) => row.semester ?? '—' }
  ];

  return (
    <>
      <PageHeader
        title="Marks"
        subtitle={isStudent ? 'View your marks across subjects and examinations.' : 'Record and review marks by subject.'}
        actions={
          isManager ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate} disabled={subjects.length === 0 && students.length === 0}>
              Add marks
            </Button>
          ) : null
        }
      />

      {error && <ErrorAlert message={error} onRetry={loadMarks} />}

      {isManager && (
        <Paper sx={{ p: 2, mb: 2 }}>
          <Grid container spacing={2}>
            <Grid size={{ xs: 12, md: 7 }}>
              <TextField
                select
                label="Subject"
                value={selectedSubjectId}
                onChange={(e) => setSelectedSubjectId(e.target.value)}
                fullWidth
                helperText="Select a subject to load mark records."
              >
                <MenuItem value="">Select a subject</MenuItem>
                {subjectOptions.map((option) => (
                  <MenuItem key={option.value} value={String(option.value)}>
                    {option.label}
                  </MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12, md: 3 }} sx={{ display: 'flex', alignItems: 'center' }}>
              <Button onClick={loadMarks} disabled={!selectedSubjectId || loading} variant="outlined">
                Refresh
              </Button>
            </Grid>
          </Grid>
        </Paper>
      )}

      {loading && rows.length === 0 ? <LoadingScreen message="Loading marks..." minHeight={120} /> : null}

      {!loading && isManager && !selectedSubjectId ? (
        <EmptyState title="Select a subject" message="Choose a subject to view and manage mark records." />
      ) : null}

      {!loading && (isStudent || selectedSubjectId) ? (
        <Paper sx={{ p: 2 }}>
          {rows.length === 0 && !error ? (
            <EmptyState title="No marks found" message="Mark records will appear here once they are available." />
          ) : (
            <DataTable
              columns={columns}
              rows={rows}
              emptyMessage="No marks found."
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

      <FormDialog
        open={dialogOpen}
        title={editing ? 'Edit marks' : 'Add marks'}
        subtitle="Enter marks for a student in a subject."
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
              select
              label="Examination type"
              fullWidth
              required
              defaultValue={EMPTY_FORM.examinationType}
              error={Boolean(errors.examinationType)}
              helperText={errors.examinationType?.message}
              {...register('examinationType', { required: 'Examination type is required' })}
            >
              {EXAM_TYPES.map((option) => (
                <MenuItem key={option.value} value={option.value}>
                  {option.label}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField
              label="Academic year"
              fullWidth
              required
              placeholder="2025-2026"
              error={Boolean(errors.academicYear)}
              helperText={errors.academicYear?.message || "Format: YYYY-YYYY"}
              {...register('academicYear', {
                required: 'Academic year is required',
                pattern: { value: /^\d{4}-\d{4}$/, message: 'Use format YYYY-YYYY' }
              })}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 4 }}>
            <TextField
              label="Marks obtained"
              type="number"
              fullWidth
              required
              inputProps={{ min: 0, step: '0.01' }}
              error={Boolean(errors.marksObtained)}
              helperText={errors.marksObtained?.message}
              {...register('marksObtained', {
                required: 'Marks obtained is required',
                min: { value: 0, message: 'Must be 0 or greater' }
              })}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 4 }}>
            <TextField
              label="Maximum marks"
              type="number"
              fullWidth
              required
              inputProps={{ min: 0.01, step: '0.01' }}
              error={Boolean(errors.maximumMarks)}
              helperText={errors.maximumMarks?.message}
              {...register('maximumMarks', {
                required: 'Maximum marks is required',
                min: { value: 0.01, message: 'Must be greater than 0' }
              })}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 4 }}>
            <TextField
              select
              label="Semester"
              fullWidth
              defaultValue={EMPTY_FORM.semester}
              {...register('semester')}
            >
              <MenuItem value="">None</MenuItem>
              {SEMESTERS.map((option) => (
                <MenuItem key={option.value} value={String(option.value)}>
                  {option.label}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField
              label="Exam date"
              type="date"
              fullWidth
              InputLabelProps={{ shrink: true }}
              {...register('examDate')}
            />
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <TextField label="Remarks" fullWidth {...register('remarks')} />
          </Grid>
        </Grid>
      </FormDialog>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete mark record"
        message={deleteTarget ? `Delete the ${deleteTarget.examinationType || ''} mark for ${deleteTarget.studentName || 'this student'} in ${deleteTarget.subjectName || 'this subject'}?` : ''}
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
