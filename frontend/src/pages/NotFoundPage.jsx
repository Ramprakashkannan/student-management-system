import { useNavigate } from 'react-router-dom';
import Button from '@mui/material/Button';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import { useAuth } from '../hooks/useAuth';
import { ROUTES } from '../utils/routes';

export default function NotFoundPage() {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();

  return (
    <Paper sx={{ p: 4, maxWidth: 520, mx: 'auto', mt: 8 }}>
      <Typography variant="h4" component="h1">
        404
      </Typography>
      <Typography variant="body1" color="text.secondary" sx={{ mt: 1 }}>
        That page does not exist.
      </Typography>
      <Button
        variant="contained"
        onClick={() => navigate(isAuthenticated ? ROUTES.DASHBOARD : ROUTES.LOGIN)}
        sx={{ mt: 3 }}
      >
        Go to a safe page
      </Button>
    </Paper>
  );
}
