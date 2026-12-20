import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import Grid from '@mui/material/Grid2';
import TextField from '@mui/material/TextField';
import { userApi } from '../api/resources.js';
import FormDialog from '../components/FormDialog.jsx';
import { getApiErrorMessage } from '../utils/api.js';

export default function ResetPasswordDialog({ open, account, onClose, onSaved }) {
  const [submitError, setSubmitError] = useState('');

  const {
    register,
    handleSubmit,
    reset,
    watch,
    formState: { errors, isSubmitting }
  } = useForm({
    defaultValues: { password: '', confirmPassword: '' }
  });

  const password = watch('password');

  useEffect(() => {
    if (open) {
      reset({ password: '', confirmPassword: '' });
      setSubmitError('');
    }
  }, [open, reset]);

  const onSubmit = handleSubmit(async (values) => {
    setSubmitError('');
    try {
      await userApi.resetPassword(account.id, values.password);
      onSaved?.('Temporary password set. Give it to the user privately.');
    } catch (error) {
      setSubmitError(getApiErrorMessage(error, 'Unable to reset password.'));
    }
  });

  return (
    <FormDialog
      open={open}
      title="Reset password"
      subtitle={account ? `Set a new temporary password for ${account.email}.` : ''}
      onClose={onClose}
      onSubmit={onSubmit}
      loading={isSubmitting}
      error={submitError}
      submitLabel="Reset Password"
      maxWidth="sm"
    >
      <Grid container spacing={2}>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="Temporary password"
            type="password"
            fullWidth
            required
            autoComplete="new-password"
            {...register('password', {
              required: 'Enter a temporary password.',
              minLength: { value: 8, message: 'Use at least 8 characters.' },
              maxLength: { value: 72, message: 'Use at most 72 characters.' }
            })}
            error={Boolean(errors.password)}
            helperText={errors.password?.message || 'At least 8 characters.'}
          />
        </Grid>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="Confirm password"
            type="password"
            fullWidth
            required
            autoComplete="new-password"
            {...register('confirmPassword', {
              required: 'Confirm the password.',
              validate: (value) => value === password || 'Passwords do not match.'
            })}
            error={Boolean(errors.confirmPassword)}
            helperText={errors.confirmPassword?.message}
          />
        </Grid>
      </Grid>
    </FormDialog>
  );
}
