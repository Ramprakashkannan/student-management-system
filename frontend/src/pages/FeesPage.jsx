import { useEffect, useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import AddIcon from '@mui/icons-material/Add';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import Button from '@mui/material/Button';
import Grid from '@mui/material/Grid2';
import IconButton from '@mui/material/IconButton';
import MenuItem from '@mui/material/MenuItem';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Tooltip from '@mui/material/Tooltip';
import { feeApi, studentApi } from '../api/resources.js';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import DataTable from '../components/DataTable.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import FeedbackSnackbar from '../components/FeedbackSnackbar.jsx';
import FormDialog from '../components/FormDialog.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatusChip from '../components/StatusChip.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useRequest } from '../hooks/useRequest.js';
import { getApiErrorMessage } from '../utils/api.js';
import { ROLES } from '../utils/constants.js';
import { dateInputValue, integerOrNull, nullableString } from '../utils/form.js';
import { formatCurrency, formatDate } from '../utils/formatters.js';

const PAGE_SIZE = 10;
const FEE_STATUSES = ['PENDING', 'PAID', 'OVERDUE', 'WAIVED'];

const EMPTY_FORM = {
  studentId: '',
  feeType: '',
  amount: '',
  dueDate: '',
  paidDate: '',
  status: 'PENDING',
  invoiceNumber: '',
  transactionReference: '',
  remarks: ''
};

