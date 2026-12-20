import { useNavigate, useParams } from 'react-router-dom';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Divider from '@mui/material/Divider';
import Grid from '@mui/material/Grid2';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import ErrorAlert from '../components/ErrorAlert.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useRequest } from '../hooks/useRequest.js';
import { studentApi } from '../api/resources.js';
import { ROLES } from '../utils/constants.js';
import { formatDate, formatDateTime } from '../utils/formatters.js';
import { ROUTES } from '../utils/routes.js';

function DetailField({ label, value }) {
  return (
    <Box>
      <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.5 }}>
        {label}
      </Typography>
      {typeof value === 'string' || typeof value === 'number' ? (
        <Typography variant="body1">{value || 'â€”'}</Typography>
      ) : (
        value ?? <Typography variant="body1">â€”</Typography>
      )}
    </Box>
  );
}

export default function StudentDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const { data: student, error, loading, reload } = useRequest(() => studentApi.get(id), [id]);
  const backPath = user?.role === ROLES.STUDENT ? ROUTES.DASHBOARD : ROUTES.STUDENTS;

  if (loading && !student) {
    return <LoadingScreen message="Loading student details..." minHeight={220} />;
  }

  return (
    <>
      <PageHeader
        title={student?.fullName || 'Student Details'}
        subtitle={student?.rollNumber ? `Roll number: ${student.rollNumber}` : 'View student record details.'}
        actions={
          <Button
            variant="outlined"
            startIcon={<ArrowBackIcon />}
            onClick={() => navigate(backPath)}
          >
            Back
          </Button>
        }
      />

      <ErrorAlert message={error} onRetry={() => reload(id)} />

      {!error && student && (
        <Paper sx={{ p: 3 }}>
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2} sx={{ mb: 2 }}>
            <Box>
              <Typography variant="h6">{student.fullName}</Typography>
              <Typography variant="body2" color="text.secondary">
                {student.email}
              </Typography>
            </Box>
            <Box>
              <StatusChip value={student.status} />
            </Box>
          </Stack>

          <Divider sx={{ mb: 3 }} />

          <Grid container spacing={3}>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Roll Number" value={student.rollNumber} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Full Name" value={student.fullName} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Email" value={student.email} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Date of Birth" value={formatDate(student.dateOfBirth)} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Gender" value={student.gender} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Phone" value={student.phone || 'â€”'} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Admission Date" value={formatDate(student.admissionDate)} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Status" value={<StatusChip value={student.status} />} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Course" value={student.courseName || 'â€”'} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Course ID" value={student.courseId ?? 'â€”'} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="User ID" value={student.userId ?? 'â€”'} />
            </Grid>
            <Grid size={{ xs: 12 }}>
              <DetailField label="Address" value={student.address || 'â€”'} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Created At" value={formatDateTime(student.createdAt)} />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <DetailField label="Updated At" value={formatDateTime(student.updatedAt)} />
            </Grid>
          </Grid>
        </Paper>
      )}

      {!error && !student && !loading && (
        <Paper sx={{ p: 3 }}>
          <Typography color="text.secondary">Student record not found.</Typography>
        </Paper>
      )}
    </>
  );
}

