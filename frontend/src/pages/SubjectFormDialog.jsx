import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import MenuItem from '@mui/material/MenuItem';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import FormDialog from '../components/FormDialog.jsx';
import { useRequest } from '../hooks/useRequest.js';
import { courseApi } from '../api/resources.js';
import { ACADEMIC_STATUSES, SEMESTERS } from '../utils/academic.js';
import { integerOrNull, nullableString, requiredString } from '../utils/form.js';

const DEFAULT_VALUES = {
  code: '',
  name: '',
  description: '',
  courseId: '',
  semester: 1,
  credits: 3,
  status: 'ACTIVE'
};

function toFormValues(subject) {
  if (!subject) {
    return DEFAULT_VALUES;
  }

  return {
    code: subject.code ?? '',
    name: subject.name ?? '',
    description: subject.description ?? '',
    courseId: subject.courseId ?? '',
    semester: subject.semester ?? 1,
    credits: subject.credits ?? 3,
    status: subject.status ?? 'ACTIVE'
  };
}

export default function SubjectFormDialog({
  open,
  subject,
  loading = false,
  error = '',
  onClose,
  onSubmit
}) {
  const isEdit = Boolean(subject?.id);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors }
  } = useForm({
    defaultValues: DEFAULT_VALUES
  });

  const {
    data: courseOptionsData,
    loading: courseOptionsLoading,
    error: courseOptionsError,
    reload: reloadCourses
  } = useRequest(
    () => courseApi.list({ page: 0, size: 100, sortBy: 'name', direction: 'asc' }),
    [],
    { immediate: false }
  );

  useEffect(() => {
    if (open) {
      reset(toFormValues(subject));
      reloadCourses().catch(() => {
        // error is surfaced via courseOptionsError state
      });
    }
  }, [open, subject, reset, reloadCourses]);

  const courses = courseOptionsData?.content || [];

  const submitHandler = handleSubmit((values) => {
    onSubmit({
      code: requiredString(values.code),
      name: requiredString(values.name),
      description: nullableString(values.description),
      courseId: integerOrNull(values.courseId),
      semester: integerOrNull(values.semester),
      credits: integerOrNull(values.credits),
      status: values.status
    });
  });

  const combinedError = error || (courseOptionsError ? `Could not load courses: ${courseOptionsError}` : '');

  return (
    <FormDialog
      open={open}
      title={isEdit ? 'Edit subject' : 'Add subject'}
      subtitle={isEdit ? 'Update subject details.' : 'Create a new subject under a course.'}
      onClose={onClose}
      onSubmit={submitHandler}
      loading={loading}
      error={combinedError}
      submitLabel={isEdit ? 'Save changes' : 'Create subject'}
      maxWidth="sm"
    >
      <Stack spacing={2} sx={{ mt: 1 }}>
        <TextField
          label="Code"
          required
          fullWidth
          inputProps={{ maxLength: 20 }}
          error={Boolean(errors.code)}
          helperText={errors.code?.message || 'Unique subject code.'}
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
          minRows={2}
          inputProps={{ maxLength: 500 }}
          error={Boolean(errors.description)}
          helperText={errors.description?.message || 'Optional (max 500 characters).'}
          {...register('description', {
            maxLength: { value: 500, message: 'Description must be 500 characters or less.' }
          })}
        />
        <TextField
          label="Course"
          select
          required
          fullWidth
          defaultValue=""
          error={Boolean(errors.courseId)}
          helperText={
            errors.courseId?.message ||
            (courseOptionsLoading ? 'Loading courses...' : 'Select the course this subject belongs to.')
          }
          disabled={courseOptionsLoading}
          {...register('courseId', {
            required: 'Course is required.',
            validate: (value) => (value === '' ? 'Course is required.' : true)
          })}
        >
          <MenuItem value="" disabled>
            {courseOptionsLoading ? 'Loading...' : 'Select a course'}
          </MenuItem>
          {courses.map((course) => (
            <MenuItem key={course.id} value={course.id}>
              {course.code ? `${course.code} — ${course.name}` : course.name}
            </MenuItem>
          ))}
        </TextField>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField
            label="Semester"
            select
            required
            fullWidth
            defaultValue={1}
            error={Boolean(errors.semester)}
            helperText={errors.semester?.message || ''}
            {...register('semester', {
              required: 'Semester is required.',
              valueAsNumber: true,
              min: { value: 1, message: 'Semester must be between 1 and 12.' },
              max: { value: 12, message: 'Semester must be between 1 and 12.' }
            })}
          >
            {SEMESTERS.map((option) => (
              <MenuItem key={option.value} value={option.value}>
                {option.label}
              </MenuItem>
            ))}
          </TextField>
          <TextField
            label="Credits"
            type="number"
            required
            fullWidth
            inputProps={{ min: 1, max: 10, step: 1 }}
            error={Boolean(errors.credits)}
            helperText={errors.credits?.message || '1 to 10 credits.'}
            {...register('credits', {
              required: 'Credits are required.',
              valueAsNumber: true,
              min: { value: 1, message: 'Credits must be at least 1.' },
              max: { value: 10, message: 'Credits must be at most 10.' },
              validate: (value) => Number.isInteger(value) || 'Credits must be a whole number.'
            })}
          />
        </Stack>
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
