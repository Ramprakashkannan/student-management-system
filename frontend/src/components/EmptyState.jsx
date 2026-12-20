import InboxOutlinedIcon from '@mui/icons-material/InboxOutlined';
import Box from '@mui/material/Box';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';

export default function EmptyState({
  title = 'Nothing here yet',
  message = 'No records were found.',
  action
}) {
  return (
    <Paper sx={{ p: 5, textAlign: 'center' }}>
      <InboxOutlinedIcon color="disabled" sx={{ fontSize: 48 }} />
      <Typography variant="h6" component="h2" sx={{ mt: 1 }}>
        {title}
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mt: 1, mb: action ? 2 : 0 }}>
        {message}
      </Typography>
      {action}
    </Paper>
  );
}
