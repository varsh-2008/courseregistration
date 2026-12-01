import React, { useEffect, useState } from 'react';
import { BookOpen, CheckCircle2, TrendingUp, Clock, History, Sparkles, ArrowRight } from 'lucide-react';
import { api } from '../services/api.js';
import CourseCard from '../components/CourseCard.jsx';

export default function StudentDashboardPage({ user, onNavigate, onSelectCourse }) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    setLoading(true);
    api
      .myCourses()
      .then((res) => {
        if (active) setData(res);
      })
      .catch(() => {})
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, []);

  if (loading) {
    return <div className="card">Loading your dashboard...</div>;
  }

  const summary = data?.summary || { total_enrolled: 0, completed_courses: 0, average_progress: 0, waitlist_count: 0 };
  const enrolled = data?.enrolled_courses || [];
  const recentlyViewed = data?.recently_viewed || [];
  const recommended = data?.recommended_courses || [];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '26px' }}>
      <div className="card" style={{ background: '#EFF6FF', borderColor: 'var(--primary-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '16px' }}>
        <div>
          <span className="badge badge-blue">Student Workspace</span>
          <h1 style={{ margin: '8px 0 4px', fontSize: '1.6rem' }}>Welcome back, {user.name}</h1>
          <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.92rem' }}>
            Track your active courses, view your Stack-based browsing history, and pick up where you left off.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '10px' }}>
          <button className="btn btn-primary" onClick={() => onNavigate('catalog')}>
            Browse Catalog <ArrowRight size={16} />
          </button>
          <button className="btn btn-secondary" onClick={() => onNavigate('my-courses')}>
            Manage Enrollments
          </button>
        </div>
      </div>

      {/* KPIs */}
      <div className="grid-4">
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.86rem' }}>
            <span>Enrolled Courses</span>
            <BookOpen size={18} color="#2563EB" />
          </div>
          <div style={{ fontSize: '1.85rem', fontWeight: 800, marginTop: '8px' }}>{summary.total_enrolled}</div>
        </div>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.86rem' }}>
            <span>Completed</span>
            <CheckCircle2 size={18} color="#059669" />
          </div>
          <div style={{ fontSize: '1.85rem', fontWeight: 800, marginTop: '8px' }}>{summary.completed_courses}</div>
        </div>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.86rem' }}>
            <span>Avg Progress</span>
            <TrendingUp size={18} color="#2563EB" />
          </div>
          <div style={{ fontSize: '1.85rem', fontWeight: 800, marginTop: '8px' }}>{summary.average_progress}%</div>
        </div>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-muted)', fontSize: '0.86rem' }}>
            <span>Waitlist Queue</span>
            <Clock size={18} color="#D97706" />
          </div>
          <div style={{ fontSize: '1.85rem', fontWeight: 800, marginTop: '8px' }}>{summary.waitlist_count}</div>
        </div>
      </div>

      {/* Recent Enrollments */}
      <section>
        <h2 style={{ margin: '0 0 12px', fontSize: '1.2rem' }}>Recent Enrollments</h2>
        {enrolled.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: '32px' }}>
            <p style={{ margin: '0 0 12px', color: 'var(--text-muted)' }}>You have not enrolled in any courses yet.</p>
            <button className="btn btn-primary" onClick={() => onNavigate('catalog')}>Explore Courses</button>
          </div>
        ) : (
          <div className="grid-2">
            {enrolled.slice(0, 4).map((item) => (
              <div key={item.course_id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span className="badge badge-blue">{item.course.category}</span>
                  {item.is_completed ? (
                    <span className="badge badge-green">Completed</span>
                  ) : (
                    <span className="badge badge-slate">{item.progress}% done</span>
                  )}
                </div>
                <h3 style={{ margin: 0, fontSize: '1.05rem', cursor: 'pointer' }} onClick={() => onSelectCourse(item.course_id)}>
                  {item.course.title}
                </h3>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${item.progress}%` }} />
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.82rem', color: 'var(--text-subtle)' }}>
                  <span>Enrolled: {new Date(item.enrolled_at).toLocaleDateString()}</span>
                  <button className="btn btn-soft btn-sm" onClick={() => onSelectCourse(item.course_id)}>Continue</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Recently Viewed Stack */}
      <section>
        <h2 style={{ margin: '0 0 12px', fontSize: '1.2rem', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <History size={18} color="#2563EB" /> Recently Viewed Courses (LIFO Stack)
        </h2>
        {recentlyViewed.length === 0 ? (
          <div className="card" style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            Open any course detail page to push it onto your Recently Viewed Stack.
          </div>
        ) : (
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
            {recentlyViewed.map((rv, i) => (
              <button key={rv.id} className="btn btn-secondary btn-sm" onClick={() => onSelectCourse(rv.id)}>
                <span className="badge badge-blue">#{i + 1}</span>
                {rv.title}
              </button>
            ))}
          </div>
        )}
      </section>

      {/* Recommended Courses */}
      <section>
        <h2 style={{ margin: '0 0 12px', fontSize: '1.2rem', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <Sparkles size={18} color="#2563EB" /> Recommended Courses
        </h2>
        <div className="grid-2">
          {recommended.map((c) => (
            <CourseCard key={c.id} course={c} onSelect={onSelectCourse} />
          ))}
        </div>
      </section>
    </div>
  );
}
