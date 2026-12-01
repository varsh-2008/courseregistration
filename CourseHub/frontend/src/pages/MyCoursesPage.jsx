import React, { useEffect, useState } from 'react';
import { Undo2, CheckCircle2, Trash2, Clock, BookOpen } from 'lucide-react';
import { api } from '../services/api.js';

export default function MyCoursesPage({ onSelectCourse, onNavigate, addToast }) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);

  const load = () => {
    setLoading(true);
    api
      .myCourses()
      .then((res) => setData(res))
      .catch((err) => addToast(err.message, 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const handleProgress = async (courseId, progress) => {
    try {
      await api.updateProgress(courseId, progress);
      load();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleComplete = async (courseId) => {
    setBusyId(courseId);
    try {
      const res = await api.markComplete(courseId);
      addToast(res.message, 'success');
      load();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusyId(null);
    }
  };

  const handleCancel = async (courseId) => {
    setBusyId(courseId);
    try {
      const res = await api.cancelEnrollment(courseId);
      addToast(res.message, 'success');
      load();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusyId(null);
    }
  };

  const handleUndo = async () => {
    try {
      const res = await api.undoCancellation();
      addToast(res.message, 'success');
      load();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleLeaveWaitlist = async (courseId) => {
    try {
      const res = await api.leaveWaitlist(courseId);
      addToast(res.message, 'success');
      load();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  if (loading) return <div className="card">Loading your enrollments...</div>;

  const enrolled = data?.enrolled_courses || [];
  const waitlists = data?.waitlists || [];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
        <div>
          <h1 style={{ margin: '0 0 4px', fontSize: '1.65rem' }}>My Enrollments &amp; Progress</h1>
          <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.92rem' }}>
            Duplicates are prevented via Set; cancellations push onto the Undo Stack.
          </p>
        </div>
        {data?.undo_available && (
          <button className="btn btn-soft" onClick={handleUndo}>
            <Undo2 size={16} /> Undo Last Cancellation (Stack Pop)
          </button>
        )}
      </div>

      {enrolled.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '40px' }}>
          <BookOpen size={32} color="#2563EB" />
          <h3 style={{ margin: '10px 0 6px' }}>No enrolled courses yet</h3>
          <p style={{ margin: '0 0 16px', color: 'var(--text-muted)' }}>Browse the catalog to enroll in your first course.</p>
          <button className="btn btn-primary" onClick={() => onNavigate('catalog')}>Browse Catalog</button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          {enrolled.map((item) => (
            <div key={item.course_id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '10px' }}>
                <div>
                  <div style={{ display: 'flex', gap: '8px', alignItems: 'center', marginBottom: '6px' }}>
                    <span className="badge badge-blue">{item.course.category}</span>
                    {item.is_completed ? (
                      <span className="badge badge-green"><CheckCircle2 size={13} /> Completed</span>
                    ) : (
                      <span className="badge badge-slate">In Progress</span>
                    )}
                  </div>
                  <h3 style={{ margin: 0, cursor: 'pointer' }} onClick={() => onSelectCourse(item.course_id)}>
                    {item.course.title}
                  </h3>
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-subtle)', marginTop: '4px' }}>
                    Instructor: {item.course.instructor} • Enrolled: {new Date(item.enrolled_at).toLocaleDateString()}
                  </div>
                </div>

                <div style={{ display: 'flex', gap: '8px' }}>
                  {!item.is_completed && (
                    <button
                      className="btn btn-primary btn-sm"
                      onClick={() => handleComplete(item.course_id)}
                      disabled={busyId === item.course_id}
                    >
                      Mark Complete
                    </button>
                  )}
                  <button
                    className="btn btn-danger btn-sm"
                    onClick={() => handleCancel(item.course_id)}
                    disabled={busyId === item.course_id}
                  >
                    <Trash2 size={14} /> Cancel
                  </button>
                </div>
              </div>

              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem', marginBottom: '6px' }}>
                  <span>Progress</span>
                  <strong>{item.progress}%</strong>
                </div>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${item.progress}%` }} />
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  step="10"
                  value={item.progress}
                  onChange={(e) => handleProgress(item.course_id, Number(e.target.value))}
                  style={{ width: '100%', marginTop: '8px' }}
                />
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Active Waitlists */}
      <section>
        <h2 style={{ margin: '0 0 12px', fontSize: '1.2rem', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <Clock size={18} color="#D97706" /> Active Waitlist Queues (FIFO)
        </h2>
        {waitlists.length === 0 ? (
          <div className="card" style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            You are not currently queued on any waitlists.
          </div>
        ) : (
          <div className="grid-2">
            {waitlists.map((w) => (
              <div key={w.course_id} className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '12px' }}>
                <div>
                  <span className="badge badge-amber">Queue Position #{w.position} of {w.queue_size}</span>
                  <h4 style={{ margin: '8px 0 4px', cursor: 'pointer' }} onClick={() => onSelectCourse(w.course_id)}>
                    {w.course.title}
                  </h4>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-subtle)' }}>
                    Joined: {new Date(w.joined_at).toLocaleDateString()}
                  </div>
                </div>
                <button className="btn btn-secondary btn-sm" onClick={() => handleLeaveWaitlist(w.course_id)}>
                  Leave
                </button>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
