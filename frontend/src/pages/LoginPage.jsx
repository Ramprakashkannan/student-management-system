import { useEffect, useState } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { useLocation, useNavigate } from 'react-router-dom';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Chip from '@mui/material/Chip';
import CircularProgress from '@mui/material/CircularProgress';
import Divider from '@mui/material/Divider';
import IconButton from '@mui/material/IconButton';
import InputAdornment from '@mui/material/InputAdornment';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import Typography from '@mui/material/Typography';
import SchoolRoundedIcon from '@mui/icons-material/SchoolRounded';
import VisibilityIcon from '@mui/icons-material/Visibility';
import VisibilityOffIcon from '@mui/icons-material/VisibilityOff';
import { useAuth } from '../hooks/useAuth';
import { getApiErrorMessage } from '../utils/api';
import { ROUTES } from '../utils/routes';

const DEMO_ACCOUNTS = [
  { label: 'Admin', email: 'admin@sms.local', password: 'Admin@123' },
  { label: 'Teacher', email: 'teacher@sms.local', password: 'Teacher@123' },
  { label: 'Student', email: 'student@sms.local', password: 'Student@123' }
];

const SHOW_DEMO_LOGINS =
  import.meta.env.DEV || import.meta.env.VITE_SHOW_DEMO_LOGINS === 'true';

export default function LoginPage() {
  const { login, notice, clearNotice } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [showPassword, setShowPassword] = useState(false);
  const [serverError, setServerError] = useState('');

  const {
    control,
    handleSubmit,
    setValue,
    clearErrors,
    formState: { errors, isSubmitting }
  } = useForm({
    mode: 'onTouched',
    defaultValues: { email: '', password: '' }
  });

  useEffect(() => {
    if (notice) {
      setServerError('');
    }
  }, [notice]);

  const onSubmit = async (values) => {
    setServerError('');
    clearNotice();

    try {
      await login(values.email.trim(), values.password);
      const from = location.state?.from;
      const destination = from ? `${from.pathname}${from.search || ''}` : ROUTES.DASHBOARD;
      navigate(destination, { replace: true });
    } catch (requestError) {
      setServerError(getApiErrorMessage(requestError, 'Login failed. Please check your details and try again.'));
    }
  };

  const fillDemoAccount = (account) => {
    setValue('email', account.email, { shouldDirty: true, shouldValidate: true, shouldTouch: true });
    setValue('password', account.password, { shouldDirty: true, shouldValidate: true, shouldTouch: true });
    clearErrors();
    setServerError('');
    clearNotice();
  };

  const busy = isSubmitting;

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        px: 2,
        py: 4,
        bgcolor: '#f6f8fb'
      }}
    >
      <Paper
        elevation={0}
        sx={{
          width: '100%',
          maxWidth: 460,
          p: { xs: 3, sm: 4 },
          border: '1px solid',
          borderColor: 'divider',
          borderRadius: 3,
          boxShadow: '0 8px 24px rgba(16, 24, 40, 0.06)'
        }}
      >
        <Stack spacing={2.5}>
          <Box>
            <Box
              sx={{
                width: 44,
                height: 44,
                borderRadius: 2,
                display: 'grid',
                placeItems: 'center',
                bgcolor: 'primary.main',
                color: 'common.white',
                mb: 2
              }}
            >
              <SchoolRoundedIcon fontSize="small" />
            </Box>
            <Typography variant="overline" color="primary" sx={{ letterSpacing: 1.1, fontWeight: 700 }}>
              Student Management System
            </Typography>
            <Typography variant="h4" component="h1" sx={{ mt: 0.5, mb: 1 }}>
              Sign in
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Enter your email and password to continue.
            </Typography>
          </Box>

          <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
            <Stack spacing={2}>
              <Controller
                name="email"
                control={control}
                rules={{
                  required: 'Email is required.',
                  pattern: {
                    value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                    message: 'Enter a valid email address.'
                  }
                }}
                render={({ field }) => (
                  <TextField
                    {...field}
                    label="Email"
                    type="email"
                    autoComplete="email"
                    autoFocus
                    fullWidth
                    disabled={busy}
                    error={Boolean(errors.email)}
                    helperText={errors.email?.message || ' '}
                  />
                )}
              />

              <Controller
                name="password"
                control={control}
                rules={{ required: 'Password is required.' }}
                render={({ field }) => (
                  <TextField
                    {...field}
                    label="Password"
                    type={showPassword ? 'text' : 'password'}
                    autoComplete="current-password"
                    fullWidth
                    disabled={busy}
                    error={Boolean(errors.password)}
                    helperText={errors.password?.message || ' '}
                    slotProps={{
                      input: {
                        endAdornment: (
                          <InputAdornment position="end">
                            <IconButton
                              aria-label={showPassword ? 'Hide password' : 'Show password'}
                              edge="end"
                              disabled={busy}
                              onClick={() => setShowPassword((current) => !current)}
                            >
                              {showPassword ? <VisibilityOffIcon /> : <VisibilityIcon />}
                            </IconButton>
                          </InputAdornment>
                        )
                      }
                    }}
                  />
                )}
              />

              {notice && <Alert severity="info">{notice}</Alert>}
              {serverError && <Alert severity="error">{serverError}</Alert>}

              <Button
                type="submit"
                variant="contained"
                size="large"
                fullWidth
                disabled={busy}
                startIcon={busy ? <CircularProgress size={18} color="inherit" /> : null}
                sx={{ py: 1.2, mt: 0.5 }}
              >
                {busy ? 'Signing in...' : 'Sign in'}
              </Button>
            </Stack>
          </Box>

          {SHOW_DEMO_LOGINS ? (
            <>
              <Divider />

              <Box>
                <Typography variant="body2" color="text.secondary" sx={{ mb: 1.25 }}>
                  Quick fill (local development only)
                </Typography>
                <Stack direction="row" spacing={1} useFlexGap flexWrap="wrap">
                  {DEMO_ACCOUNTS.map((account) => (
                    <Chip
                      key={account.label}
                      label={account.label}
                      size="small"
                      onClick={() => fillDemoAccount(account)}
                      disabled={busy}
                      clickable={!busy}
                      sx={{ borderRadius: 1.5 }}
                    />
                  ))}
                </Stack>
              </Box>
            </>
          ) : null}
        </Stack>
      </Paper>
    </Box>
  );
}
