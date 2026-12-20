import { useCallback, useState } from 'react';
import Button from '@mui/material/Button';
import Chip from '@mui/material/Chip';
import Divider from '@mui/material/Divider';
import Grid from '@mui/material/Grid2';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import { authApi } from '../api/authApi.js';
import ChangePasswordDialog from './ChangePasswordDialog.jsx';
import EditProfileDialog from './EditProfileDialog.jsx';
import EmptyState from '../components/EmptyState.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import PageHeader from '../components/PageHeader.jsx';
import RoleChip from '../components/RoleChip.jsx';
import { useRequest } from '../hooks/useRequest.js';
import { ROLES } from '../utils/constants.js';
import { formatDateTime } from '../utils/formatters.js';

function Field({ label, value }) {
  return (
    <Grid size={{ xs: 12, sm: 6 }}>
      <Typography variant="caption" color="text.secondary" display="block">
        {label}
      </Typography>
      <Typography variant="body1" sx={{ mt: 0.5, wordBreak: 'break-word' }}>
        {value ?? '—'}
      </Typography>
    </Grid>
  );
}

export default function ProfilePage() {
  const [passwordOpen, setPasswordOpen] = useState(false);
  const [editOpen, setEditOpen] = useState(false);
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const loadProfile = useCallback(async () => {
    const response = await authApi.me();
    return response?.data ?? null;
  }, []);

  const { data: profile, error, loading, reload } = useRequest(loadProfile, [loadProfile]);

  const handleSaved = async (message) => {
    setPasswordOpen(false);
    setEditOpen(false);
    await reload();
    setFeedback({ open: true, message, severity: 'success' });
  };

  const canEditProfile = Boolean(profile?.studentId || profile?.teacherId);
  const isStudentProfile = profile?.role === ROLES.STUDENT;
  const isTeacherProfile = profile?.role === ROLES.TEACHER;
  const hasLinkedProfile = isStudentProfile || isTeacherProfile;

  return (
    <>
      <PageHeader
        title="Profile"
        subtitle="Your account details and password."
        actions={profile?.role ? <RoleChip role={profile.role} size="medium" /> : null}
      />

      {error && <ErrorAlert message={error} onRetry={reload} />}

      {loading && !profile ? <LoadingScreen message="Loading profile..." /> : null}

      {!loading && !profile && !error ? (
        <EmptyState
          title="Profile not available"
          message="We couldn't load your profile details."
          action={<Button onClick={reload}>Try again</Button>}
        />
      ) : null}

      {profile ? (
        <Paper sx={{ p: 3 }}>
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={2} sx={{ mb: 2 }}>
            <div>
              <Typography variant="h6" component="h2">
                {profile.fullName || profile.email || 'Account'}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {profile.rollNumber || profile.teacherCode || 'Account information from the current session.'}
              </Typography>
            </div>
            <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap>
              <RoleChip role={profile.role} />
              <Chip
                label={profile.enabled ? 'Enabled' : 'Disabled'}
                color={profile.enabled ? 'success' : 'default'}
                size="small"
                variant="outlined"
              />
            </Stack>
          </Stack>

          <Divider sx={{ mb: 2 }} />

          <Grid container spacing={2}>
            <Field label="Email" value={profile.email} />
            {profile.fullName ? <Field label="Full name" value={profile.fullName} /> : null}
            {isStudentProfile ? <Field label="Roll number" value={profile.rollNumber} /> : null}
            {isTeacherProfile ? <Field label="Teacher code" value={profile.teacherCode} /> : null}
            {hasLinkedProfile ? <Field label="Phone" value={profile.phone} /> : null}
            {isStudentProfile ? <Field label="Address" value={profile.address} /> : null}
            {isTeacherProfile ? <Field label="Department" value={profile.department} /> : null}
            {!hasLinkedProfile ? (
              <Field label="Linked profile" value="Admin account — no student or teacher profile" />
            ) : null}
            <Field label="Account status" value={profile.enabled ? 'Enabled' : 'Disabled'} />
            <Field label="Last login" value={formatDateTime(profile.lastLoginAt)} />
            <Field label="Created at" value={formatDateTime(profile.createdAt)} />
          </Grid>

          <Stack direction="row" justifyContent="flex-end" spacing={1} sx={{ mt: 3 }} flexWrap="wrap" useFlexGap>
            {canEditProfile && (
              <Button variant="outlined" onClick={() => setEditOpen(true)}>
                Edit contact details
              </Button>
            )}
            <Button variant="contained" onClick={() => setPasswordOpen(true)}>
              Change password
            </Button>
            <Button variant="text" onClick={reload}>
              Refresh
            </Button>
          </Stack>
        </Paper>
      ) : null}

      <ChangePasswordDialog
        open={passwordOpen}
        onClose={() => setPasswordOpen(false)}
        onSaved={handleSaved}
      />
      <EditProfileDialog
        open={editOpen}
        profile={profile}
        onClose={() => setEditOpen(false)}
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
