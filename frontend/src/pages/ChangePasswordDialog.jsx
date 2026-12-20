import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import Grid from '@mui/material/Grid2';
import TextField from '@mui/material/TextField';
import { authApi } from '../api/authApi.js';
import FormDialog from '../components/FormDialog.jsx';
import { getApiErrorMessage } from '../utils/api.js';

export default function ChangePasswordDialog({ open, onClose, onSaved }) {
  const [submitError, setSubmitError] = useState('');

  const {
    register,
    handleSubmit,
    reset,
    watch,
    formState: { errors, isSubmitting }
  } = useForm({
    defaultValues: { currentPassword: '', newPassword: '', confirmPassword: '' }
  });

  const newPassword = watch('newPassword');

  useEffect(() => {
    if (open) {
      reset({ currentPassword: '', newPassword: '', confirmPassword: '' });
      setSubmitError('');
    }
  }, [open, reset]);

  const onSubmit = handleSubmit(async (values) => {
    setSubmitError('');
    try {
      await authApi.changePassword({
        currentPassword: values.currentPassword,
        newPassword: values.newPassword
      });
      onSaved?.('Password changed. Please sign in again with your new password.');
    } catch (error) {
      setSubmitError(getApiErrorMessage(error, 'Unable to change password.'));
    }
  });

  return (
    <FormDialog
      open={open}
      title="Change password"
      subtitle="Use at least 8 characters. Your new password takes effect immediately."
      onClose={onClose}
      onSubmit={onSubmit}
      loading={isSubmitting}
      error={submitError}
      submitLabel="Change Password"
      maxWidth="sm"
    >
      <Grid container spacing={2}>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="Current password"
            type="password"
            fullWidth
            required
            autoComplete="current-password"
            {...register('currentPassword', { required: 'Enter your current password.' })}
            error={Boolean(errors.currentPassword)}
            helperText={errors.currentPassword?.message}
          />
        </Grid>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="New password"
            type="password"
            fullWidth
            required
            autoComplete="new-password"
            {...register('newPassword', {
              required: 'Enter a new password.',
              minLength: { value: 8, message: 'Use at least 8 characters.' },
              maxLength: { value: 72, message: 'Use at most 72 characters.' },
              validate: (value, formValues) =>
                value !== formValues.currentPassword || 'New password must differ from the current one.'
            })}
            error={Boolean(errors.newPassword)}
            helperText={errors.newPassword?.message || 'At least 8 characters.'}
          />
        </Grid>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="Confirm new password"
            type="password"
            fullWidth
            required
            autoComplete="new-password"
            {...register('confirmPassword', {
              required: 'Confirm the new password.',
              validate: (value) => value === newPassword || 'Passwords do not match.'
            })}
            error={Boolean(errors.confirmPassword)}
            helperText={errors.confirmPassword?.message}
          />
        </Grid>
      </Grid>
    </FormDialog>
  );
}
