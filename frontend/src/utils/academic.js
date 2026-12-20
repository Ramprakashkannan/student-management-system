function options(values) {
  return values.map((value) => ({
    value,
    label: String(value)
      .toLowerCase()
      .replaceAll('_', ' ')
      .replace(/^./, (character) => character.toUpperCase())
  }));
}

export const GENDERS = options(['MALE', 'FEMALE', 'OTHER']);
export const STUDENT_STATUSES = options(['ACTIVE', 'INACTIVE', 'GRADUATED', 'SUSPENDED']);
export const EMPLOYMENT_STATUSES = options(['ACTIVE', 'INACTIVE', 'ON_LEAVE', 'TERMINATED']);
export const ACADEMIC_STATUSES = options(['ACTIVE', 'INACTIVE', 'ARCHIVED']);
export const ENROLLMENT_STATUSES = options(['ENROLLED', 'COMPLETED', 'DROPPED']);
export const ATTENDANCE_STATUSES = options(['PRESENT', 'ABSENT', 'LATE']);
export const EXAM_TYPES = options(['INTERNAL', 'ASSIGNMENT', 'MIDTERM', 'FINAL']);

export const SEMESTERS = Array.from({ length: 12 }, (_, index) => ({
  value: index + 1,
  label: `Semester ${index + 1}`
}));

export function currentAcademicYear() {
  const year = new Date().getFullYear();
  return `${year}-${year + 1}`;
}

export function academicYearOptions(count = 5) {
  const year = new Date().getFullYear();
  return Array.from({ length: count }, (_, index) => {
    const start = year - index;
    return `${start}-${start + 1}`;
  });
}
