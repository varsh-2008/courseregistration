import React, { useEffect, useState } from 'react';
import { Code2, Play, Layers, ArrowRightLeft } from 'lucide-react';
import { api } from '../services/api.js';

export default function DsaExplorerPage({ addToast }) {
  const [overview, setOverview] = useState([]);
  const [searchQuery, setSearchQuery] = useState('Python');
  const [searchAlgo, setSearchAlgo] = useState('binary');
  const [searchResult, setSearchResult] = useState(null);

  const [sortBy, setSortBy] = useState('rating');
  const [sortAlgo, setSortAlgo] = useState('merge');
  const [sortResult, setSortResult] = useState(null);

  const [queueItems, setQueueItems] = useState(['Alex Rivera', 'Priya Nair', 'Jordan Lee']);
  const [queueInput, setQueueInput] = useState('Sam Patel');
  const [queueNote, setQueueNote] = useState('FIFO Queue ready.');

  const [stackItems, setStackItems] = useState(['Python Programming', 'SQLite Design']);
  const [stackInput, setStackInput] = useState('Applied Machine Learning');
  const [stackNote, setStackNote] = useState('LIFO Stack ready.');

  const [setItems, setSetItems] = useState(['CS101', 'PY201', 'DB301']);
  const [setInput, setSetInput] = useState('CS101');
  const [setNote, setSetNote] = useState('Try adding duplicate CS101 to observe O(1) rejection.');

  const [mapKey, setMapKey] = useState('1');
  const [mapResult, setMapResult] = useState(null);

  useEffect(() => {
    api.dsaOverview().then((res) => setOverview(res.structures_and_algorithms || [])).catch(() => {});
    runSearchDemo('Python', 'binary');
    runSortDemo('rating', 'merge');
    runMapDemo('1');
  }, []);

  const runSearchDemo = async (q = searchQuery, algo = searchAlgo) => {
    try {
      const res = await api.dsaSearchDemo(q, algo);
      setSearchResult(res);
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const runSortDemo = async (field = sortBy, algo = sortAlgo) => {
    try {
      const res = await api.dsaSortDemo(field, algo, field !== 'title');
      setSortResult(res);
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const runQueue = async (action) => {
    try {
      const res = await api.dsaStructureDemo('queue', action, queueInput, queueItems);
      setQueueItems(res.items || []);
      setQueueNote(res.note);
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const runStack = async (action) => {
    try {
      // Send bottom-to-top to backend
      const bottomToTop = [...stackItems].reverse();
      const res = await api.dsaStructureDemo('stack', action, stackInput, bottomToTop);
      setStackItems(res.items_top_first || []);
      setStackNote(res.note);
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const runSet = async (action) => {
    try {
      const res = await api.dsaStructureDemo('set', action, setInput, setItems);
      setSetItems(res.items || []);
      setSetNote(res.note);
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const runMapDemo = async (key = mapKey) => {
    try {
      const res = await api.dsaStructureDemo('dictionary', 'inspect', key);
      setMapResult(res);
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '28px' }}>
      <div>
        <span className="badge badge-blue"><Code2 size={13} /> Python DSA Engine</span>
        <h1 style={{ margin: '8px 0 6px', fontSize: '1.75rem' }}>Data Structures &amp; Algorithms Explorer</h1>
        <p style={{ margin: 0, color: 'var(--text-muted)' }}>
          Every search, sort, duplicate check, waitlist queue, and undo action in CourseHub runs on real Python DSA modules.
        </p>
      </div>

      {/* Complexity Table */}
      <section>
        <h2 style={{ margin: '0 0 12px', fontSize: '1.25rem' }}>Time &amp; Space Complexity Reference</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Structure / Algorithm</th>
                <th>How It Works &amp; Usage in CourseHub</th>
                <th>Best</th>
                <th>Average</th>
                <th>Worst</th>
                <th>Space</th>
              </tr>
            </thead>
            <tbody>
              {overview.map((item) => (
                <tr key={item.id}>
                  <td>
                    <div style={{ fontWeight: 700 }}>{item.name}</div>
                    <span className="badge badge-slate" style={{ marginTop: '4px' }}>{item.category}</span>
                  </td>
                  <td style={{ maxWidth: '380px' }}>
                    <div>{item.how_it_works}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--primary)', marginTop: '4px' }}>
                      Used for: {item.used_in_coursehub}
                    </div>
                  </td>
                  <td className="mono">{item.best}</td>
                  <td className="mono">{item.average}</td>
                  <td className="mono">{item.worst}</td>
                  <td className="mono">{item.space}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      {/* Interactive Search & Sort Demos */}
      <section className="grid-2">
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <h3 style={{ margin: 0 }}>Searching Demo (Linear vs Binary Search)</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <input className="input" value={searchQuery} onChange={(e) => setSearchQuery(e.target.value)} placeholder="Title or prefix..." />
            <select className="select" value={searchAlgo} onChange={(e) => setSearchAlgo(e.target.value)} style={{ maxWidth: '170px' }}>
              <option value="binary">Binary Search</option>
              <option value="linear">Linear Search</option>
            </select>
            <button className="btn btn-primary" onClick={() => runSearchDemo()}>
              <Play size={14} /> Run
            </button>
          </div>
          {searchResult && (
            <div style={{ background: 'var(--surface)', padding: '12px', borderRadius: '8px', fontSize: '0.84rem' }}>
              <div style={{ fontWeight: 700, marginBottom: '6px' }}>
                {searchResult.selected.algorithm}: {searchResult.selected.comparisons} comparisons (vs Linear: {searchResult.comparison.linear_comparisons}, Binary: {searchResult.comparison.binary_comparisons})
              </div>
              <div style={{ marginBottom: '6px' }}>Matches: {searchResult.selected.results.map((c) => c.title).join(', ') || 'None'}</div>
              <div className="mono" style={{ fontSize: '0.78rem', color: 'var(--text-muted)', maxHeight: '140px', overflowY: 'auto' }}>
                {searchResult.selected.steps.map((st) => (
                  <div key={st.step}>
                    Step {st.step}: {st.decision ? `low=${st.low}, mid=${st.mid} (${st.mid_title}), high=${st.high} -> ${st.decision}` : `idx=${st.index} (${st.title}) matched=${String(st.matched)}`}
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <h3 style={{ margin: 0 }}>Sorting Demo (Bubble Sort vs Merge Sort)</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <select className="select" value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
              <option value="title">By Title</option>
              <option value="rating">By Rating</option>
              <option value="popularity">By Popularity</option>
            </select>
            <select className="select" value={sortAlgo} onChange={(e) => setSortAlgo(e.target.value)}>
              <option value="merge">Merge Sort</option>
              <option value="bubble">Bubble Sort</option>
            </select>
            <button className="btn btn-primary" onClick={() => runSortDemo()}>
              <ArrowRightLeft size={14} /> Sort
            </button>
          </div>
          {sortResult && (
            <div style={{ background: 'var(--surface)', padding: '12px', borderRadius: '8px', fontSize: '0.84rem' }}>
              <div style={{ fontWeight: 700, marginBottom: '6px' }}>
                {sortResult.selected.algorithm}: {sortResult.selected.comparisons} comparisons
              </div>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '8px' }}>
                Comparison — Bubble Sort: {sortResult.comparison.bubble_comparisons} comps, {sortResult.comparison.bubble_swaps} swaps | Merge Sort: {sortResult.comparison.merge_comparisons} comps, {sortResult.comparison.merge_operations} merges
              </div>
              <ol style={{ margin: 0, paddingLeft: '18px' }}>
                {sortResult.selected.results.slice(0, 5).map((c) => (
                  <li key={c.id}>{c.title} ({c.rating}★, {c.enrolled_count} students)</li>
                ))}
              </ol>
            </div>
          )}
        </div>
      </section>

      {/* Interactive Data Structures Playgrounds */}
      <section className="grid-2">
        {/* Queue */}
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <h3 style={{ margin: 0 }}><Layers size={16} /> Waitlist Queue (FIFO)</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <input className="input" value={queueInput} onChange={(e) => setQueueInput(e.target.value)} placeholder="Student name" />
            <button className="btn btn-primary btn-sm" onClick={() => runQueue('enqueue')}>Enqueue</button>
            <button className="btn btn-secondary btn-sm" onClick={() => runQueue('dequeue')}>Dequeue</button>
          </div>
          <div className="badge badge-blue">{queueNote}</div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
            {queueItems.map((item, idx) => (
              <span key={`${item}-${idx}`} className="badge badge-slate">#{idx + 1} {item}</span>
            ))}
          </div>
        </div>

        {/* Stack */}
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <h3 style={{ margin: 0 }}>History &amp; Undo Stack (LIFO)</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <input className="input" value={stackInput} onChange={(e) => setStackInput(e.target.value)} placeholder="Course title" />
            <button className="btn btn-primary btn-sm" onClick={() => runStack('push')}>Push</button>
            <button className="btn btn-secondary btn-sm" onClick={() => runStack('pop')}>Pop</button>
          </div>
          <div className="badge badge-blue">{stackNote}</div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
            {stackItems.map((item, idx) => (
              <span key={`${item}-${idx}`} className="badge badge-slate">{idx === 0 ? 'TOP: ' : ''}{item}</span>
            ))}
          </div>
        </div>

        {/* Set */}
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <h3 style={{ margin: 0 }}>Duplicate-Prevention Set</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <input className="input" value={setInput} onChange={(e) => setSetInput(e.target.value)} placeholder="Course code" />
            <button className="btn btn-primary btn-sm" onClick={() => runSet('add')}>Add to Set</button>
          </div>
          <div className="badge badge-amber">{setNote}</div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
            {setItems.map((item) => (
              <span key={item} className="badge badge-green">{item}</span>
            ))}
          </div>
        </div>

        {/* Dictionary / HashMap */}
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <h3 style={{ margin: 0 }}>Course Hash Map (Dictionary O(1))</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <input className="input" type="number" min="1" value={mapKey} onChange={(e) => setMapKey(e.target.value)} placeholder="Course ID" />
            <button className="btn btn-primary btn-sm" onClick={() => runMapDemo(mapKey)}>Lookup Key</button>
          </div>
          {mapResult && (
            <div style={{ background: 'var(--surface)', padding: '10px', borderRadius: '8px', fontSize: '0.84rem' }}>
              <div style={{ fontWeight: 600 }}>{mapResult.note}</div>
              {mapResult.lookup_result ? (
                <div style={{ marginTop: '4px' }}>
                  <strong>{mapResult.lookup_result.title}</strong> — {mapResult.lookup_result.instructor} ({mapResult.lookup_result.category})
                </div>
              ) : (
                <div style={{ marginTop: '4px', color: 'var(--danger)' }}>Key not found in Hash Map.</div>
              )}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
