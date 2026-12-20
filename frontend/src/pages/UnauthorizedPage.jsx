import { useNavigate } from 'react-router-dom';
import Button from '@mui/material/Button';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import PageHeader from '../components/PageHeader.jsx';
import { ROUTES } from '../utils/routes';

export default function UnauthorizedPage() {
  const navigate = useNavigate();

  return (
    <>
      <PageHeader title="Access denied" subtitle="Your role cannot open this page." />
      <Paper sx={{ p: 4 }}>
        <Typography variant="body1">
          You are signed in, but this section is not available for your account type.
        </Typography>
        <Button variant="contained" onClick={() => navigate(ROUTES.DASHBOARD)} sx={{ mt: 3 }}>
          Back to dashboard
        </Button>
      </Paper>
    </>
  );
}
