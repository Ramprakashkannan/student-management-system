import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import Alert from '@mui/material/Alert';
import Checkbox from '@mui/material/Checkbox';
import FormControlLabel from '@mui/material/FormControlLabel';
import Grid from '@mui/material/Grid2';
import MenuItem from '@mui/material/MenuItem';
import TextField from '@mui/material/TextField';
import FormDialog from '../components/FormDialog.jsx';
import { studentApi, teacherApi } from '../api/resources.js';
import { getApiErrorMessage } from '../utils/api.js';
import { ROLES } from '../utils/constants.js';

const DEFAULT_VALUES = {
  role: ROLES.ADMIN,
  profileId: '',
  email: '',
  password: '',
  confirmPassword: '',
  enabled: true
};

const ROLE_OPTIONS = [
  { value: ROLES.ADMIN, label: 'Admin - full access' },
  { value: ROLES.TEACHER, label: 'Teacher - attendance and marks' },
  { value: ROLES.STUDENT, label: 'Student - own records only' }
];

export default function UserFormDialog({ open, onClose, onSaved }) {
  const [profiles, setProfiles] = useState({ STUDENT: [], TEACHER: [] });
  const [loadError, setLoadError] = useState('');
  const [loadingProfiles, setLoadingProfiles] = useState(false);
  const [submitError, setSubmitError] = useState('');

  const {
    register,
    handleSubmit,
    watch,
    reset,
    setValue,
    formState: { errors, isSubmitting }
  } = useForm({ defaultValues: DEFAULT_VALUES });

  const role = watch('role');
  const profileId = watch('profileId');

  useEffect(() => {
    if (!open) return;

    let active = true;
    setLoadError('');
    setLoadingProfiles(true);

    Promise.all([
      studentApi.list({ page: 0, size: 1000, sortBy: 'fullName', direction: 'asc' }),
      teacherApi.list({ page: 0, size: 1000, sortBy: 'fullName', direction: 'asc' })
    ])
      .then(([students, teachers]) => {
        if (!active) return;
        setProfiles({
          STUDENT: (students?.content || []).filter((item) => !item.userId),
          TEACHER: (teachers?.content || []).filter((item) => !item.userId)
        });
      })
      .catch((error) => {
        if (active) {
          setLoadError(getApiErrorMessage(error, 'Unable to load profiles.'));
        }
      })
      .finally(() => {
        if (active) setLoadingProfiles(false);
      });

    return () => {
      active = false;
    };
  }, [open]);

  useEffect(() => {
    if (open) {
      reset(DEFAULT_VALUES);
      setSubmitError('');
    }
  }, [open, reset]);

  const handleRoleChange = (event) => {
    const nextRole = event.target.value;
    setValue('role', nextRole);
    setValue('profileId', '');
    setValue('email', '');
  };

  const handleProfileChange = (event) => {
    const id = event.target.value;
    setValue('profileId', id);
    const selected = profiles[role]?.find((item) => String(item.id) === String(id));
    if (selected?.email) {
      setValue('email', selected.email);
    }
  };

  const onSubmit = handleSubmit(async (values) => {
    setSubmitError('');

    const payload = {
      email: String(values.email || '').trim().toLowerCase(),
      password: values.password,
      role: values.role,
      enabled: Boolean(values.enabled)
    };

    if (values.role === ROLES.STUDENT) {
      payload.studentId = Number(values.profileId);
    } else if (values.role === ROLES.TEACHER) {
      payload.teacherId = Number(values.profileId);
    }

    try {
      await userApi.create(payload);
      onSaved?.('Account created.');
    } catch (error) {
      setSubmitError(getApiErrorMessage(error, 'Unable to create account.'));
    }
  });

  const needsProfile = role === ROLES.STUDENT || role === ROLES.TEACHER;
  const options = needsProfile ? profiles[role] || [] : [];

  return (
    <FormDialog
      open={open}
      title="Create login account"
      subtitle="Give a student or teacher a password so they can sign in."
      onClose={onClose}
      onSubmit={onSubmit}
      loading={isSubmitting || loadingProfiles}
      error={submitError}
      submitLabel="Create Account"
      maxWidth="sm"
    >
      {loadError && <Alert severity="error" sx={{ mb: 2 }}>{loadError}</Alert>}

      <Grid container spacing={2}>
        <Grid size={{ xs: 12 }}>
          <TextField
            select
            label="Role"
            fullWidth
            required
            {...register('role', { required: 'Role is required.' })}
            onChange={handleRoleChange}
            value={role}
            error={Boolean(errors.role)}
            helperText={errors.role?.message || 'Choose what this person can access.'}
          >
            {ROLE_OPTIONS.map((option) => (
              <MenuItem key={option.value} value={option.value}>
                {option.label}
              </MenuItem>
            ))}
          </TextField>
        </Grid>

        {needsProfile && (
          <Grid size={{ xs: 12 }}>
            <TextField
              select
              label={`Select ${role === ROLES.STUDENT ? 'student' : 'teacher'} profile`}
              fullWidth
              required
              {...register('profileId', {
                validate: (value) => (needsProfile && !value ? 'Select a profile.' : true)
              })}
              onChange={handleProfileChange}
              value={profileId}
              error={Boolean(errors.profileId)}
              helperText={
                errors.profileId?.message ||
                (options.length === 0
                  ? 'No free profiles. Create the person in Students or Teachers first.'
                  : 'Only people without an account are shown.')
              }
            >
              {options.map((item) => (
                <MenuItem key={item.id} value={item.id}>
                  {item.rollNumber || item.teacherCode
                    ? `${item.rollNumber || item.teacherCode} - `
                    : ''}
                  {item.fullName || `Profile #${item.id}`}
                </MenuItem>
              ))}
            </TextField>
          </Grid>
        )}

        <Grid size={{ xs: 12 }}>
          <TextField
            label="Login email"
            type="email"
            fullWidth
            required
            autoComplete="off"
            {...register('email', {
              required: 'Login email is required.',
              pattern: {
                value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                message: 'Enter a valid email address.'
              }
            })}
            error={Boolean(errors.email)}
            helperText={errors.email?.message || 'This is what they type on the login page.'}
          />
        </Grid>

        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Temporary password"
            type="password"
            fullWidth
            required
            autoComplete="new-password"
            {...register('password', {
              required: 'Password is required.',
              minLength: { value: 8, message: 'Use at least 8 characters.' },
              maxLength: { value: 72, message: 'Use at most 72 characters.' }
            })}
            error={Boolean(errors.password)}
            helperText={errors.password?.message || 'At least 8 characters.'}
          />
        </Grid>

        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Confirm password"
            type="password"
            fullWidth
            required
            autoComplete="new-password"
            {...register('confirmPassword', {
              required: 'Confirm the password.',
              validate: (value, formValues) => value === formValues.password || 'Passwords do not match.'
            })}
            error={Boolean(errors.confirmPassword)}
            helperText={errors.confirmPassword?.message}
          />
        </Grid>

        <Grid size={{ xs: 12 }}>
          <FormControlLabel
            control={<Checkbox defaultChecked {...register('enabled')} />}
            label="Account enabled (can sign in)"
          />
        </Grid>
      </Grid>
    </FormDialog>
  );
}
