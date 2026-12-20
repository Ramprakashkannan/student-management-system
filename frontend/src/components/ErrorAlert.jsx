import Alert from '@mui/material/Alert';
import Button from '@mui/material/Button';
import Stack from '@mui/material/Stack';

export default function ErrorAlert({ message, onRetry, retryLabel = 'Try again' }) {
  if (!message) {
    return null;
  }

  return (
    <Alert
      severity="error"
      action={
        onRetry ? (
          <Button color="inherit" size="small" onClick={onRetry}>
            {retryLabel}
          </Button>
        ) : null
      }
      sx={{ mb: 2 }}
    >
      <Stack direction="row" spacing={1} alignItems="center">
        <span>{message}</span>
      </Stack>
    </Alert>
  );
}
