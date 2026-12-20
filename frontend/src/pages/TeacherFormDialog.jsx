import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import Grid from '@mui/material/Grid2';
import MenuItem from '@mui/material/MenuItem';
import TextField from '@mui/material/TextField';
import FormDialog from '../components/FormDialog.jsx';
import { teacherApi } from '../api/resources.js';
import { EMPLOYMENT_STATUSES } from '../utils/academic.js';
import { getApiErrorMessage } from '../utils/api.js';
import { dateInputValue, nullableString, requiredString } from '../utils/form.js';

const DEFAULT_VALUES = {
  teacherCode: '',
  fullName: '',
  email: '',
  phone: '',
  department: '',
  employmentStatus: 'ACTIVE',
  hireDate: ''
};

function toFormValues(teacher) {
  if (!teacher) return DEFAULT_VALUES;
  return {
    teacherCode: teacher.teacherCode ?? '',
    fullName: teacher.fullName ?? '',
    email: teacher.email ?? '',
    phone: teacher.phone ?? '',
    department: teacher.department ?? '',
    employmentStatus: teacher.employmentStatus ?? 'ACTIVE',
    hireDate: dateInputValue(teacher.hireDate)
  };
}

export default function TeacherFormDialog({ open, existing, onClose, onSaved }) {
  const isEdit = Boolean(existing?.id);
  const [submitError, setSubmitError] = useState('');

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting }
  } = useForm({
    defaultValues: DEFAULT_VALUES
  });

  useEffect(() => {
    if (open) {
      reset(toFormValues(existing));
      setSubmitError('');
    }
  }, [open, existing, reset]);

  const onSubmit = handleSubmit(async (values) => {
    setSubmitError('');
    const payload = {
      teacherCode: requiredString(values.teacherCode),
      fullName: requiredString(values.fullName),
      email: requiredString(values.email),
      phone: nullableString(values.phone),
      department: nullableString(values.department),
      employmentStatus: values.employmentStatus,
      hireDate: values.hireDate || null
    };

    try {
      if (isEdit) {
        await teacherApi.update(existing.id, payload);
      } else {
        await teacherApi.create(payload);
      }
      onSaved?.(existing?.id ? 'Teacher updated.' : 'Teacher created.');
    } catch (error) {
      setSubmitError(getApiErrorMessage(error, `Unable to ${isEdit ? 'update' : 'create'} teacher.`));
    }
  });

  return (
    <FormDialog
      open={open}
      title={isEdit ? 'Edit Teacher' : 'Add Teacher'}
      subtitle={isEdit ? 'Update teacher details and employment information.' : 'Create a new teacher record.'}
      onClose={onClose}
      onSubmit={onSubmit}
      loading={isSubmitting}
      error={submitError}
      submitLabel={isEdit ? 'Save Changes' : 'Create Teacher'}
      maxWidth="md"
    >
      <Grid container spacing={2}>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Teacher Code"
            fullWidth
            required
            error={Boolean(errors.teacherCode)}
            helperText={errors.teacherCode?.message}
            {...register('teacherCode', {
              required: 'Teacher code is required.'
            })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Full Name"
            fullWidth
            required
            error={Boolean(errors.fullName)}
            helperText={errors.fullName?.message}
            {...register('fullName', {
              required: 'Full name is required.'
            })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Email"
            type="email"
            fullWidth
            required
            error={Boolean(errors.email)}
            helperText={errors.email?.message}
            {...register('email', {
              required: 'Email is required.',
              pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Enter a valid email address.' }
            })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Phone"
            fullWidth
            error={Boolean(errors.phone)}
            helperText={errors.phone?.message || 'Optional'}
            {...register('phone')}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Department"
            fullWidth
            error={Boolean(errors.department)}
            helperText={errors.department?.message || 'Optional'}
            {...register('department')}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            select
            label="Employment Status"
            fullWidth
            required
            defaultValue={existing?.employmentStatus ?? 'ACTIVE'}
            error={Boolean(errors.employmentStatus)}
            helperText={errors.employmentStatus?.message}
            {...register('employmentStatus', { required: 'Employment status is required.' })}
          >
            {EMPLOYMENT_STATUSES.map((option) => (
              <MenuItem key={option.value} value={option.value}>
                {option.label}
              </MenuItem>
            ))}
          </TextField>
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Hire Date"
            type="date"
            fullWidth
            InputLabelProps={{ shrink: true }}
            error={Boolean(errors.hireDate)}
            helperText={errors.hireDate?.message || 'Optional'}
            {...register('hireDate')}
          />
        </Grid>
      </Grid>
    </FormDialog>
  );
}