export default function FeesPage() {
  const { hasRole } = useAuth();
  const isAdmin = hasRole(ROLES.ADMIN);
  const isStudent = hasRole(ROLES.STUDENT);

  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [students, setStudents] = useState([]);

  const [dialogOpen, setDialogOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);
  const [deleteError, setDeleteError] = useState('');
  const [feedback, setFeedback] = useState({ open: false, message: '', severity: 'success' });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors }
  } = useForm({ defaultValues: EMPTY_FORM });

  const { data, error, loading, reload } = useRequest(
    () => feeApi.list({ search, page, size: PAGE_SIZE, sortBy: 'dueDate', direction: 'desc' }),
    [search, page]
  );

  useEffect(() => {
    if (!isAdmin) return undefined;
    let active = true;
    studentApi
      .list({ page: 0, size: 100, sortBy: 'fullName', direction: 'asc' })
      .then((result) => {
        if (active) setStudents(result?.content || []);
      })
      .catch(() => {
        // The fee list still works; the form simply falls back to manual ids.
      });
    return () => {
      active = false;
    };
  }, [isAdmin]);

  const studentOptions = useMemo(
    () => students.map((student) => ({
      value: student.id,
      label: `${student.rollNumber ? `${student.rollNumber} - ` : ''}${student.fullName || `Student #${student.id}`}`
    })),
    [students]
  );

  const openCreate = () => {
    setEditing(null);
    setFormError('');
    reset(EMPTY_FORM);
    setDialogOpen(true);
  };

  const openEdit = (row) => {
    setEditing(row);
    setFormError('');
    reset({
      studentId: row.studentId ?? '',
      feeType: row.feeType || '',
      amount: row.amount ?? '',
      dueDate: dateInputValue(row.dueDate),
      paidDate: dateInputValue(row.paidDate),
      status: row.status || 'PENDING',
      invoiceNumber: row.invoiceNumber || '',
      transactionReference: row.transactionReference || '',
      remarks: row.remarks || ''
    });
    setDialogOpen(true);
  };

  const onSubmit = handleSubmit(async (values) => {
    setSaving(true);
    setFormError('');
    const payload = {
      studentId: integerOrNull(values.studentId),
      feeType: String(values.feeType || '').trim(),
      amount: values.amount === '' ? null : Number(values.amount),
      dueDate: values.dueDate || null,
      paidDate: values.paidDate || null,
      status: values.status,
      invoiceNumber: String(values.invoiceNumber || '').trim(),
      transactionReference: nullableString(values.transactionReference),
      remarks: nullableString(values.remarks)
    };

    try {
      if (editing) {
        await feeApi.update(editing.id, payload);
      } else {
        await feeApi.create(payload);
      }
      setDialogOpen(false);
      setEditing(null);
      await reload({ search, page, size: PAGE_SIZE, sortBy: 'dueDate', direction: 'desc' });
      setFeedback({
        open: true,
        message: editing ? 'Fee updated.' : 'Fee invoice created.',
        severity: 'success'
      });
    } catch (requestError) {
      setFormError(getApiErrorMessage(requestError, 'Unable to save the fee invoice.'));
    } finally {
      setSaving(false);
    }
  });

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    setDeleteError('');
    try {
      await feeApi.remove(deleteTarget.id);
      setDeleteTarget(null);
      await reload({ search, page, size: PAGE_SIZE, sortBy: 'dueDate', direction: 'desc' });
      setFeedback({ open: true, message: 'Fee invoice deleted.', severity: 'success' });
    } catch (requestError) {
      setDeleteError(getApiErrorMessage(requestError, 'Unable to delete the fee invoice.'));
    } finally {
      setDeleting(false);
    }
  };

  const columns = useMemo(() => {
    const base = [
      {
        id: 'invoiceNumber',
        label: 'Invoice',
        render: (row) => row.invoiceNumber || '—'
      },
      {
        id: 'feeType',
        label: 'Fee type',
        render: (row) => row.feeType || '—'
      }
    ];

    if (isAdmin) {
      base.push({
        id: 'studentName',
        label: 'Student',
        render: (row) => row.studentName || '—'
      });
    }

    base.push(
      {
        id: 'amount',
        label: 'Amount',
        render: (row) => formatCurrency(row.amount)
      },
      {
        id: 'dueDate',
        label: 'Due date',
        render: (row) => formatDate(row.dueDate)
      },
      {
        id: 'status',
        label: 'Status',
        render: (row) => <StatusChip value={row.status} />
      },
      {
        id: 'paidDate',
        label: 'Paid on',
        render: (row) => formatDate(row.paidDate)
      }
    );

    return base;
  }, [isAdmin]);

  return (
    <>
      <PageHeader
        title="Fees"
        subtitle={
          isStudent
            ? 'Review your fee invoices and payment status.'
            : 'Track student invoices, due dates, and payments.'
        }
        actions={isAdmin ? <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>Add fee</Button> : null}
      />

      {isAdmin && (
        <Paper sx={{ p: 2, mb: 2 }}>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
            <TextField
              label="Search invoices"
              placeholder="Student, invoice, or fee type"
              value={searchInput}
              onChange={(event) => setSearchInput(event.target.value)}
              size="small"
              fullWidth
            />
            <Stack direction="row" spacing={1}>
              <Button
                variant="contained"
                onClick={() => {
                  setPage(0);
                  setSearch(searchInput.trim());
                }}
              >
                Search
              </Button>
              <Button
                variant="outlined"
                disabled={!search && !searchInput}
                onClick={() => {
                  setSearchInput('');
                  setSearch('');
                  setPage(0);
                }}
              >
                Clear
              </Button>
            </Stack>
          </Stack>
        </Paper>
      )}

      <ErrorAlert message={error} onRetry={() => reload({ search, page, size: PAGE_SIZE, sortBy: 'dueDate', direction: 'desc' })} />

      <Paper sx={{ p: 2 }}>
        <DataTable
          columns={columns}
          rows={data?.content || []}
          loading={loading}
          emptyMessage={isStudent ? 'No fee invoices found for your account.' : 'No fee invoices found.'}
          page={page}
          total={data?.totalElements || 0}
          rowsPerPage={PAGE_SIZE}
          onPageChange={(_event, nextPage) => setPage(nextPage)}
          onRowsPerPageChange={() => {}}
          actions={(row) => isAdmin ? (
            <Stack direction="row" spacing={0.5} justifyContent="flex-end">
              <Tooltip title="Edit">
                <IconButton size="small" aria-label={`Edit invoice ${row.invoiceNumber || row.id}`} onClick={() => openEdit(row)}>
                  <EditOutlinedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
              <Tooltip title="Delete">
                <IconButton
                  size="small"
                  color="error"
                  aria-label={`Delete invoice ${row.invoiceNumber || row.id}`}
                  onClick={() => {
                    setDeleteError('');
                    setDeleteTarget(row);
                  }}
                >
                  <DeleteOutlineIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            </Stack>
          ) : null}
        />
      </Paper>

      <FormDialog
        open={dialogOpen}
        title={editing ? 'Edit fee invoice' : 'Add fee invoice'}
        subtitle="Invoice numbers must be unique."
        onClose={() => setDialogOpen(false)}
        onSubmit={onSubmit}
        loading={saving}
        error={formError}
        submitLabel={editing ? 'Update' : 'Create'}
      >
        <Grid container spacing={2}>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              select
              label="Student"
              {...register('studentId', { required: 'Student is required' })}
              error={Boolean(errors.studentId)}
              helperText={errors.studentId?.message || 'Choose a student record.'}
              fullWidth
            >
              <MenuItem value="">Select a student</MenuItem>
              {studentOptions.map((option) => (
                <MenuItem key={option.value} value={String(option.value)}>{option.label}</MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Fee type"
              {...register('feeType', { required: 'Fee type is required' })}
              error={Boolean(errors.feeType)}
              helperText={errors.feeType?.message}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Amount"
              type="number"
              inputProps={{ step: '0.01', min: '0.01' }}
              {...register('amount', { required: 'Amount is required' })}
              error={Boolean(errors.amount)}
              helperText={errors.amount?.message}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              select
              label="Status"
              {...register('status', { required: 'Status is required' })}
              fullWidth
            >
              {FEE_STATUSES.map((status) => (
                <MenuItem key={status} value={status}>{status}</MenuItem>
              ))}
            </TextField>
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Due date"
              type="date"
              InputLabelProps={{ shrink: true }}
              {...register('dueDate', { required: 'Due date is required' })}
              error={Boolean(errors.dueDate)}
              helperText={errors.dueDate?.message}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Paid date"
              type="date"
              InputLabelProps={{ shrink: true }}
              {...register('paidDate')}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Invoice number"
              {...register('invoiceNumber', { required: 'Invoice number is required' })}
              error={Boolean(errors.invoiceNumber)}
              helperText={errors.invoiceNumber?.message}
              fullWidth
            />
          </Grid>
          <Grid size={{ xs: 12, md: 6 }}>
            <TextField
              label="Transaction reference"
              {...register('transactionReference')}
              fullWidth
            />
          </Grid>
          <Grid size={12}>
            <TextField
              label="Remarks"
              {...register('remarks')}
              multiline
              minRows={2}
              fullWidth
            />
          </Grid>
        </Grid>
      </FormDialog>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete fee invoice"
        message={deleteTarget ? `Delete invoice ${deleteTarget.invoiceNumber || ''}? This cannot be undone.` : ''}
        confirmLabel="Delete"
        loading={deleting}
        error={deleteError}
        onCancel={() => {
          if (!deleting) {
            setDeleteTarget(null);
            setDeleteError('');
          }
        }}
        onConfirm={confirmDelete}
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
