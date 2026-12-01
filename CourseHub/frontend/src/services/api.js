const BASE = '/api';

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    const err = new Error(data.error || `Request failed (${res.status})`);
    err.status = res.status;
    err.payload = data;
    throw err;
  }
  return data;
}

export const api = {
  // Auth
  me: () => request('/auth/me'),
  login: (email, password) =>
    request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),
  register: (name, email, password) =>
    request('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, password }),
    }),
  logout: () => request('/auth/logout', { method: 'POST' }),

  // Courses
  listCourses: (params = {}) => {
    const qs = new URLSearchParams();
    if (params.q) qs.set('q', params.q);
    if (params.category && params.category !== 'All') qs.set('category', params.category);
    if (params.sort_by) qs.set('sort_by', params.sort_by);
    if (params.sort_algo) qs.set('sort_algo', params.sort_algo);
    if (params.search_algo) qs.set('search_algo', params.search_algo);
    if (params.order) qs.set('order', params.order);
    return request(`/courses?${qs.toString()}`);
  },
  getCourse: (id) => request(`/courses/${id}`),

  // Enrollment & Waitlist
  enroll: (courseId) =>
    request('/enroll', {
      method: 'POST',
      body: JSON.stringify({ course_id: courseId }),
    }),
  cancelEnrollment: (courseId) =>
    request('/enroll/cancel', {
      method: 'POST',
      body: JSON.stringify({ course_id: courseId }),
    }),
  undoCancellation: () => request('/enroll/undo', { method: 'POST' }),
  myCourses: () => request('/my-courses'),
  updateProgress: (courseId, progress) =>
    request('/enroll/progress', {
      method: 'POST',
      body: JSON.stringify({ course_id: courseId, progress }),
    }),
  markComplete: (courseId) =>
    request('/enroll/complete', {
      method: 'POST',
      body: JSON.stringify({ course_id: courseId }),
    }),
  joinWaitlist: (courseId) =>
    request('/waitlist/join', {
      method: 'POST',
      body: JSON.stringify({ course_id: courseId }),
    }),
  leaveWaitlist: (courseId) =>
    request('/waitlist/leave', {
      method: 'POST',
      body: JSON.stringify({ course_id: courseId }),
    }),

  // DSA Explorer
  dsaOverview: () => request('/dsa/overview'),
  dsaSearchDemo: (query, algorithm) =>
    request('/dsa/search-demo', {
      method: 'POST',
      body: JSON.stringify({ query, algorithm }),
    }),
  dsaSortDemo: (sort_by, algorithm, descending) =>
    request('/dsa/sort-demo', {
      method: 'POST',
      body: JSON.stringify({ sort_by, algorithm, descending }),
    }),
  dsaStructureDemo: (structure, action, value, items) =>
    request('/dsa/structure-demo', {
      method: 'POST',
      body: JSON.stringify({ structure, action, value, items }),
    }),

  // Admin
  adminAnalytics: () => request('/admin/analytics'),
  adminCreateCourse: (course) =>
    request('/admin/courses', {
      method: 'POST',
      body: JSON.stringify(course),
    }),
  adminUpdateCourse: (id, course) =>
    request(`/admin/courses/${id}`, {
      method: 'PUT',
      body: JSON.stringify(course),
    }),
  adminDeleteCourse: (id) =>
    request(`/admin/courses/${id}`, { method: 'DELETE' }),
  adminProcessWaitlist: (courseId) =>
    request(`/admin/waitlists/process/${courseId}`, { method: 'POST' }),
};
