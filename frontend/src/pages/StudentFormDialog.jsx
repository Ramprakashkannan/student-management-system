import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import Grid from '@mui/material/Grid2';
import MenuItem from '@mui/material/MenuItem';
import TextField from '@mui/material/TextField';
import FormDialog from '../components/FormDialog.jsx';
import { courseApi, studentApi } from '../api/resources.js';
import { GENDERS, STUDENT_STATUSES } from '../utils/academic.js';
import { getApiErrorMessage } from '../utils/api.js';
import { dateInputValue, integerOrNull, nullableString, requiredString } from '../utils/form.js';

const DEFAULT_VALUES = {
  rollNumber: '',
  fullName: '',
  email: '',
  dateOfBirth: '',
  gender: '',
  phone: '',
  address: '',
  admissionDate: '',
  status: 'ACTIVE',
  courseId: ''
};

function toFormValues(student) {
  if (!student) return DEFAULT_VALUES;
  return {
    rollNumber: student.rollNumber ?? '',
    fullName: student.fullName ?? '',
    email: student.email ?? '',
    dateOfBirth: dateInputValue(student.dateOfBirth),
    gender: student.gender ?? '',
    phone: student.phone ?? '',
    address: student.address ?? '',
    admissionDate: dateInputValue(student.admissionDate),
    status: student.status ?? 'ACTIVE',
    courseId: student.courseId ?? ''
  };
}

export default function StudentFormDialog({ open, existing, onClose, onSaved }) {
  const isEdit = Boolean(existing?.id);
  const [submitError, setSubmitError] = useState('');
  const [courses, setCourses] = useState([]);
  const [coursesLoading, setCoursesLoading] = useState(false);
  const [coursesError, setCoursesError] = useState('');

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

  useEffect(() => {
    if (!open) return undefined;
    let active = true;
    setCoursesLoading(true);
    setCoursesError('');

    courseApi
      .list({ page: 0, size: 100, sortBy: 'name', direction: 'asc' })
      .then((data) => {
        if (active) {
          setCourses(data?.content || []);
        }
      })
      .catch((error) => {
        if (active) {
          setCoursesError(getApiErrorMessage(error, 'Unable to load courses.'));
          setCourses([]);
        }
      })
      .finally(() => {
        if (active) {
          setCoursesLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [open]);

  const onSubmit = handleSubmit(async (values) => {
    setSubmitError('');
    const payload = {
      rollNumber: requiredString(values.rollNumber),
      fullName: requiredString(values.fullName),
      email: requiredString(values.email),
      dateOfBirth: values.dateOfBirth,
      gender: values.gender,
      phone: nullableString(values.phone),
      address: nullableString(values.address),
      admissionDate: values.admissionDate,
      status: values.status,
      courseId: integerOrNull(values.courseId)
    };

    try {
      if (isEdit) {
        await studentApi.update(existing.id, payload);
      } else {
        await studentApi.create(payload);
      }
      onSaved?.(existing?.id ? 'Student updated.' : 'Student created.');
    } catch (error) {
      setSubmitError(getApiErrorMessage(error, `Unable to ${isEdit ? 'update' : 'create'} student.`));
    }
  });

  return (
    <FormDialog
      open={open}
      title={isEdit ? 'Edit Student' : 'Add Student'}
      subtitle={isEdit ? 'Update student details and enrollment information.' : 'Create a new student record.'}
      onClose={onClose}
      onSubmit={onSubmit}
      loading={isSubmitting}
      error={submitError || coursesError}
      submitLabel={isEdit ? 'Save Changes' : 'Create Student'}
      maxWidth="md"
    >
      <Grid container spacing={2}>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Roll Number"
            fullWidth
            required
            error={Boolean(errors.rollNumber)}
            helperText={errors.rollNumber?.message}
            {...register('rollNumber', {
              required: 'Roll number is required.',
              maxLength: { value: 50, message: 'Roll number must be 50 characters or less.' }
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
              required: 'Full name is required.',
              maxLength: { value: 150, message: 'Full name must be 150 characters or less.' }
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
            {...register('phone', {
              pattern: {
                value: /^[+\d][\d\s-]{6,20}$/,
                message: 'Enter a valid phone number.'
              }
            })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Date of Birth"
            type="date"
            fullWidth
            required
            InputLabelProps={{ shrink: true }}
            error={Boolean(errors.dateOfBirth)}
            helperText={errors.dateOfBirth?.message}
            {...register('dateOfBirth', {
              required: 'Date of birth is required.'
            })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            label="Admission Date"
            type="date"
            fullWidth
            required
            InputLabelProps={{ shrink: true }}
            error={Boolean(errors.admissionDate)}
            helperText={errors.admissionDate?.message}
            {...register('admissionDate', {
              required: 'Admission date is required.'
            })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            select
            label="Gender"
            fullWidth
            required
            defaultValue={existing?.gender ?? ''}
            error={Boolean(errors.gender)}
            helperText={errors.gender?.message}
            {...register('gender', { required: 'Gender is required.' })}
          >
            <MenuItem value="">Select gender</MenuItem>
            {GENDERS.map((option) => (
              <MenuItem key={option.value} value={option.value}>
                {option.label}
              </MenuItem>
            ))}
          </TextField>
        </Grid>
        <Grid size={{ xs: 12, sm: 6 }}>
          <TextField
            select
            label="Status"
            fullWidth
            required
            defaultValue={existing?.status ?? 'ACTIVE'}
            error={Boolean(errors.status)}
            helperText={errors.status?.message}
            {...register('status', { required: 'Status is required.' })}
          >
            {STUDENT_STATUSES.map((option) => (
              <MenuItem key={option.value} value={option.value}>
                {option.label}
              </MenuItem>
            ))}
          </TextField>
        </Grid>
        <Grid size={{ xs: 12 }}>
          <TextField
            select
            label="Course"
            fullWidth
            required
            defaultValue={existing?.courseId ?? ''}
            error={Boolean(errors.courseId)}
            helperText={errors.courseId?.message || (coursesLoading ? 'Loading courses...' : '')}
            disabled={coursesLoading}
            {...register('courseId', { required: 'Course is required.' })}
          >
            <MenuItem value="">Select course</MenuItem>
            {courses.map((course) => (
              <MenuItem key={course.id} value={course.id}>
                {course.code ? `${course.code} - ${course.name}` : course.name}
              </MenuItem>
            ))}
          </TextField>
        </Grid>
        <Grid size={{ xs: 12 }}>
          <TextField
            label="Address"
            fullWidth
            multiline
            minRows={2}
            error={Boolean(errors.address)}
            helperText={errors.address?.message || 'Optional'}
            {...register('address', {
              maxLength: { value: 500, message: 'Address must be 500 characters or less.' }
            })}
          />
        </Grid>
      </Grid>
    </FormDialog>
  );
}
