import React, { useEffect, useState } from 'react';
import { Search, SlidersHorizontal, Cpu } from 'lucide-react';
import { api } from '../services/api.js';
import CourseCard from '../components/CourseCard.jsx';

export default function CatalogPage({
  initialQuery = '',
  initialCategory = 'All',
  onSelectCourse,
}) {
  const [query, setQuery] = useState(initialQuery);
  const [category, setCategory] = useState(initialCategory);
  const [sortBy, setSortBy] = useState('title');
  const [sortAlgo, setSortAlgo] = useState('merge');
  const [searchAlgo, setSearchAlgo] = useState('linear');
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [dsaMetrics, setDsaMetrics] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setQuery(initialQuery);
  }, [initialQuery]);

  useEffect(() => {
    setCategory(initialCategory);
  }, [initialCategory]);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');
    api
      .listCourses({
        q: query,
        category,
        sort_by: sortBy,
        sort_algo: sortAlgo,
        search_algo: searchAlgo,
      })
      .then((res) => {
        if (!active) return;
        setCourses(res.courses || []);
        setCategories(res.categories || []);
        setDsaMetrics(res.dsa_metrics || null);
      })
      .catch((err) => {
        if (active) setError(err.message);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, [query, category, sortBy, sortAlgo, searchAlgo]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      <div>
        <h1 style={{ margin: '0 0 6px', fontSize: '1.65rem' }}>Course Catalog</h1>
        <p style={{ margin: 0, color: 'var(--text-muted)', fontSize: '0.94rem' }}>
          Search and sort courses using live Python Linear/Binary Search and Bubble/Merge Sort algorithms.
        </p>
      </div>

      {/* Filter & DSA Controls */}
      <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '12px' }}>
          <div style={{ position: 'relative' }}>
            <Search size={16} style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-subtle)' }} />
            <input
              type="text"
              className="input"
              placeholder={searchAlgo === 'binary' ? 'Exact or title prefix (Binary Search)...' : 'Search title, topic, instructor...'}
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              style={{ paddingLeft: '36px' }}
            />
          </div>

          <select className="select" value={searchAlgo} onChange={(e) => setSearchAlgo(e.target.value)} aria-label="Search Algorithm">
            <option value="linear">Search: Linear Search O(n)</option>
            <option value="binary">Search: Binary Search O(log n)</option>
          </select>

          <select className="select" value={sortBy} onChange={(e) => setSortBy(e.target.value)} aria-label="Sort Field">
            <option value="title">Sort by: Title (A–Z)</option>
            <option value="rating">Sort by: Highest Rating</option>
            <option value="popularity">Sort by: Popularity</option>
          </select>

          <select className="select" value={sortAlgo} onChange={(e) => setSortAlgo(e.target.value)} aria-label="Sort Algorithm">
            <option value="merge">Algorithm: Merge Sort O(n log n)</option>
            <option value="bubble">Algorithm: Bubble Sort O(n²)</option>
          </select>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', alignItems: 'center' }}>
          <span style={{ fontSize: '0.82rem', fontWeight: 600, color: 'var(--text-subtle)', display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
            <SlidersHorizontal size={14} /> Categories:
          </span>
          <button className={`pill ${category === 'All' ? 'active' : ''}`} onClick={() => setCategory('All')}>
            All
          </button>
          {categories.map((cat) => (
            <button
              key={cat}
              className={`pill ${category === cat ? 'active' : ''}`}
              onClick={() => setCategory(cat)}
            >
              {cat}
            </button>
          ))}
        </div>

        {/* Live DSA Trace Bar */}
        {dsaMetrics && (
          <div
            style={{
              background: '#EFF6FF',
              border: '1px solid var(--primary-border)',
              borderRadius: '8px',
              padding: '10px 14px',
              display: 'flex',
              flexWrap: 'wrap',
              gap: '16px',
              fontSize: '0.82rem',
              alignItems: 'center',
            }}
          >
            <span style={{ fontWeight: 700, color: 'var(--primary)', display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
              <Cpu size={15} /> Live Python DSA Execution:
            </span>
            {dsaMetrics.search && (
              <span>
                <strong>{dsaMetrics.search.algorithm}</strong>: {dsaMetrics.search.comparisons} comparisons ({dsaMetrics.search.complexity.average} avg)
              </span>
            )}
            {dsaMetrics.sort && (
              <span>
                <strong>{dsaMetrics.sort.algorithm}</strong> ({dsaMetrics.sort.sort_by}): {dsaMetrics.sort.comparisons} comparisons ({dsaMetrics.sort.complexity.average} avg)
              </span>
            )}
          </div>
        )}
      </div>

      {error && <div className="card" style={{ borderColor: '#FECACA', color: 'var(--danger)' }}>{error}</div>}

      {loading ? (
        <div className="card">Running search &amp; sort algorithms...</div>
      ) : courses.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '40px' }}>
          <p style={{ margin: '0 0 10px', fontWeight: 600 }}>No matching courses found</p>
          <p style={{ margin: '0 0 14px', color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            {searchAlgo === 'binary'
              ? 'Note: Binary Search matches course title prefixes in sorted order. Try Linear Search for keyword matching across descriptions.'
              : 'Try clearing your filters or searching a different keyword.'}
          </p>
          <button className="btn btn-secondary" onClick={() => { setQuery(''); setCategory('All'); }}>
            Reset Filters
          </button>
        </div>
      ) : (
        <div className="grid-3">
          {courses.map((course) => (
            <CourseCard key={course.id} course={course} onSelect={onSelectCourse} />
          ))}
        </div>
      )}
    </div>
  );
}
