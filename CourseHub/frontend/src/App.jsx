import React, { useEffect, useState } from 'react';
import {
  Home,
  BookOpen,
  LayoutDashboard,
  GraduationCap,
  Code2,
  Shield,
  LogOut,
  LogIn,
  Menu,
  X,
} from 'lucide-react';
import { api } from './services/api.js';
import ToastContainer from './components/ToastContainer.jsx';
import LandingPage from './pages/LandingPage.jsx';
import LoginRegisterPage from './pages/LoginRegisterPage.jsx';
import StudentDashboardPage from './pages/StudentDashboardPage.jsx';
import CatalogPage from './pages/CatalogPage.jsx';
import CourseDetailPage from './pages/CourseDetailPage.jsx';
import MyCoursesPage from './pages/MyCoursesPage.jsx';
import DsaExplorerPage from './pages/DsaExplorerPage.jsx';
import AdminDashboardPage from './pages/AdminDashboardPage.jsx';

export default function App() {
  const [page, setPage] = useState('landing');
  const [selectedCourseId, setSelectedCourseId] = useState(null);
  const [catalogQuery, setCatalogQuery] = useState('');
  const [catalogCategory, setCatalogCategory] = useState('All');

  const [user, setUser] = useState(null);
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [stats, setStats] = useState({});
  const [toasts, setToasts] = useState([]);
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const addToast = (message, type = 'info') => {
    const id = Date.now() + Math.random();
    setToasts((prev) => [...prev, { id, message, type }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 3500);
  };

  const loadInitialData = () => {
    api.me().then((res) => setUser(res.user)).catch(() => {});
    api
      .listCourses()
      .then((res) => {
        setCourses(res.courses || []);
        setCategories(res.categories || []);
        setStats(res.stats || {});
      })
      .catch(() => {});
  };

  useEffect(() => {
    loadInitialData();
  }, []);

  const navigateTo = (target) => {
    setPage(target);
    setSidebarOpen(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const openCourse = (courseId) => {
    setSelectedCourseId(courseId);
    navigateTo('course-detail');
  };

  const handleLogout = async () => {
    try {
      await api.logout();
      setUser(null);
      addToast('Logged out successfully.', 'success');
      navigateTo('landing');
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const navItems = [
    { id: 'landing', label: 'Home', icon: Home },
    { id: 'catalog', label: 'Course Catalog', icon: BookOpen },
    ...(user
      ? [
          { id: 'dashboard', label: 'Student Dashboard', icon: LayoutDashboard },
          { id: 'my-courses', label: 'My Enrollments', icon: GraduationCap },
        ]
      : []),
    { id: 'dsa', label: 'DSA Explorer', icon: Code2 },
    { id: 'admin', label: 'Admin Panel', icon: Shield },
  ];

  return (
    <div className="app-shell">
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div>
          <div className="brand" onClick={() => navigateTo('landing')}>
            <div className="brand-mark">CH</div>
            <div>
              <div className="brand-title">CourseHub</div>
              <div style={{ fontSize: '0.72rem', color: 'var(--text-subtle)' }}>DSA Enrollment System</div>
            </div>
          </div>

          <nav className="nav-group">
            {navItems.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  className={`nav-item ${page === item.id ? 'active' : ''}`}
                  onClick={() => navigateTo(item.id)}
                >
                  <Icon size={18} />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        <div style={{ borderTop: '1px solid var(--border)', paddingTop: '14px' }}>
          {user ? (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
              <div style={{ padding: '4px 8px' }}>
                <div style={{ fontSize: '0.88rem', fontWeight: 700 }}>{user.name}</div>
                <div style={{ fontSize: '0.76rem', color: 'var(--text-subtle)' }}>{user.email}</div>
                <span className="badge badge-blue" style={{ marginTop: '4px' }}>{user.role}</span>
              </div>
              <button className="btn btn-secondary btn-sm" onClick={handleLogout}>
                <LogOut size={15} /> Sign Out
              </button>
            </div>
          ) : (
            <button className="btn btn-primary" style={{ width: '100%' }} onClick={() => navigateTo('auth')}>
              <LogIn size={16} /> Sign In / Register
            </button>
          )}
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <button
              className="btn btn-secondary btn-sm mobile-menu-btn"
              onClick={() => setSidebarOpen(!sidebarOpen)}
              aria-label="Toggle Menu"
            >
              {sidebarOpen ? <X size={18} /> : <Menu size={18} />}
            </button>
            <span style={{ fontWeight: 700, fontSize: '0.96rem' }}>
              {navItems.find((n) => n.id === page)?.label || 'CourseHub'}
            </span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            {user ? (
              <button className="btn btn-soft btn-sm" onClick={() => navigateTo('dashboard')}>
                {user.name}
              </button>
            ) : (
              <button className="btn btn-primary btn-sm" onClick={() => navigateTo('auth')}>
                Login / Register
              </button>
            )}
          </div>
        </header>

        <main className="page-content">
          {page === 'landing' && (
            <LandingPage
              courses={courses}
              categories={categories}
              stats={stats}
              user={user}
              onNavigate={navigateTo}
              onSearchSubmit={(q) => {
                setCatalogQuery(q);
                setCatalogCategory('All');
                navigateTo('catalog');
              }}
              onSelectCategory={(cat) => {
                setCatalogCategory(cat);
                setCatalogQuery('');
                navigateTo('catalog');
              }}
              onSelectCourse={openCourse}
            />
          )}

          {page === 'auth' && (
            <LoginRegisterPage
              onAuthSuccess={(loggedInUser) => {
                setUser(loggedInUser);
                loadInitialData();
                navigateTo(loggedInUser.role === 'admin' ? 'admin' : 'dashboard');
              }}
              addToast={addToast}
            />
          )}

          {page === 'dashboard' && user && (
            <StudentDashboardPage user={user} onNavigate={navigateTo} onSelectCourse={openCourse} />
          )}

          {page === 'catalog' && (
            <CatalogPage
              initialQuery={catalogQuery}
              initialCategory={catalogCategory}
              onSelectCourse={openCourse}
            />
          )}

          {page === 'course-detail' && selectedCourseId && (
            <CourseDetailPage
              courseId={selectedCourseId}
              user={user}
              onBack={() => navigateTo('catalog')}
              onRequireAuth={() => navigateTo('auth')}
              addToast={addToast}
            />
          )}

          {page === 'my-courses' && user && (
            <MyCoursesPage onSelectCourse={openCourse} onNavigate={navigateTo} addToast={addToast} />
          )}

          {page === 'dsa' && <DsaExplorerPage addToast={addToast} />}

          {page === 'admin' && (
            <AdminDashboardPage user={user} onNavigate={navigateTo} addToast={addToast} />
          )}
        </main>
      </div>

      <ToastContainer
        toasts={toasts}
        onDismiss={(id) => setToasts((prev) => prev.filter((t) => t.id !== id))}
      />
    </div>
  );
}
