# CourseHub — Online Course Registration and Enrollment System

A complete Python Data Structures & Algorithms (DSA) mini-project built with **React.js + Vite**, **Python Flask REST API**, and **SQLite**.

## Features
- **Landing Page & Course Catalog**: 14 seeded courses across Python, Java, Web Development, AI & Machine Learning, Data Science, Database, and Cybersecurity.
- **Student Authentication**: Registration and Login backed by SQLite and Werkzeug password hashing (`scrypt`/`pbkdf2`) with Flask session cookies.
- **Enrollment & Waitlist System**: Duplicate prevention (`Set`), capacity limits, automatic **FIFO Waitlist Queue** promotion when seats open, learning progress tracking, completion badges, and **LIFO Stack Undo** for cancellations.
- **Real Python DSA Implementations (`backend/algorithms/`)**:
  - `CourseList` (List)
  - `CourseHashMap` (Dictionary / Hash Map)
  - `EnrollmentSet` & `CategorySet` (Set)
  - `WaitlistQueue` (Queue via `collections.deque`)
  - `HistoryStack` (Stack for Recently Viewed & Undo)
  - `linear_search_courses` & `binary_search_course_by_title` (Linear & Binary Search)
  - `bubble_sort_courses` & `merge_sort_courses` (Bubble & Merge Sort)
- **DSA Explorer Page**: Interactive playgrounds and Big-O complexity tables.
- **Admin Dashboard**: Analytics, Course CRUD, Capacity management, Enrollment list, and Waitlist Queue processing.

## Default Login Credentials
- **Student Demo**: `alex@coursehub.edu` / `Student@123`
- **Admin Demo**: `admin@coursehub.edu` / `Admin@123`

## Quick Start on Windows
1. Install **Python 3.10+** and **Node.js 18+**.
2. Double-click **`setup.bat`** (or run it in Command Prompt).
3. Double-click **`run.bat`** to start both the Flask backend (`http://127.0.0.1:5000`) and Vite React frontend (`http://localhost:5173`).

## Manual Setup (Cross-Platform)
### 1. Backend
```bash
cd backend
python -m venv venv
# Windows: venv\Scripts\activate  |  macOS/Linux: source venv/bin/activate
pip install -r requirements.txt
python app.py
```

### 2. Frontend
```bash
cd frontend
npm install
npm run dev
```
