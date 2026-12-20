import { useEffect, useMemo, useState } from 'react';
import Alert from '@mui/material/Alert';
import Button from '@mui/material/Button';
import Divider from '@mui/material/Divider';
import DownloadIcon from '@mui/icons-material/Download';
import Grid from '@mui/material/Grid2';
import MenuItem from '@mui/material/MenuItem';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Typography from '@mui/material/Typography';
import { resultApi, studentApi } from '../api/resources';
import DataTable from '../components/DataTable.jsx';
import EmptyState from '../components/EmptyState.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import PageHeader from '../components/PageHeader.jsx';
import { useAuth } from '../hooks/useAuth';
import { getApiErrorMessage } from '../utils/api';
import { academicYearOptions, currentAcademicYear, SEMESTERS } from '../utils/academic';
import { ROLES } from '../utils/constants';
import { formatNumber } from '../utils/formatters';

function asStudentOptions(items) {
  return (items || []).map((s) => ({
    value: s.id,
    label: `${s.rollNumber ? `${s.rollNumber} - ` : ''}${s.fullName || `Student #${s.id}`}`
  }));
}

export default function ResultsPage() {
  const { user } = useAuth();
  const role = user?.role;
  const isAdmin = role === ROLES.ADMIN;
  const isStudent = role === ROLES.STUDENT;
  const isTeacher = role === ROLES.TEACHER;
  const ownStudentId = user?.studentId;

  const [students, setStudents] = useState([]);
  const [selectedStudentId, setSelectedStudentId] = useState('');
  const [academicYear, setAcademicYear] = useState(currentAcademicYear());
  const [semester, setSemester] = useState('');
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [loadedKey, setLoadedKey] = useState('');
  const [downloadingPdf, setDownloadingPdf] = useState(false);
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const studentOptions = useMemo(() => asStudentOptions(students), [students]);
  const yearOptions = useMemo(() => {
    const base = academicYearOptions(6);
    return base.includes(academicYear) ? base : [academicYear, ...base];
  }, [academicYear]);

  useEffect(() => {
    if (!isAdmin) return;
    let active = true;
    studentApi
      .list({ page: 0, size: 100, sortBy: 'fullName', direction: 'asc' })
      .then((res) => {
        if (active) setStudents(res?.content || []);
      })
      .catch((e) => {
        if (active) setError(getApiErrorMessage(e, 'Failed to load students.'));
      });
    return () => {
      active = false;
    };
  }, [isAdmin]);

  useEffect(() => {
    if (isStudent && ownStudentId) {
      setSelectedStudentId(String(ownStudentId));
    }
  }, [isStudent, ownStudentId]);

  const loadReport = async (studentIdValue = selectedStudentId) => {
    if (isTeacher) return;
    const studentId = isStudent ? ownStudentId : Number(studentIdValue);
    if (!studentId) {
      setError('Select a student to view a report card.');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const data = await resultApi.reportCard(studentId, {
        academicYear: academicYear || undefined,
        semester: semester || undefined
      });
      setReport(data);
      setLoadedKey(`${studentId}-${academicYear}-${semester}`);
    } catch (e) {
      setReport(null);
      setError(getApiErrorMessage(e, 'Failed to load report card.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (isStudent && ownStudentId) {
      loadReport(String(ownStudentId));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isStudent, ownStudentId]);

  const handleDownloadPdf = async () => {
    const studentId = isStudent ? ownStudentId : Number(selectedStudentId);
    if (!studentId) {
      setError('Select a student before downloading a report card.');
      return;
    }
    setDownloadingPdf(true);
    try {
      await resultApi.downloadPdf(studentId, {
        academicYear: academicYear || undefined,
        semester: semester || undefined
      });
      setFeedback({ open: true, message: 'Report card PDF downloaded.', severity: 'success' });
    } catch (e) {
      setFeedback({
        open: true,
        message: getApiErrorMessage(e, 'Unable to download the report card PDF.'),
        severity: 'error'
      });
    } finally {
      setDownloadingPdf(false);
    }
  };

  const columns = [
    { id: 'subjectCode', label: 'Code', render: (row) => row.subjectCode || '—' },
    { id: 'subjectName', label: 'Subject', render: (row) => row.subjectName || '—' },
    { id: 'credits', label: 'Credits', render: (row) => row.credits ?? '—' },
    { id: 'marksObtained', label: 'Marks', render: (row) => formatNumber(row.marksObtained) },
    { id: 'maximumMarks', label: 'Max', render: (row) => formatNumber(row.maximumMarks) },
    { id: 'percentage', label: 'Percentage', render: (row) => `${formatNumber(row.percentage)}%` },
    { id: 'grade', label: 'Grade', render: (row) => row.grade || '—' },
    { id: 'gradePoints', label: 'Grade points', render: (row) => formatNumber(row.gradePoints) }
  ];

  return (
    <>
      <PageHeader
        title="Results"
        subtitle={
          isStudent
            ? 'View your report card and grades.'
            : isAdmin
              ? 'Generate a student report card by academic year and semester.'
              : 'Report card access'
        }
      />

      {isTeacher ? (
        <EmptyState
          title="Report cards are not available for teachers"
          message="Report cards are available to administrators and the student. You can view marks and attendance from their respective pages."
        />
      ) : null}

      {!isTeacher && (
        <>
          {error && <ErrorAlert message={error} onRetry={() => loadReport()} />}

          <Paper sx={{ p: 2, mb: 2 }}>
            <Grid container spacing={2}>
              {isAdmin && (
                <Grid size={{ xs: 12, md: 4 }}>
                  <TextField
                    select
                    label="Student"
                    value={selectedStudentId}
                    onChange={(e) => setSelectedStudentId(e.target.value)}
                    fullWidth
                    helperText="Select the student to generate a report card."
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
              <Grid size={{ xs: 12, md: isAdmin ? 3 : 5 }}>
                <TextField
                  select
                  label="Academic year"
                  value={academicYear}
                  onChange={(e) => setAcademicYear(e.target.value)}
                  fullWidth
                >
                  {yearOptions.map((year) => (
                    <MenuItem key={year} value={year}>
                      {year}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid size={{ xs: 12, md: isAdmin ? 3 : 5 }}>
                <TextField
                  select
                  label="Semester"
                  value={semester}
                  onChange={(e) => setSemester(e.target.value)}
                  fullWidth
                  helperText="Optional"
                >
                  <MenuItem value="">All semesters</MenuItem>
                  {SEMESTERS.map((option) => (
                    <MenuItem key={option.value} value={String(option.value)}>
                      {option.label}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid size={{ xs: 12, md: 2 }} sx={{ display: 'flex', alignItems: 'center' }}>
                <Button
                  variant="contained"
                  onClick={() => loadReport()}
                  disabled={loading || (isAdmin && !selectedStudentId)}
                  fullWidth
                >
                  {loading ? 'Loading...' : 'Load report'}
                </Button>
              </Grid>
            </Grid>
            {isStudent && !ownStudentId && (
              <Alert severity="warning" sx={{ mt: 2 }}>
                Your account is not linked to a student record yet.
              </Alert>
            )}
          </Paper>

          {loading && !report ? <LoadingScreen message="Loading report card..." minHeight={120} /> : null}

          {!loading && !report && !error ? (
            <EmptyState
              title="No report card loaded"
              message={isAdmin ? 'Select a student and load their report card.' : 'Your report card will appear here when available.'}
            />
          ) : null}

          {!loading && report ? (
            <Paper sx={{ p: 2 }}>
              <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" spacing={2} sx={{ mb: 2 }}>
                <div>
                  <Typography variant="h6" component="h2">
                    {report.studentName || 'Student'}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Roll: {report.rollNumber || '—'} {report.courseName ? `| Course: ${report.courseName}` : ''}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Academic year: {report.academicYear || '—'} {report.semester ? `| Semester: ${report.semester}` : ''}
                  </Typography>
                </div>
                <Stack direction="row" spacing={2} flexWrap="wrap" alignItems="center">
                  <Button
                    variant="outlined"
                    startIcon={<DownloadIcon />}
                    onClick={handleDownloadPdf}
                    disabled={downloadingPdf}
                  >
                    {downloadingPdf ? 'Preparing...' : 'Download PDF'}
                  </Button>
                  <Paper variant="outlined" sx={{ p: 1.5, minWidth: 120 }}>
                    <Typography variant="caption" color="text.secondary">GPA</Typography>
                    <Typography variant="h6">{formatNumber(report.gpa)}</Typography>
                  </Paper>
                  <Paper variant="outlined" sx={{ p: 1.5, minWidth: 120 }}>
                    <Typography variant="caption" color="text.secondary">Overall %</Typography>
                    <Typography variant="h6">{formatNumber(report.overallPercentage)}%</Typography>
                  </Paper>
                  <Paper variant="outlined" sx={{ p: 1.5, minWidth: 120 }}>
                    <Typography variant="caption" color="text.secondary">Overall grade</Typography>
                    <Typography variant="h6">{report.overallGrade || '—'}</Typography>
                  </Paper>
                </Stack>
              </Stack>

              <Divider sx={{ mb: 2 }} />

              <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                Total marks: {formatNumber(report.totalMarksObtained)} / {formatNumber(report.totalMaximumMarks)}
              </Typography>

              {report.subjects && report.subjects.length > 0 ? (
                <DataTable columns={columns} rows={report.subjects} keyId="subjectId" emptyMessage="No subject results found." />
              ) : (
                <EmptyState title="No subject results" message="No subject results were found for the selected report card filters." />
              )}

              {loadedKey ? (
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 2 }}>
                  Report loaded for the selected filters.
                </Typography>
              ) : null}
            </Paper>
          ) : null}
        </>
      )}

      <FeedbackSnackbar
        open={feedback.open}
        message={feedback.message}
        severity={feedback.severity}
        onClose={() => setFeedback((current) => ({ ...current, open: false }))}
      />
    </>
  );
}
