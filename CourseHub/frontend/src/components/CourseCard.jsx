import React from 'react';
import { BookOpen, Clock, Star, Users, ArrowRight } from 'lucide-react';

export default function CourseCard({ course, onSelect, actionSlot }) {
  return (
    <article className="course-card">
      <div
        style={{
          height: '88px',
          background: '#EFF6FF',
          borderBottom: '1px solid var(--border)',
          padding: '16px 18px',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          <div
            style={{
              width: '40px',
              height: '40px',
              borderRadius: '10px',
              background: course.image_color || '#2563EB',
              color: '#fff',
              display: 'grid',
              placeItems: 'center',
            }}
          >
            <BookOpen size={20} />
          </div>
          <div>
            <span className="badge badge-blue">{course.category}</span>
          </div>
        </div>
        <span className={`badge ${course.price === 0 ? 'badge-green' : 'badge-slate'}`}>
          {course.price === 0 ? 'Free' : `$${course.price.toFixed(0)}`}
        </span>
      </div>

      <div style={{ padding: '18px', display: 'flex', flexDirection: 'column', gap: '10px', flex: 1 }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '8px' }}>
          <span className="badge badge-slate">{course.difficulty}</span>
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px', fontSize: '0.85rem', fontWeight: 600 }}>
            <Star size={14} fill="#F59E0B" color="#F59E0B" />
            {course.rating.toFixed(1)}
          </span>
        </div>

        <h3
          onClick={() => onSelect(course.id)}
          style={{ margin: 0, fontSize: '1.03rem', fontWeight: 700, cursor: 'pointer', color: 'var(--text)' }}
        >
          {course.title}
        </h3>

        <p style={{ margin: 0, fontSize: '0.86rem', color: 'var(--text-muted)', flex: 1 }}>
          {course.description.length > 105 ? `${course.description.slice(0, 105)}...` : course.description}
        </p>

        <div style={{ fontSize: '0.82rem', color: 'var(--text-subtle)' }}>
          Instructor: <strong style={{ color: 'var(--text)' }}>{course.instructor}</strong>
        </div>

        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            fontSize: '0.8rem',
            color: 'var(--text-subtle)',
            paddingTop: '10px',
            borderTop: '1px solid var(--border)',
          }}
        >
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
            <Clock size={14} /> {course.duration}
          </span>
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
            <Users size={14} /> {course.enrolled_count}/{course.capacity}
          </span>
        </div>

        <div style={{ display: 'flex', gap: '8px', marginTop: '6px' }}>
          <button
            className="btn btn-secondary btn-sm"
            style={{ flex: 1 }}
            onClick={() => onSelect(course.id)}
          >
            Details <ArrowRight size={14} />
          </button>
          {actionSlot}
        </div>
      </div>
    </article>
  );
}
