import { Component } from 'react';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';

export default class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, message: error?.message || 'An unexpected error occurred.' };
  }

  handleReload = () => {
    window.location.reload();
  };

  render() {
    if (this.state.hasError) {
      return (
        <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', p: 2 }}>
          <Paper sx={{ p: 4, maxWidth: 520, width: '100%' }}>
            <Typography variant="h5" component="h1">
              Something went wrong
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mt: 1.5 }}>
              {this.state.message}
            </Typography>
            <Button variant="contained" onClick={this.handleReload} sx={{ mt: 3 }}>
              Reload page
            </Button>
          </Paper>
        </Box>
      );
    }

    return this.props.children;
  }
}
