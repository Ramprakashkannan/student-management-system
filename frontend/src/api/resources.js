import apiClient from './axiosClient';

function unwrap(response) {
  const body = response?.data;

  if (!body || body.success !== true) {
    throw new Error(body?.message || 'The server returned an unsuccessful response.');
  }

  return body.data;
}

function listParams({ search = '', page = 0, size = 10, sortBy = 'id', direction = 'asc' } = {}) {
  return {
    search: search || undefined,
    page,
    size,
    sortBy,
    direction
  };
}

/** Downloads a binary response as a file without touching the JSON unwrap helper. */
async function downloadFile(url, filename, params) {
  const response = await apiClient.get(url, { params, responseType: 'blob' });
  const objectUrl = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = objectUrl;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(objectUrl);
}

export const dashboardApi = {
  stats: () => apiClient.get('/dashboard/stats').then(unwrap)
};

export const studentApi = {
  list: (params) => apiClient.get('/students', { params: listParams(params) }).then(unwrap),
  get: (id) => apiClient.get(`/students/${id}`).then(unwrap),
  create: (payload) => apiClient.post('/students', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/students/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/students/${id}`).then(unwrap),
  exportCsv: () => downloadFile('/students/export', 'students.csv'),
  importCsv: (file) => {
    const form = new FormData();
    form.append('file', file);
    return apiClient
      .post('/students/import', form, { headers: { 'Content-Type': 'multipart/form-data' } })
      .then(unwrap);
  }
};

export const teacherApi = {
  list: (params) => apiClient.get('/teachers', { params: listParams(params) }).then(unwrap),
  get: (id) => apiClient.get(`/teachers/${id}`).then(unwrap),
  create: (payload) => apiClient.post('/teachers', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/teachers/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/teachers/${id}`).then(unwrap)
};

export const userApi = {
  list: (params) => apiClient.get('/users', { params: listParams(params) }).then(unwrap),
  create: (payload) => apiClient.post('/users', payload).then(unwrap),
  resetPassword: (id, password) => apiClient.put(`/users/${id}/password`, { password }).then(unwrap)
};

export const profileApi = {
  update: (payload) => apiClient.put('/profile/me', payload).then(unwrap)
};

export const courseApi = {
  list: (params) => apiClient.get('/courses', { params: listParams(params) }).then(unwrap),
  get: (id) => apiClient.get(`/courses/${id}`).then(unwrap),
  create: (payload) => apiClient.post('/courses', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/courses/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/courses/${id}`).then(unwrap)
};

export const subjectApi = {
  list: (params) => apiClient.get('/subjects', { params: listParams(params) }).then(unwrap),
  get: (id) => apiClient.get(`/subjects/${id}`).then(unwrap),
  create: (payload) => apiClient.post('/subjects', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/subjects/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/subjects/${id}`).then(unwrap),
  teachers: (subjectId) => apiClient.get(`/subjects/${subjectId}/teachers`).then(unwrap),
  students: (subjectId) => apiClient.get(`/subjects/${subjectId}/students`).then(unwrap),
  assignTeacher: (subjectId, teacherId, payload) =>
    apiClient.post(`/subjects/${subjectId}/teachers/${teacherId}`, payload).then(unwrap),
  enrollStudent: (subjectId, studentId, payload) =>
    apiClient.post(`/subjects/${subjectId}/students/${studentId}`, payload).then(unwrap),
  unassignTeacher: (subjectId, teacherId) =>
    apiClient.delete(`/subjects/${subjectId}/teachers/${teacherId}`).then(unwrap),
  unenrollStudent: (subjectId, studentId) =>
    apiClient.delete(`/subjects/${subjectId}/students/${studentId}`).then(unwrap)
};

export const attendanceApi = {
  byStudent: (studentId) => apiClient.get(`/attendance/student/${studentId}`).then(unwrap),
  bySubject: (subjectId, date) =>
    apiClient
      .get(`/attendance/subject/${subjectId}`, { params: { date: date || undefined } })
      .then(unwrap),
  summary: (params) =>
    apiClient
      .get('/attendance/summary', {
        params: {
          studentId: params.studentId,
          subjectId: params.subjectId || undefined,
          from: params.from || undefined,
          to: params.to || undefined
        }
      })
      .then(unwrap),
  create: (payload) => apiClient.post('/attendance', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/attendance/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/attendance/${id}`).then(unwrap)
};

export const markApi = {
  byStudent: (studentId) => apiClient.get(`/marks/student/${studentId}`).then(unwrap),
  bySubject: (subjectId) => apiClient.get(`/marks/subject/${subjectId}`).then(unwrap),
  create: (payload) => apiClient.post('/marks', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/marks/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/marks/${id}`).then(unwrap)
};

export const resultApi = {
  byStudent: (studentId) => apiClient.get(`/results/student/${studentId}`).then(unwrap),
  reportCard: (studentId, filters = {}) =>
    apiClient
      .get(`/results/report-card/${studentId}`, {
        params: {
          academicYear: filters.academicYear || undefined,
          semester: filters.semester || undefined
        }
      })
      .then(unwrap),
  downloadPdf: (studentId, filters = {}) =>
    downloadFile(
      `/results/report-card/${studentId}/pdf`,
      `report-card-${studentId}.pdf`,
      {
        academicYear: filters.academicYear || undefined,
        semester: filters.semester || undefined
      }
    )
};

export const feeApi = {
  list: (params) => apiClient.get('/fees', { params: listParams(params) }).then(unwrap),
  get: (id) => apiClient.get(`/fees/${id}`).then(unwrap),
  create: (payload) => apiClient.post('/fees', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/fees/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/fees/${id}`).then(unwrap)
};

export const announcementApi = {
  list: (params) =>
    apiClient
      .get('/announcements', {
        params: { ...listParams(params), courseId: params?.courseId || undefined }
      })
      .then(unwrap),
  get: (id) => apiClient.get(`/announcements/${id}`).then(unwrap),
  create: (payload) => apiClient.post('/announcements', payload).then(unwrap),
  update: (id, payload) => apiClient.put(`/announcements/${id}`, payload).then(unwrap),
  remove: (id) => apiClient.delete(`/announcements/${id}`).then(unwrap)
};
