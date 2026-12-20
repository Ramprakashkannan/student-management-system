import { useMemo } from 'react';
import AssessmentOutlinedIcon from '@mui/icons-material/AssessmentOutlined';
import CampaignOutlinedIcon from '@mui/icons-material/CampaignOutlined';
import ChecklistOutlinedIcon from '@mui/icons-material/ChecklistOutlined';
import GroupsOutlinedIcon from '@mui/icons-material/GroupsOutlined';
import LibraryBooksOutlinedIcon from '@mui/icons-material/LibraryBooksOutlined';
import MenuBookOutlinedIcon from '@mui/icons-material/MenuBookOutlined';
import PaymentsOutlinedIcon from '@mui/icons-material/PaymentsOutlined';
import PersonOutlineOutlinedIcon from '@mui/icons-material/PersonOutlineOutlined';
import SchoolOutlinedIcon from '@mui/icons-material/SchoolOutlined';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import Grid from '@mui/material/Grid2';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from 'recharts';
import { dashboardApi } from '../api/resources';
import EmptyState from '../components/EmptyState.jsx';
import ErrorAlert from '../components/ErrorAlert.jsx';
import LoadingScreen from '../components/LoadingScreen.jsx';
import PageHeader from '../components/PageHeader.jsx';
import RoleChip from '../components/RoleChip.jsx';
import StatCard from '../components/StatCard.jsx';
import { useAuth } from '../hooks/useAuth';
import { useRequest } from '../hooks/useRequest';
import { ROLES } from '../utils/constants';
import { formatNumber } from '../utils/formatters';

const CHART_COLORS = ['#1565c0', '#00897b', '#ef6c00', '#7b1fa2', '#2e7d32', '#c62828'];

function toNumber(value) {
  const numeric = Number(value);
  return Number.isFinite(numeric) ? numeric : 0;
}

function roleSubtitle(role) {
  if (role === ROLES.ADMIN) {
    return 'System-wide academic overview';
  }
  if (role === ROLES.TEACHER) {
    return 'Overview of your assigned classes and records';
  }
  if (role === ROLES.STUDENT) {
    return 'Overview of your academic progress';
  }
  return 'Your academic workspace';
}

function buildCards(stats, role) {
  if (role === ROLES.ADMIN) {
    return [
      { label: 'Users', value: stats.totalUsers, icon: <GroupsOutlinedIcon />, caption: 'All registered accounts' },
      { label: 'Students', value: stats.totalStudents, icon: <SchoolOutlinedIcon />, caption: 'Active student records' },
      { label: 'Teachers', value: stats.totalTeachers, icon: <PersonOutlineOutlinedIcon />, caption: 'Teaching staff' },
      { label: 'Courses', value: stats.totalCourses, icon: <MenuBookOutlinedIcon />, caption: 'Available courses' },
      { label: 'Subjects', value: stats.totalSubjects, icon: <LibraryBooksOutlinedIcon />, caption: 'Subject catalog' },
      { label: 'Published announcements', value: stats.publishedAnnouncements, icon: <CampaignOutlinedIcon />, caption: 'Visible to users' },
      { label: 'Pending fees', value: formatNumber(stats.pendingFees), icon: <PaymentsOutlinedIcon />, caption: 'Outstanding amount', color: 'warning.main' }
    ];
  }

  if (role === ROLES.TEACHER) {
    return [
      { label: 'Assigned subjects', value: stats.assignedSubjects, icon: <LibraryBooksOutlinedIcon />, caption: 'Subjects you teach' },
      { label: 'Assigned students', value: stats.assignedStudents, icon: <GroupsOutlinedIcon />, caption: 'Students in your subjects' },
      { label: 'Marks recorded', value: stats.marksRecorded, icon: <AssessmentOutlinedIcon />, caption: 'Marks you have entered' },
      { label: 'Attendance rate', value: `${formatNumber(stats.attendancePercentage)}%`, icon: <ChecklistOutlinedIcon />, caption: 'Across your attendance records', color: 'success.main' }
    ];
  }

  return [
    { label: 'Enrolled subjects', value: stats.enrolledSubjects, icon: <LibraryBooksOutlinedIcon />, caption: 'Current subject enrollments' },
    { label: 'Marks recorded', value: stats.marksRecorded, icon: <AssessmentOutlinedIcon />, caption: 'Results available to you' },
    { label: 'Attendance rate', value: `${formatNumber(stats.attendancePercentage)}%`, icon: <ChecklistOutlinedIcon />, caption: 'Your overall attendance', color: 'success.main' }
  ];
}

