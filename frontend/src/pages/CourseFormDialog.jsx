import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import MenuItem from '@mui/material/MenuItem';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import FormDialog from '../components/FormDialog.jsx';
import { ACADEMIC_STATUSES } from '../utils/academic.js';
import { integerOrNull, nullableString, requiredString } from '../utils/form.js';

const DEFAULT_VALUES = {
  code: '',
  name: '',
  description: '',
  durationYears: 1,
  status: 'ACTIVE'
};

function toFormValues(course) {
  if (!course) {
    return DEFAULT_VALUES;
  }

  return {
    code: course.code ?? '',
    name: course.name ?? '',
    description: course.description ?? '',
    durationYears: course.durationYears ?? 1,
    status: course.status ?? 'ACTIVE'
  };
}

export default function CourseFormDialog({
  open,
  course,
  loading = false,
  error = '',
  onClose,
  onSubmit
}) {
  const isEdit = Boolean(course?.id);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors }
  } = useForm({
    defaultValues: DEFAULT_VALUES
  });

  useEffect(() => {
    if (open) {
      reset(toFormValues(course));
    }
  }, [open, course, reset]);

  const submitHandler = handleSubmit((values) => {
    onSubmit({
      code: requiredString(values.code),
      name: requiredString(values.name),
      description: nullableString(values.description),
      durationYears: integerOrNull(values.durationYears),
      status: values.status
    });
  });

  return (
    <FormDialog
      open={open}
      title={isEdit ? 'Edit course' : 'Add course'}
      subtitle={isEdit ? 'Update course details and status.' : 'Create a new course for the catalog.'}
      onClose={onClose}
      onSubmit={submitHandler}
      loading={loading}
      error={error}
      submitLabel={isEdit ? 'Save changes' : 'Create course'}
      maxWidth="sm"
    >
      <Stack spacing={2} sx={{ mt: 1 }}>
        <TextField
          label="Code"
          required
          fullWidth
          inputProps={{ maxLength: 20 }}
          error={Boolean(errors.code)}
          helperText={errors.code?.message || 'Unique course code (max 20 characters).'}
          {...register('code', {
            required: 'Code is required.',
            maxLength: { value: 20, message: 'Code must be 20 characters or less.' },
            setValueAs: requiredString
          })}
        />
        <TextField
          label="Name"
          required
          fullWidth
          inputProps={{ maxLength: 150 }}
          error={Boolean(errors.name)}
          helperText={errors.name?.message || ''}
          {...register('name', {
            required: 'Name is required.',
            maxLength: { value: 150, message: 'Name must be 150 characters or less.' },
            setValueAs: requiredString
          })}
        />
        <TextField
          label="Description"
          fullWidth
          multiline
          minRows={3}
          inputProps={{ maxLength: 500 }}
          error={Boolean(errors.description)}
          helperText={errors.description?.message || 'Optional (max 500 characters).'}
          {...register('description', {
            maxLength: { value: 500, message: 'Description must be 500 characters or less.' }
          })}
        />
        <TextField
          label="Duration (years)"
          type="number"
          required
          fullWidth
          inputProps={{ min: 1, max: 6, step: 1 }}
          error={Boolean(errors.durationYears)}
          helperText={errors.durationYears?.message || 'Must be between 1 and 6 years.'}
          {...register('durationYears', {
            required: 'Duration is required.',
            valueAsNumber: true,
            min: { value: 1, message: 'Duration must be at least 1 year.' },
            max: { value: 6, message: 'Duration must be at most 6 years.' },
            validate: (value) =>
              Number.isInteger(value) || 'Duration must be a whole number.'
          })}
        />
        <TextField
          label="Status"
          select
          required
          fullWidth
          defaultValue="ACTIVE"
          error={Boolean(errors.status)}
          helperText={errors.status?.message || ''}
          {...register('status', { required: 'Status is required.' })}
        >
          {ACADEMIC_STATUSES.map((option) => (
            <MenuItem key={option.value} value={option.value}>
              {option.label}
            </MenuItem>
          ))}
        </TextField>
      </Stack>
    </FormDialog>
  );
}
