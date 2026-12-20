import DashboardIcon from '@mui/icons-material/Dashboard';
import PeopleOutlineIcon from '@mui/icons-material/PeopleOutline';
import SchoolIcon from '@mui/icons-material/School';
import MenuBookIcon from '@mui/icons-material/MenuBook';
import FactCheckIcon from '@mui/icons-material/FactCheck';
import GradeIcon from '@mui/icons-material/Grade';
import AssessmentIcon from '@mui/icons-material/Assessment';
import PaymentsIcon from '@mui/icons-material/Payments';
import CampaignIcon from '@mui/icons-material/Campaign';
import PersonIcon from '@mui/icons-material/Person';
import ManageAccountsIcon from '@mui/icons-material/ManageAccounts';
import { ROLES } from '../utils/constants';
import { ROUTES } from '../utils/routes';

const ALL_ROLES = [ROLES.ADMIN, ROLES.TEACHER, ROLES.STUDENT];

export const NAV_ITEMS = [
  { label: 'Dashboard', path: ROUTES.DASHBOARD, icon: DashboardIcon, roles: ALL_ROLES },
  {
    label: 'Students',
    path: ROUTES.STUDENTS,
    icon: PeopleOutlineIcon,
    roles: [ROLES.ADMIN, ROLES.TEACHER]
  },
  { label: 'Teachers', path: ROUTES.TEACHERS, icon: PeopleOutlineIcon, roles: [ROLES.ADMIN] },
  {
    label: 'Users',
    path: ROUTES.USERS,
    icon: ManageAccountsIcon,
    roles: [ROLES.ADMIN]
  },
  { label: 'Courses', path: ROUTES.COURSES, icon: SchoolIcon, roles: ALL_ROLES },
  { label: 'Subjects', path: ROUTES.SUBJECTS, icon: MenuBookIcon, roles: ALL_ROLES },
  { label: 'Attendance', path: ROUTES.ATTENDANCE, icon: FactCheckIcon, roles: ALL_ROLES },
  { label: 'Marks', path: ROUTES.MARKS, icon: GradeIcon, roles: ALL_ROLES },
  { label: 'Results', path: ROUTES.RESULTS, icon: AssessmentIcon, roles: ALL_ROLES },
  {
    label: 'Fees',
    path: ROUTES.FEES,
    icon: PaymentsIcon,
    roles: [ROLES.ADMIN, ROLES.STUDENT]
  },
  {
    label: 'Announcements',
    path: ROUTES.ANNOUNCEMENTS,
    icon: CampaignIcon,
    roles: ALL_ROLES
  },
  { label: 'Profile', path: ROUTES.PROFILE, icon: PersonIcon, roles: ALL_ROLES }
];
