import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import AssignmentIndOutlinedIcon from '@mui/icons-material/AssignmentIndOutlined';
import PersonAddAlt1OutlinedIcon from '@mui/icons-material/PersonAddAlt1Outlined';
import PersonRemoveOutlinedIcon from '@mui/icons-material/PersonRemoveOutlined';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Chip from '@mui/material/Chip';
import Dialog from '@mui/material/Dialog';
import DialogActions from '@mui/material/DialogActions';
import DialogContent from '@mui/material/DialogContent';
import DialogTitle from '@mui/material/DialogTitle';
import Divider from '@mui/material/Divider';
import IconButton from '@mui/material/IconButton';
import MenuItem from '@mui/material/MenuItem';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import Tab from '@mui/material/Tab';
import Tabs from '@mui/material/Tabs';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import Typography from '@mui/material/Typography';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { studentApi, subjectApi, teacherApi } from '../api/resources.js';
import { useRequest } from '../hooks/useRequest.js';
import { getApiErrorMessage } from '../utils/api.js';
import { currentAcademicYear, ENROLLMENT_STATUSES, SEMESTERS } from '../utils/academic.js';
import { formatDate } from '../utils/formatters.js';

function TabPanel({ value, index, children }) {
  if (value !== index) return null;
  return <Box sx={{ pt: 2 }}>{children}</Box>;
}

function currentYear() {
  return currentAcademicYear();
}

