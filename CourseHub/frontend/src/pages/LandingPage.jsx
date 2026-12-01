import React, { useState } from 'react';
import { Search, ArrowRight, Layers, ShieldCheck, Code2, Sparkles, BookOpen, Users, Award } from 'lucide-react';
import CourseCard from '../components/CourseCard.jsx';

export default function LandingPage({
  courses,
  categories,
  stats,
  user,
  onNavigate,
  onSearchSubmit,
  onSelectCategory,
  onSelectCourse,
}) {
  const [heroQuery, setHeroQuery] = useState('');
  const featured = courses.slice(0, 6);

  const handleSubmit = (e) => {
    e.preventDefault();
    onSearchSubmit(heroQuery);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '36px' }}>
      {/* Hero Section */}
      <section
        className="card"
        style={{
          padding: '40px 32px',
          background: '#FFFFFF',
          border: '1px solid var(--primary-border)',
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))',
          gap: '28px',
          alignItems: 'center',
        }}
      >
        <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <span className="badge badge-blue" style={{ alignSelf: 'flex-start' }}>
            <Sparkles size={13} /> Online Course Registration &amp; DSA System
          </span>
          <h1 style={{ margin: 0, fontSize: 'clamp(2rem, 4vw, 2.75rem)', fontWeight: 800, letterSpacing: '-0.03em', lineHeight: 1.15 }}>
            Learn Without Limits
          </h1>
          <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '1.03rem', maxWidth: '560px' }}>
            Discover curated technology courses, enroll with duplicate-safe seat allocation, join automated waitlist queues, and explore real Python Data Structures &amp; Algorithms in action.
          </p>

          <form onSubmit={handleSubmit} style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', marginTop: '6px' }}>
            <div style={{ position: 'relative', flex: '1 1 240px' }}>
              <Search
                size={17}
                style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-subtle)' }}
              />
              <input
                type="text"
                className="input"
                placeholder="Search Python, Flask, Machine Learning..."
                value={heroQuery}
                onChange={(e) => setHeroQuery(e.target.value)}
                style={{ paddingLeft: '38px' }}
              />
            </div>
            <button type="submit" className="btn btn-primary">
              Search Courses
            </button>
            <button type="button" className="btn btn-soft" onClick={() => onNavigate('catalog')}>
              Browse Courses <ArrowRight size={16} />
            </button>
          </form>
        </div>

        <div
          style={{
            background: '#EFF6FF',
            border: '1px solid var(--primary-border)',
            borderRadius: 'var(--radius-md)',
            padding: '24px',
            display: 'flex',
            flexDirection: 'column',
            gap: '14px',
          }}
        >
          <div style={{ fontWeight: 700, color: 'var(--primary)', fontSize: '0.9rem' }}>
            LIVE SYSTEM ARCHITECTURE
          </div>
          <div className="grid-2" style={{ gap: '12px' }}>
            <div className="card" style={{ padding: '14px' }}>
              <div style={{ fontSize: '1.45rem', fontWeight: 800, color: 'var(--primary)' }}>
                {stats.total_courses || courses.length}+
              </div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>Active Courses</div>
            </div>
            <div className="card" style={{ padding: '14px' }}>
              <div style={{ fontSize: '1.45rem', fontWeight: 800, color: 'var(--primary)' }}>
                {stats.total_categories || categories.length}
              </div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>Unique Categories (Set)</div>
            </div>
            <div className="card" style={{ padding: '14px' }}>
              <div style={{ fontSize: '1.45rem', fontWeight: 800, color: 'var(--primary)' }}>
                {stats.total_students || 2}+
              </div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>Registered Students</div>
            </div>
            <div className="card" style={{ padding: '14px' }}>
              <div style={{ fontSize: '1.45rem', fontWeight: 800, color: 'var(--primary)' }}>9</div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>Python DSA Modules</div>
            </div>
          </div>
          {!user ? (
            <button className="btn btn-primary" onClick={() => onNavigate('auth')}>
              Create Student Account
            </button>
          ) : (
            <button className="btn btn-primary" onClick={() => onNavigate('dashboard')}>
              Go to My Dashboard
            </button>
          )}
        </div>
      </section>

      {/* Categories */}
      <section>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '14px' }}>
          <div>
            <h2 style={{ margin: 0, fontSize: '1.35rem', fontWeight: 700 }}>Explore Categories</h2>
            <p style={{ margin: '4px 0 0', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
              Deduplicated dynamically on the Python backend using a Hash Set.
            </p>
          </div>
          <button className="btn btn-secondary btn-sm" onClick={() => onNavigate('dsa')}>
            <Code2 size={15} /> Open DSA Explorer
          </button>
        </div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
          {categories.map((cat) => (
            <button
              key={cat}
              className="pill"
              onClick={() => onSelectCategory(cat)}
              style={{ padding: '10px 18px', fontWeight: 600 }}
            >
              {cat}
            </button>
          ))}
        </div>
      </section>

      {/* Featured Courses */}
      <section>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
          <div>
            <h2 style={{ margin: 0, fontSize: '1.35rem', fontWeight: 700 }}>Featured Courses</h2>
            <p style={{ margin: '4px 0 0', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
              Industry-focused tracks backed by SQLite persistence and capacity-aware enrollment.
            </p>
          </div>
          <button className="btn btn-soft btn-sm" onClick={() => onNavigate('catalog')}>
            View All ({courses.length})
          </button>
        </div>
        <div className="grid-3">
          {featured.map((course) => (
            <CourseCard key={course.id} course={course} onSelect={onSelectCourse} />
          ))}
        </div>
      </section>

      {/* Platform Highlights & Stats */}
      <section className="grid-3">
        <div className="card">
          <Layers size={22} color="#2563EB" />
          <h3 style={{ margin: '10px 0 6px', fontSize: '1.05rem' }}>Real Python DSA Engine</h3>
          <p style={{ margin: 0, fontSize: '0.88rem', color: 'var(--text-muted)' }}>
            Lists, Dictionaries, Sets, FIFO Waitlist Queues, LIFO Undo &amp; History Stacks, Linear/Binary Search, and Bubble/Merge Sort run directly in Flask.
          </p>
        </div>
        <div className="card">
          <ShieldCheck size={22} color="#2563EB" />
          <h3 style={{ margin: '10px 0 6px', fontSize: '1.05rem' }}>Secure SQLite Persistence</h3>
          <p style={{ margin: 0, fontSize: '0.88rem', color: 'var(--text-muted)' }}>
            Werkzeug password hashing, session authentication, foreign-key constraints, and zero fake data.
          </p>
        </div>
        <div className="card">
          <Award size={22} color="#2563EB" />
          <h3 style={{ margin: '10px 0 6px', fontSize: '1.05rem' }}>Fair Waitlist Promotion</h3>
          <p style={{ margin: 0, fontSize: '0.88rem', color: 'var(--text-muted)' }}>
            When a full course opens a seat, our FIFO Queue automatically promotes the first waiting student.
          </p>
        </div>
      </section>

      {/* Modern Footer */}
      <footer
        style={{
          borderTop: '1px solid var(--border)',
          paddingTop: '24px',
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '16px',
          color: 'var(--text-subtle)',
          fontSize: '0.86rem',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px', fontWeight: 600, color: 'var(--text)' }}>
          <BookOpen size={17} color="#2563EB" />
          CourseHub — Online Course Registration &amp; Enrollment System
        </div>
        <div style={{ display: 'flex', gap: '18px' }}>
          <button className="btn btn-secondary btn-sm" onClick={() => onNavigate('catalog')}>Catalog</button>
          <button className="btn btn-secondary btn-sm" onClick={() => onNavigate('dsa')}>DSA Explorer</button>
          <button className="btn btn-secondary btn-sm" onClick={() => onNavigate('admin')}>Admin Panel</button>
        </div>
      </footer>
    </div>
  );
}
