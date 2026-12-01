import React, { useEffect, useState } from 'react';
import { Plus, Trash2, Edit3, Users, BookOpen, CheckCircle2, Clock, ArrowUpRight } from 'lucide-react';
import { api } from '../services/api.js';

const EMPTY_FORM = {
  title: '',
  description: '',
  instructor: '',
  category: 'Python',
  duration: '6 Weeks',
  difficulty: 'Beginner',
  price: 0,
  rating: 4.8,
  capacity: 50,
  modules_count: 8,
};

export default function AdminDashboardPage({ user, onNavigate, addToast }) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [showForm, setShowForm] = useState(false);

  const load = () => {
    setLoading(true);
    api
      .adminAnalytics()
      .then((res) => setData(res))
      .catch((err) => addToast(err.message, 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    if (user?.role === 'admin') {
      load();
    } else {
      setLoading(false);
    }
  }, [user]);

  if (!user || user.role !== 'admin') {
    return (
      <div className="card" style={{ maxWidth: '520px', margin: '30px auto', textAlign: 'center', padding: '32px' }}>
        <h2 style={{ margin: '0 0 8px' }}>Admin Access Required</h2>
        <p style={{ margin: '0 0 18px', color: 'var(--text-muted)' }}>
          Please log in with the Admin account (<code>admin@coursehub.edu</code> / <code>Admin@123</code>) to manage courses, capacity, enrollments, and waitlists.
        </p>
        <button className="btn btn-primary" onClick={() => onNavigate('auth')}>Go to Login</button>
      </div>
    );
  }

  const handleSaveCourse = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await api.adminUpdateCourse(editingId, form);
        addToast('Course updated successfully.', 'success');
      } else {
        await api.adminCreateCourse(form);
        addToast('New course created.', 'success');
      }
      setShowForm(false);
      setEditingId(null);
      setForm(EMPTY_FORM);
      load();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleEdit = (course) => {
    setEditingId(course.id);
    setForm({
      title: course.title,
      description: course.description,
      instructor: course.instructor,
      category: course.category,
      duration: course.duration,
      difficulty: course.difficulty,
      price: course.price,
      rating: course.rating,
      capacity: course.capacity,
      modules_count: course.modules_count,
    });
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    try {
      await api.adminDeleteCourse(id);
      addToast('Course deleted.', 'success');
      load();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handlePromoteWaitlist = async (courseId) => {
    try {
      const res = await api.adminProcessWaitlist(courseId);
      addToast(res.message, 'success');
      load();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  if (loading) return <div className="card">Loading Admin Analytics...</div>;

  const analytics = data?.analytics || {};
  const courses = data?.courses || [];
  const enrollments = data?.enrollments || [];
  const waitlists = data?.waitlists || [];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
        <div>
          <span className="badge badge-blue">Administrator Panel</span>
          <h1 style={{ margin: '6px 0 2px', fontSize: '1.65rem' }}>Admin Dashboard</h1>
        </div>
        <button
          className="btn btn-primary"
          onClick={() => {
            setEditingId(null);
            setForm(EMPTY_FORM);
            setShowForm(!showForm);
          }}
        >
          <Plus size={16} /> {showForm ? 'Close Form' : 'Add New Course'}
        </button>
      </div>

      {/* KPIs */}
      <div className="grid-4">
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            <span>Total Students</span><Users size={18} color="#2563EB" />
          </div>
          <div style={{ fontSize: '1.8rem', fontWeight: 800, marginTop: '6px' }}>{analytics.total_students || 0}</div>
        </div>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            <span>Total Courses</span><BookOpen size={18} color="#2563EB" />
          </div>
          <div style={{ fontSize: '1.8rem', fontWeight: 800, marginTop: '6px' }}>{analytics.total_courses || 0}</div>
        </div>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            <span>Total Enrollments</span><CheckCircle2 size={18} color="#059669" />
          </div>
          <div style={{ fontSize: '1.8rem', fontWeight: 800, marginTop: '6px' }}>{analytics.total_enrollments || 0}</div>
        </div>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
            <span>Waitlisted</span><Clock size={18} color="#D97706" />
          </div>
          <div style={{ fontSize: '1.8rem', fontWeight: 800, marginTop: '6px' }}>{analytics.total_waitlisted || 0}</div>
        </div>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <form onSubmit={handleSaveCourse} className="card" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <h3 style={{ margin: 0 }}>{editingId ? 'Edit Course' : 'Create Course'}</h3>
          <div className="grid-2">
            <input className="input" placeholder="Course Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            <input className="input" placeholder="Instructor Name" value={form.instructor} onChange={(e) => setForm({ ...form, instructor: e.target.value })} required />
            <select className="select" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
              <option>Python</option>
              <option>Java</option>
              <option>Web Development</option>
              <option>AI and Machine Learning</option>
              <option>Data Science</option>
              <option>Database</option>
              <option>Cybersecurity</option>
            </select>
            <select className="select" value={form.difficulty} onChange={(e) => setForm({ ...form, difficulty: e.target.value })}>
              <option>Beginner</option>
              <option>Intermediate</option>
              <option>Advanced</option>
            </select>
            <input className="input" placeholder="Duration (e.g. 6 Weeks)" value={form.duration} onChange={(e) => setForm({ ...form, duration: e.target.value })} required />
            <input className="input" type="number" min="1" placeholder="Capacity" value={form.capacity} onChange={(e) => setForm({ ...form, capacity: Number(e.target.value) })} required />
            <input className="input" type="number" min="0" step="1" placeholder="Price ($)" value={form.price} onChange={(e) => setForm({ ...form, price: Number(e.target.value) })} />
            <input className="input" type="number" min="1" max="5" step="0.1" placeholder="Rating" value={form.rating} onChange={(e) => setForm({ ...form, rating: Number(e.target.value) })} />
          </div>
          <textarea className="textarea" rows="3" placeholder="Course Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          <div style={{ display: 'flex', gap: '10px' }}>
            <button type="submit" className="btn btn-primary">{editingId ? 'Save Changes' : 'Create Course'}</button>
            <button type="button" className="btn btn-secondary" onClick={() => setShowForm(false)}>Cancel</button>
          </div>
        </form>
      )}

      {/* Courses Table */}
      <section>
        <h2 style={{ margin: '0 0 10px', fontSize: '1.2rem' }}>Course &amp; Capacity Management</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Category</th>
                <th>Enrolled / Capacity</th>
                <th>Rating</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {courses.map((c) => (
                <tr key={c.id}>
                  <td><strong>{c.title}</strong><div style={{ fontSize: '0.78rem', color: 'var(--text-subtle)' }}>{c.instructor}</div></td>
                  <td><span className="badge badge-blue">{c.category}</span></td>
                  <td>{c.enrolled_count} / {c.capacity}</td>
                  <td>{c.rating.toFixed(1)}</td>
                  <td style={{ display: 'flex', gap: '8px' }}>
                    <button className="btn btn-secondary btn-sm" onClick={() => handleEdit(c)}><Edit3 size={13} /> Edit</button>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(c.id)}><Trash2 size={13} /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      {/* Waitlist & Enrollments */}
      <section className="grid-2">
        <div>
          <h2 style={{ margin: '0 0 10px', fontSize: '1.2rem' }}>Waitlist Queue Management</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Course</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {waitlists.length === 0 ? (
                  <tr><td colSpan="3" style={{ color: 'var(--text-muted)' }}>No students currently waitlisted.</td></tr>
                ) : (
                  waitlists.map((w) => (
                    <tr key={w.id}>
                      <td>{w.student_name}</td>
                      <td>{w.course_title}</td>
                      <td>
                        <button className="btn btn-soft btn-sm" onClick={() => handlePromoteWaitlist(w.course_id)}>
                          Promote Next <ArrowUpRight size={13} />
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        <div>
          <h2 style={{ margin: '0 0 10px', fontSize: '1.2rem' }}>Recent Student Enrollments</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Course</th>
                  <th>Progress</th>
                </tr>
              </thead>
              <tbody>
                {enrollments.length === 0 ? (
                  <tr><td colSpan="3" style={{ color: 'var(--text-muted)' }}>No enrollments recorded yet.</td></tr>
                ) : (
                  enrollments.slice(0, 12).map((e) => (
                    <tr key={e.id}>
                      <td>{e.student_name}</td>
                      <td>{e.course_title}</td>
                      <td><span className="badge badge-blue">{e.progress}%</span></td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  );
}