function buildChart(stats, role) {
  if (role === ROLES.ADMIN) {
    return {
      title: 'System overview',
      description: 'Key totals across the system.',
      data: [
        { name: 'Users', value: toNumber(stats.totalUsers) },
        { name: 'Students', value: toNumber(stats.totalStudents) },
        { name: 'Teachers', value: toNumber(stats.totalTeachers) },
        { name: 'Courses', value: toNumber(stats.totalCourses) },
        { name: 'Subjects', value: toNumber(stats.totalSubjects) },
        { name: 'Announcements', value: toNumber(stats.publishedAnnouncements) }
      ]
    };
  }

  if (role === ROLES.TEACHER) {
    return {
      title: 'Teaching snapshot',
      description: 'Your workload and recorded activity.',
      data: [
        { name: 'Subjects', value: toNumber(stats.assignedSubjects) },
        { name: 'Students', value: toNumber(stats.assignedStudents) },
        { name: 'Marks', value: toNumber(stats.marksRecorded) },
        { name: 'Attendance %', value: toNumber(stats.attendancePercentage) }
      ]
    };
  }

  return {
    title: 'My progress',
    description: 'A quick view of your enrollment and performance signals.',
    data: [
      { name: 'Subjects', value: toNumber(stats.enrolledSubjects) },
      { name: 'Marks', value: toNumber(stats.marksRecorded) },
      { name: 'Attendance %', value: toNumber(stats.attendancePercentage) }
    ]
  };
}

export default function DashboardPage() {
  const { user } = useAuth();
  const role = user?.role;
  const { data: stats, error, loading, reload } = useRequest(() => dashboardApi.stats(), []);

  const cards = useMemo(() => (stats ? buildCards(stats, role) : []), [stats, role]);
  const chart = useMemo(() => (stats ? buildChart(stats, role) : null), [stats, role]);
  const hasChartData = chart?.data.some((item) => item.value > 0);

  return (
    <>
      <PageHeader
        title="Dashboard"
        subtitle={roleSubtitle(role)}
        actions={<RoleChip role={role} size="medium" />}
      />

      {error && <ErrorAlert message={error} onRetry={reload} />}

      {loading && !stats ? <LoadingScreen message="Loading dashboard..." /> : null}

      {!loading && !stats && !error ? (
        <EmptyState
          title="No dashboard data"
          message="Dashboard statistics are not available right now."
          action={<Button onClick={reload}>Refresh</Button>}
        />
      ) : null}

      {stats ? (
        <>
          <Grid container spacing={2} sx={{ mb: 2 }}>
            {cards.map((card) => (
              <Grid key={card.label} size={{ xs: 12, sm: 6, lg: 3 }}>
                <StatCard
                  label={card.label}
                  value={card.value ?? '—'}
                  caption={card.caption}
                  icon={card.icon}
                  color={card.color}
                />
              </Grid>
            ))}
          </Grid>

          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" component="h2">
              {chart?.title}
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5, mb: 2 }}>
              {chart?.description}
            </Typography>

            {hasChartData ? (
              <Box sx={{ width: '100%', height: 340 }}>
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={chart.data} margin={{ top: 8, right: 16, left: 0, bottom: 8 }}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} />
                    <XAxis dataKey="name" tick={{ fontSize: 12 }} interval={0} />
                    <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                    <Tooltip />
                    <Bar dataKey="value" radius={[6, 6, 0, 0]} maxBarSize={56}>
                      {chart.data.map((entry, index) => (
                        <Cell key={entry.name} fill={CHART_COLORS[index % CHART_COLORS.length]} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </Box>
            ) : (
              <EmptyState
                title="No chart data yet"
                message="There is no data to chart for this account yet. It will appear as records are added."
              />
            )}
          </Paper>
        </>
      ) : null}
    </>
  );
}