export default function SubjectAssignmentsDialog({ open, subject, onClose }) {
  const [tab, setTab] = useState(0);
  const [actionError, setActionError] = useState('');

  const [removeTeacherTarget, setRemoveTeacherTarget] = useState(null);
  const [removeStudentTarget, setRemoveStudentTarget] = useState(null);
  const [removeLoading, setRemoveLoading] = useState(false);
  const [removeError, setRemoveError] = useState('');

  const subjectId = subject?.id;

  const {
    data: teachers,
    loading: teachersLoading,
    error: teachersError,
    reload: reloadTeachers,
    setError: setTeachersError
  } = useRequest(() => subjectApi.teachers(subjectId), [], { immediate: false });

  const {
    data: students,
    loading: studentsLoading,
    error: studentsError,
    reload: reloadStudents,
    setError: setStudentsError
  } = useRequest(() => subjectApi.students(subjectId), [], { immediate: false });

  const { data: teacherOptionsData, loading: teacherOptionsLoading, reload: reloadTeacherOptions } =
    useRequest(() => teacherApi.list({ page: 0, size: 100, sortBy: 'id', direction: 'asc' }), [], {
      immediate: false
    });

  const { data: studentOptionsData, loading: studentOptionsLoading, reload: reloadStudentOptions } =
    useRequest(() => studentApi.list({ page: 0, size: 100, sortBy: 'id', direction: 'asc' }), [], {
      immediate: false
    });

  const teacherForm = useForm({
    defaultValues: { teacherId: '', academicYear: currentYear() }
  });
  const studentForm = useForm({
    defaultValues: {
      studentId: '',
      academicYear: currentYear(),
      semester: subject?.semester || 1,
      enrollmentStatus: 'ENROLLED'
    }
  });

  useEffect(() => {
    if (open && subjectId) {
      setTab(0);
      setActionError('');
      setRemoveError('');
      setRemoveTeacherTarget(null);
      setRemoveStudentTarget(null);
      teacherForm.reset({ teacherId: '', academicYear: currentYear() });
      studentForm.reset({
        studentId: '',
        academicYear: currentYear(),
        semester: subject?.semester || 1,
        enrollmentStatus: 'ENROLLED'
      });
      reloadTeachers().catch(() => {});
      reloadStudents().catch(() => {});
      reloadTeacherOptions().catch(() => {});
      reloadStudentOptions().catch(() => {});
    }
  }, [open, subjectId]); // eslint-disable-line react-hooks/exhaustive-deps

  const teacherOptions = teacherOptionsData?.content || [];
  const studentOptions = studentOptionsData?.content || [];
  const assignedTeachers = Array.isArray(teachers) ? teachers : [];
  const enrolledStudents = Array.isArray(students) ? students : [];

  const teacherColumns = useMemo(
    () => [
      { id: 'teacherName', label: 'Teacher' },
      { id: 'academicYear', label: 'Academic year' },
      {
        id: 'assignedAt',
        label: 'Assigned at',
        render: (row) => formatDate(row.assignedAt)
      }
    ],
    []
  );

  const studentColumns = useMemo(
    () => [
      { id: 'studentName', label: 'Student' },
      { id: 'academicYear', label: 'Academic year' },
      { id: 'semester', label: 'Semester' },
      {
        id: 'enrollmentStatus',
        label: 'Status',
        render: (row) => <StatusChip value={row.enrollmentStatus} />
      },
      {
        id: 'enrolledAt',
        label: 'Enrolled at',
        render: (row) => formatDate(row.enrolledAt)
      }
    ],
    []
  );

  async function handleAssignTeacher(values) {
    if (!subjectId) return;
    setActionError('');
    try {
      await subjectApi.assignTeacher(subjectId, Number(values.teacherId), {
        academicYear: values.academicYear.trim()
      });
      teacherForm.reset({ teacherId: '', academicYear: values.academicYear.trim() || currentYear() });
      await reloadTeachers();
    } catch (err) {
      setActionError(getApiErrorMessage(err, 'Unable to assign teacher.'));
    }
  }

  async function handleEnrollStudent(values) {
    if (!subjectId) return;
    setActionError('');
    try {
      await subjectApi.enrollStudent(subjectId, Number(values.studentId), {
        academicYear: values.academicYear.trim(),
        semester: Number(values.semester),
        enrollmentStatus: values.enrollmentStatus
      });
      studentForm.reset({
        studentId: '',
        academicYear: values.academicYear.trim() || currentYear(),
        semester: Number(values.semester),
        enrollmentStatus: values.enrollmentStatus
      });
      await reloadStudents();
    } catch (err) {
      setActionError(getApiErrorMessage(err, 'Unable to enroll student.'));
    }
  }

  async function confirmRemove() {
    if (!subjectId) return;
    setRemoveLoading(true);
    setRemoveError('');
    try {
      if (removeTeacherTarget) {
        await subjectApi.unassignTeacher(subjectId, removeTeacherTarget.teacherId);
        setRemoveTeacherTarget(null);
        await reloadTeachers();
      } else if (removeStudentTarget) {
        await subjectApi.unenrollStudent(subjectId, removeStudentTarget.studentId);
        setRemoveStudentTarget(null);
        await reloadStudents();
      }
    } catch (err) {
      setRemoveError(getApiErrorMessage(err, 'Unable to remove assignment.'));
    } finally {
      setRemoveLoading(false);
    }
  }

  function closeRemove() {
    if (removeLoading) return;
    setRemoveTeacherTarget(null);
    setRemoveStudentTarget(null);
    setRemoveError('');
  }

  const title = subject ? `Assignments - ${subject.name}` : 'Assignments';
  const subtitle = subject
    ? `${subject.code || ''}${subject.code ? ' · ' : ''}${subject.courseName || 'Course'}`
    : '';

  return (
    <>
      <Dialog open={open} onClose={onClose} maxWidth="lg" fullWidth>
        <DialogTitle>
          <Stack direction="row" spacing={1} alignItems="center">
            <AssignmentIndOutlinedIcon color="primary" />
            <Box>
              <Typography variant="h6" component="span">
                {title}
              </Typography>
              {subtitle && (
                <Typography variant="body2" color="text.secondary">
                  {subtitle}
                </Typography>
              )}
            </Box>
          </Stack>
        </DialogTitle>
        <Divider />
        <DialogContent sx={{ pt: 1 }}>
          {actionError && <ErrorAlert message={actionError} />}

          <Tabs value={tab} onChange={(_e, v) => setTab(v)} aria-label="Assignment sections">
            <Tab label={`Teachers (${assignedTeachers.length})`} id="assign-tab-0" />
            <Tab label={`Students (${enrolledStudents.length})`} id="assign-tab-1" />
          </Tabs>

          <TabPanel value={tab} index={0}>
            <Stack spacing={2}>
              <Paper variant="outlined" sx={{ p: 2 }}>
                <Typography variant="subtitle2" sx={{ mb: 1.5 }}>
                  Assign a teacher
                </Typography>
                <Stack
                  component="form"
                  direction={{ xs: 'column', md: 'row' }}
                  spacing={2}
                  alignItems={{ xs: 'stretch', md: 'flex-start' }}
                  onSubmit={teacherForm.handleSubmit(handleAssignTeacher)}
                  noValidate
                >
                  <TextField
                    label="Teacher"
                    select
                    required
                    size="small"
                    sx={{ minWidth: 240, flex: 1 }}
                    defaultValue=""
                    disabled={teacherOptionsLoading}
                    error={Boolean(teacherForm.formState.errors.teacherId)}
                    helperText={teacherForm.formState.errors.teacherId?.message || ''}
                    {...teacherForm.register('teacherId', { required: 'Select a teacher.' })}
                  >
                    <MenuItem value="" disabled>
                      {teacherOptionsLoading ? 'Loading...' : 'Select a teacher'}
                    </MenuItem>
                    {teacherOptions.map((t) => (
                      <MenuItem key={t.id} value={t.id}>
                        {t.fullName || t.name || `Teacher #${t.id}`}
                        {t.email ? ` (${t.email})` : ''}
                      </MenuItem>
                    ))}
                  </TextField>
                  <TextField
                    label="Academic year"
                    required
                    size="small"
                    sx={{ width: { xs: '100%', md: 180 } }}
                    placeholder="2025-2026"
                    error={Boolean(teacherForm.formState.errors.academicYear)}
                    helperText={teacherForm.formState.errors.academicYear?.message || 'Format: YYYY-YYYY'}
                    {...teacherForm.register('academicYear', {
                      required: 'Academic year is required.',
                      pattern: {
                        value: /^\d{4}-\d{4}$/,
                        message: 'Use format YYYY-YYYY.'
                      }
                    })}
                  />
                  <Button
                    type="submit"
                    variant="contained"
                    startIcon={<PersonAddAlt1OutlinedIcon />}
                    disabled={teacherForm.formState.isSubmitting}
                    sx={{ whiteSpace: 'nowrap', minHeight: 40 }}
                  >
                    {teacherForm.formState.isSubmitting ? 'Assigning...' : 'Assign'}
                  </Button>
                </Stack>
              </Paper>

              <Box>
                <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 1 }}>
                  <Typography variant="subtitle2">Assigned teachers</Typography>
                  {teachersError && (
                    <Button size="small" onClick={() => { setTeachersError(''); reloadTeachers().catch(() => {}); }}>
                      Retry
                    </Button>
                  )}
                </Stack>
                {teachersError && <ErrorAlert message={teachersError} />}
                <DataTable
                  columns={teacherColumns}
                  rows={assignedTeachers}
                  keyId="teacherId"
                  loading={teachersLoading}
                  emptyMessage="No teachers assigned to this subject."
                  actions={(row) => (
                    <Tooltip title="Unassign">
                      <IconButton
                        size="small"
                        color="error"
                        aria-label="Unassign teacher"
                        onClick={() => {
                          setRemoveError('');
                          setRemoveTeacherTarget(row);
                        }}
                      >
                        <PersonRemoveOutlinedIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  )}
                />
              </Box>
            </Stack>
          </TabPanel>

          <TabPanel value={tab} index={1}>
            <Stack spacing={2}>
              <Paper variant="outlined" sx={{ p: 2 }}>
                <Typography variant="subtitle2" sx={{ mb: 1.5 }}>
                  Enroll a student
                </Typography>
                <Stack
                  component="form"
                  spacing={2}
                  onSubmit={studentForm.handleSubmit(handleEnrollStudent)}
                  noValidate
                >
                  <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
                    <TextField
                      label="Student"
                      select
                      required
                      size="small"
                      sx={{ minWidth: 240, flex: 1 }}
                      defaultValue=""
                      disabled={studentOptionsLoading}
                      error={Boolean(studentForm.formState.errors.studentId)}
                      helperText={studentForm.formState.errors.studentId?.message || ''}
                      {...studentForm.register('studentId', { required: 'Select a student.' })}
                    >
                      <MenuItem value="" disabled>
                        {studentOptionsLoading ? 'Loading...' : 'Select a student'}
                      </MenuItem>
                      {studentOptions.map((s) => (
                        <MenuItem key={s.id} value={s.id}>
                          {s.fullName || s.name || `Student #${s.id}`}
                          {s.rollNumber ? ` (${s.rollNumber})` : ''}
                        </MenuItem>
                      ))}
                    </TextField>
                    <TextField
                      label="Academic year"
                      required
                      size="small"
                      sx={{ width: { xs: '100%', md: 180 } }}
                      placeholder="2025-2026"
                      error={Boolean(studentForm.formState.errors.academicYear)}
                      helperText={studentForm.formState.errors.academicYear?.message || 'YYYY-YYYY'}
                      {...studentForm.register('academicYear', {
                        required: 'Academic year is required.',
                        pattern: {
                          value: /^\d{4}-\d{4}$/,
                          message: 'Use format YYYY-YYYY.'
                        }
                      })}
                    />
                  </Stack>
                  <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} alignItems={{ md: 'flex-start' }}>
                    <TextField
                      label="Semester"
                      select
                      required
                      size="small"
                      sx={{ minWidth: 160 }}
                      defaultValue={subject?.semester || 1}
                      error={Boolean(studentForm.formState.errors.semester)}
                      helperText={studentForm.formState.errors.semester?.message || ''}
                      {...studentForm.register('semester', {
                        required: 'Semester is required.',
                        valueAsNumber: true,
                        min: { value: 1, message: 'Min 1.' },
                        max: { value: 12, message: 'Max 12.' }
                      })}
                    >
                      {SEMESTERS.map((option) => (
                        <MenuItem key={option.value} value={option.value}>
                          {option.label}
                        </MenuItem>
                      ))}
                    </TextField>
                    <TextField
                      label="Enrollment status"
                      select
                      required
                      size="small"
                      sx={{ minWidth: 180 }}
                      defaultValue="ENROLLED"
                      error={Boolean(studentForm.formState.errors.enrollmentStatus)}
                      helperText={studentForm.formState.errors.enrollmentStatus?.message || ''}
                      {...studentForm.register('enrollmentStatus', {
                        required: 'Status is required.'
                      })}
                    >
                      {ENROLLMENT_STATUSES.map((option) => (
                        <MenuItem key={option.value} value={option.value}>
                          {option.label}
                        </MenuItem>
                      ))}
                    </TextField>
                    <Button
                      type="submit"
                      variant="contained"
                      startIcon={<PersonAddAlt1OutlinedIcon />}
                      disabled={studentForm.formState.isSubmitting}
                      sx={{ whiteSpace: 'nowrap', minHeight: 40 }}
                    >
                      {studentForm.formState.isSubmitting ? 'Enrolling...' : 'Enroll'}
                    </Button>
                  </Stack>
                </Stack>
                {subject?.courseName && (
                  <Typography variant="caption" color="text.secondary" sx={{ mt: 1, display: 'block' }}>
                    Note: student must belong to the same course as this subject ({subject.courseName}).
                  </Typography>
                )}
              </Paper>

              <Box>
                <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 1 }}>
                  <Typography variant="subtitle2">Enrolled students</Typography>
                  {studentsError && (
                    <Button size="small" onClick={() => { setStudentsError(''); reloadStudents().catch(() => {}); }}>
                      Retry
                    </Button>
                  )}
                </Stack>
                {studentsError && <ErrorAlert message={studentsError} />}
                <DataTable
                  columns={studentColumns}
                  rows={enrolledStudents}
                  keyId="studentId"
                  loading={studentsLoading}
                  emptyMessage="No students enrolled in this subject."
                  actions={(row) => (
                    <Tooltip title="Unenroll">
                      <IconButton
                        size="small"
                        color="error"
                        aria-label="Unenroll student"
                        onClick={() => {
                          setRemoveError('');
                          setRemoveStudentTarget(row);
                        }}
                      >
                        <PersonRemoveOutlinedIcon fontSize="small" />
                      </IconButton>
                    </Tooltip>
                  )}
                />
              </Box>
            </Stack>
          </TabPanel>
        </DialogContent>
        <Divider />
        <DialogActions>
          <Chip
            size="small"
            label={subject ? `Subject ID: ${subject.id}` : ''}
            variant="outlined"
            sx={{ mr: 'auto', ml: 1, visibility: subject ? 'visible' : 'hidden' }}
          />
          <Button onClick={onClose}>Close</Button>
        </DialogActions>
      </Dialog>

      <ConfirmDialog
        open={Boolean(removeTeacherTarget)}
        title="Unassign teacher"
        message={
          removeTeacherTarget
            ? `Unassign ${removeTeacherTarget.teacherName || 'this teacher'} from ${subject?.name || 'this subject'}?`
            : ''
        }
        confirmLabel="Unassign"
        loading={removeLoading}
        error={removeError}
        onCancel={closeRemove}
        onConfirm={confirmRemove}
      />

      <ConfirmDialog
        open={Boolean(removeStudentTarget)}
        title="Unenroll student"
        message={
          removeStudentTarget
            ? `Unenroll ${removeStudentTarget.studentName || 'this student'} from ${subject?.name || 'this subject'}?`
            : ''
        }
        confirmLabel="Unenroll"
        loading={removeLoading}
        error={removeError}
        onCancel={closeRemove}
        onConfirm={confirmRemove}
      />
    </>
  );
}
