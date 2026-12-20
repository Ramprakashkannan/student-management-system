import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import Grid from '@mui/material/Grid2';
import TextField from '@mui/material/TextField';
import { profileApi } from '../api/resources.js';
import FormDialog from '../components/FormDialog.jsx';
import { getApiErrorMessage } from '../utils/api.js';
import { ROLES } from '../utils/constants.js';

export default function EditProfileDialog({ open, profile, onClose, onSaved }) {
  const [submitError, setSubmitError] = useState('');
  const isTeacher = profile?.role === ROLES.TEACHER;
  const canEdit = profile?.studentId || profile?.teacherId;

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting }
  } = useForm({
    defaultValues: { phone: '', address: '', department: '' }
  });

  useEffect(() => {
    if (open) {
      reset({
        phone: profile?.phone || '',
        address: profile?.address || '',
        department: profile?.department || ''
      });
      setSubmitError('');
    }
  }, [open, profile, reset]);

  const onSubmit = handleSubmit(async (values) => {
    setSubmitError('');
    const payload = isTeacher
      ? { phone: values.phone || null, department: values.department || null }
      : { phone: values.phone || null, address: values.address || null };

    try {
      await profileApi.update(payload);
      onSaved?.('Profile updated.');
    } catch (error) {
      setSubmitError(getApiErrorMessage(error, 'Unable to update profile.'));
    }
  });

  return (
    <FormDialog
      open={open}
      title="Edit profile"
      subtitle={
        canEdit
          ? 'Only contact details can be changed here. Ask an admin for academic changes.'
          : 'Admins have no linked student or teacher profile to edit.'
      }
      onClose={onClose}
      onSubmit={onSubmit}
      loading={isSubmitting}
      error={submitError}
      submitLabel="Save Changes"
      maxWidth="sm"
    >
      <Grid container spacing={2}>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="Phone"
            fullWidth
            {...register('phone', {
              maxLength: { value: 30, message: 'Use at most 30 characters.' }
            })}
            error={Boolean(errors.phone)}
            helperText={errors.phone?.message}
          />
        </Grid>
        {isTeacher ? (
          <Grid size={{ xs: 12 }}>
            <TextField
              label="Department"
              fullWidth
              {...register('department', {
                maxLength: { value: 150, message: 'Use at most 150 characters.' }
              })}
              error={Boolean(errors.department)}
              helperText={errors.department?.message}
            />
          </Grid>
        ) : (
          <Grid size={{ xs: 12 }}>
            <TextField
              label="Address"
              multiline
              minRows={3}
              fullWidth
              {...register('address', {
                maxLength: { value: 500, message: 'Use at most 500 characters.' }
              })}
              error={Boolean(errors.address)}
              helperText={errors.address?.message}
            />
          </Grid>
        )}
      </Grid>
    </FormDialog>
  );
}
