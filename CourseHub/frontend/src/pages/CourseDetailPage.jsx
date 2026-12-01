import React, { useEffect, useState } from 'react';
import { ArrowLeft, Star, Clock, Users, BookOpen, CheckCircle2, ListOrdered, AlertCircle } from 'lucide-react';
import { api } from '../services/api.js';

export default function CourseDetailPage({ courseId, user, onBack, onRequireAuth, addToast }) {
  const [detail, setDetail] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);

  const loadDetail = () => {
    setLoading(true);
    api
      .getCourse(courseId)
      .then((res) => setDetail(res))
      .catch((err) => addToast(err.message, 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadDetail();
  }, [courseId]);

  if (loading) return <div className="card">Loading course details...</div>;
  if (!detail?.course) return <div className="card">Course not found.</div>;

  const { course, enrollment, waitlist_position, waitlist_count } = detail;

  const handleEnroll = async () => {
    if (!user) return onRequireAuth();
    setBusy(true);
    try {
      const res = await api.enroll(course.id);
      addToast(res.message, 'success');
      loadDetail();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  const handleJoinWaitlist = async () => {
    if (!user) return onRequireAuth();
    setBusy(true);
    try {
      const res = await api.joinWaitlist(course.id);
      addToast(res.message, 'success');
      loadDetail();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  const handleLeaveWaitlist = async () => {
    setBusy(true);
    try {
      const res = await api.leaveWaitlist(course.id);
      addToast(res.message, 'success');
      loadDetail();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  const handleCancel = async () => {
    setBusy(true);
    try {
      const res = await api.cancelEnrollment(course.id);
      addToast(res.message, 'success');
      loadDetail();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  const handleProgressChange = async (value) => {
    try {
      await api.updateProgress(course.id, value);
      loadDetail();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleMarkComplete = async () => {
    setBusy(true);
    try {
      const res = await api.markComplete(course.id);
      addToast(res.message, 'success');
      loadDetail();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setBusy(false);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      <button className="btn btn-secondary btn-sm" style={{ alignSelf: 'flex-start' }} onClick={onBack}>
        <ArrowLeft size={15} /> Back to Catalog
      </button>

      <div className="card" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '24px' }}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <span className="badge badge-blue">{course.category}</span>
            <span className="badge badge-slate">{course.difficulty}</span>
            <span className={`badge ${course.price === 0 ? 'badge-green' : 'badge-slate'}`}>
              {course.price === 0 ? 'Free' : `$${course.price.toFixed(0)}`}
            </span>
          </div>
          <h1 style={{ margin: 0, fontSize: '1.75rem' }}>{course.title}</h1>
          <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.98rem' }}>{course.description}</p>

          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '18px', fontSize: '0.88rem', color: 'var(--text-subtle)', marginTop: '6px' }}>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
              <Star size={15} fill="#F59E0B" color="#F59E0B" /> <strong>{course.rating.toFixed(1)}</strong> Rating
            </span>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
              <Clock size={15} /> {course.duration}
            </span>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
              <BookOpen size={15} /> {course.modules_count} Modules
            </span>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
              <Users size={15} /> {course.enrolled_count} / {course.capacity} Enrolled
            </span>
          </div>
          <div style={{ fontSize: '0.9rem' }}>
            Instructor: <strong>{course.instructor}</strong>
          </div>
        </div>

        {/* Enrollment Action Box */}
        <div className="card" style={{ background: 'var(--surface)', display: 'flex', flexDirection: 'column', gap: '14px', justifyContent: 'center' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span style={{ fontWeight: 700 }}>Seat Availability</span>
            <span className={`badge ${course.is_full ? 'badge-amber' : 'badge-green'}`}>
              {course.is_full ? 'Capacity Full' : `${course.seats_remaining} Seats Left`}
            </span>
          </div>

          {waitlist_count > 0 && (
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', display: 'flex', alignItems: 'center', gap: '6px' }}>
              <ListOrdered size={15} color="#2563EB" /> {waitlist_count} student(s) currently in Waitlist Queue
            </div>
          )}

          {enrollment ? (
            <>
              <div className="badge badge-green" style={{ padding: '8px 12px', borderRadius: '8px' }}>
                <CheckCircle2 size={16} /> Enrolled on {new Date(enrollment.enrolled_at).toLocaleDateString()}
              </div>

              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '6px' }}>
                  <span>Learning Progress</span>
                  <strong>{enrollment.progress}%</strong>
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  step="10"
                  value={enrollment.progress}
                  onChange={(e) => handleProgressChange(Number(e.target.value))}
                  style={{ width: '100%' }}
                />
              </div>

              <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                {!enrollment.is_completed && (
                  <button className="btn btn-primary" style={{ flex: 1 }} onClick={handleMarkComplete} disabled={busy}>
                    Mark Completed
                  </button>
                )}
                <button className="btn btn-danger" onClick={handleCancel} disabled={busy}>
                  Cancel Enrollment
                </button>
              </div>
            </>
          ) : waitlist_position ? (
            <>
              <div className="badge badge-amber" style={{ padding: '10px 12px', borderRadius: '8px' }}>
                <AlertCircle size={16} /> You are #{waitlist_position} in the FIFO Waitlist Queue
              </div>
              <button className="btn btn-secondary" onClick={handleLeaveWaitlist} disabled={busy}>
                Leave Waitlist
              </button>
            </>
          ) : course.is_full ? (
            <button className="btn btn-primary" onClick={handleJoinWaitlist} disabled={busy}>
              {busy ? 'Joining...' : 'Join Waitlist Queue (FIFO)'}
            </button>
          ) : (
            <button className="btn btn-primary" onClick={handleEnroll} disabled={busy}>
              {busy ? 'Enrolling...' : 'Enroll Now'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
