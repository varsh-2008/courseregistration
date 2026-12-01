"""SQLite Database Initialization and Seeding for CourseHub."""

import os
import sqlite3
from datetime import datetime, timezone
from werkzeug.security import generate_password_hash

DB_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "coursehub.db")


def get_connection() -> sqlite3.Connection:
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON;")
    return conn


def init_db() -> None:
    conn = get_connection()
    cursor = conn.cursor()

    cursor.executescript(
        """
        CREATE TABLE IF NOT EXISTS users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            email TEXT NOT NULL UNIQUE,
            password_hash TEXT NOT NULL,
            role TEXT NOT NULL DEFAULT 'student' CHECK (role IN ('student', 'admin')),
            created_at TEXT NOT NULL
        );

        CREATE TABLE IF NOT EXISTS courses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            description TEXT NOT NULL,
            instructor TEXT NOT NULL,
            category TEXT NOT NULL,
            duration TEXT NOT NULL,
            difficulty TEXT NOT NULL CHECK (difficulty IN ('Beginner', 'Intermediate', 'Advanced')),
            price REAL NOT NULL DEFAULT 0.0,
            rating REAL NOT NULL DEFAULT 4.5,
            enrolled_count INTEGER NOT NULL DEFAULT 0,
            capacity INTEGER NOT NULL DEFAULT 50,
            modules_count INTEGER NOT NULL DEFAULT 8,
            image_color TEXT NOT NULL DEFAULT '#2563EB',
            created_at TEXT NOT NULL
        );

        CREATE TABLE IF NOT EXISTS enrollments (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            course_id INTEGER NOT NULL,
            enrolled_at TEXT NOT NULL,
            progress INTEGER NOT NULL DEFAULT 0 CHECK (progress >= 0 AND progress <= 100),
            is_completed INTEGER NOT NULL DEFAULT 0,
            UNIQUE(user_id, course_id),
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
        );

        CREATE TABLE IF NOT EXISTS waitlists (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            course_id INTEGER NOT NULL,
            joined_at TEXT NOT NULL,
            UNIQUE(user_id, course_id),
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
        );

        CREATE TABLE IF NOT EXISTS completed_courses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            course_id INTEGER NOT NULL,
            completed_at TEXT NOT NULL,
            UNIQUE(user_id, course_id),
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
        );

        CREATE TABLE IF NOT EXISTS viewed_courses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            course_id INTEGER NOT NULL,
            viewed_at TEXT NOT NULL,
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
        );

        CREATE INDEX IF NOT EXISTS idx_courses_category ON courses(category);
        CREATE INDEX IF NOT EXISTS idx_courses_title ON courses(title);
        CREATE INDEX IF NOT EXISTS idx_enrollments_user ON enrollments(user_id);
        CREATE INDEX IF NOT EXISTS idx_enrollments_course ON enrollments(course_id);
        CREATE INDEX IF NOT EXISTS idx_waitlists_course ON waitlists(course_id, id);
        CREATE INDEX IF NOT EXISTS idx_viewed_user ON viewed_courses(user_id, id);
        """
    )

    now = datetime.now(timezone.utc).isoformat()

    # Seed default Admin and Demo Student if users table is empty
    user_count = cursor.execute("SELECT COUNT(*) FROM users").fetchone()[0]
    if user_count == 0:
        cursor.execute(
            "INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?, ?, ?, ?, ?)",
            ("CourseHub Admin", "admin@coursehub.edu", generate_password_hash("Admin@123"), "admin", now),
        )
        cursor.execute(
            "INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?, ?, ?, ?, ?)",
            ("Alex Rivera", "alex@coursehub.edu", generate_password_hash("Student@123"), "student", now),
        )
        cursor.execute(
            "INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?, ?, ?, ?, ?)",
            ("Priya Nair", "priya@coursehub.edu", generate_password_hash("Student@123"), "student", now),
        )

    # Seed 14 realistic courses across all 7 requested categories
    course_count = cursor.execute("SELECT COUNT(*) FROM courses").fetchone()[0]
    if course_count == 0:
        sample_courses = [
            (
                "Python Programming & Data Structures",
                "Master Python fundamentals, lists, dictionaries, sets, stacks, queues, recursion, and algorithm analysis with hands-on projects.",
                "Dr. Elena Vance",
                "Python",
                "8 Weeks",
                "Beginner",
                0.0,
                4.9,
                1420,
                1500,
                12,
                "#2563EB",
                now,
            ),
            (
                "Flask REST APIs & Backend Engineering",
                "Build production-grade REST APIs using Python Flask, SQLite schemas, session authentication, and modular blueprint architecture.",
                "Marcus Chen",
                "Python",
                "6 Weeks",
                "Intermediate",
                0.0,
                4.8,
                890,
                950,
                9,
                "#1D4ED8",
                now,
            ),
            (
                "Java Object-Oriented Systems",
                "Deep dive into Java classes, interfaces, generics, collections framework, exception handling, and clean software design.",
                "Prof. David Kim",
                "Java",
                "10 Weeks",
                "Beginner",
                0.0,
                4.7,
                1105,
                1200,
                14,
                "#0284C7",
                now,
            ),
            (
                "Spring Boot Microservices Architecture",
                "Design scalable Java enterprise services with Spring Boot, REST controllers, JPA persistence, and automated testing.",
                "Sophia Patel",
                "Java",
                "8 Weeks",
                "Advanced",
                29.0,
                4.8,
                640,
                700,
                11,
                "#0369A1",
                now,
            ),
            (
                "Modern React & Vite Frontend Studio",
                "Create fast, accessible single-page applications with React hooks, component composition, CSS architecture, and Fetch API integration.",
                "Liam O'Connor",
                "Web Development",
                "7 Weeks",
                "Beginner",
                0.0,
                4.9,
                1680,
                1800,
                10,
                "#2563EB",
                now,
            ),
            (
                "Full-Stack Web Systems & Accessibility",
                "Connect responsive web interfaces to RESTful backends with semantic HTML, modern CSS grids, and secure state management.",
                "Hannah Brooks",
                "Web Development",
                "9 Weeks",
                "Intermediate",
                0.0,
                4.7,
                760,
                800,
                12,
                "#3B82F6",
                now,
            ),
            (
                "Applied Machine Learning with Python",
                "Explore supervised and unsupervised learning, regression, decision trees, model evaluation, and feature engineering.",
                "Dr. Arjun Mehta",
                "AI and Machine Learning",
                "10 Weeks",
                "Intermediate",
                0.0,
                4.9,
                1310,
                1350,
                15,
                "#1E40AF",
                now,
            ),
            (
                "Neural Networks & Deep Learning Lab",
                "Understand backpropagation, convolutional networks, sequence modeling, and optimization techniques from first principles.",
                "Dr. Clara Rossi",
                "AI and Machine Learning",
                "12 Weeks",
                "Advanced",
                39.0,
                4.8,
                50,
                50,  # Full capacity so Waitlist Queue can be tested immediately!
                16,
                "#1D4ED8",
                now,
            ),
            (
                "Data Science Foundations & Visualization",
                "Clean, analyze, and present real-world datasets using statistical reasoning, exploratory workflows, and clear visual storytelling.",
                "Nadia Al-Mansoor",
                "Data Science",
                "6 Weeks",
                "Beginner",
                0.0,
                4.8,
                980,
                1000,
                8,
                "#0EA5E9",
                now,
            ),
            (
                "Statistical Inference & Predictive Modeling",
                "Master hypothesis testing, confidence intervals, A/B experimentation, and time-series forecasting for data teams.",
                "Prof. Robert Klein",
                "Data Science",
                "8 Weeks",
                "Intermediate",
                0.0,
                4.6,
                540,
                600,
                10,
                "#0284C7",
                now,
            ),
            (
                "SQLite & Relational Database Design",
                "Learn normalization, entity-relationship modeling, primary and foreign keys, B-tree indexes, and query optimization.",
                "Grace Tan",
                "Database",
                "5 Weeks",
                "Beginner",
                0.0,
                4.9,
                1210,
                1250,
                8,
                "#2563EB",
                now,
            ),
            (
                "Distributed Databases & Indexing Internals",
                "Examine ACID transactions, write-ahead logs, concurrency control, partitioning, and replication strategies.",
                "Victor Alvarez",
                "Database",
                "9 Weeks",
                "Advanced",
                24.0,
                4.7,
                415,
                500,
                12,
                "#1E3A8A",
                now,
            ),
            (
                "Cybersecurity Fundamentals & Defense",
                "Understand threat modeling, network security, password hashing, OWASP Top 10 protections, and secure coding habits.",
                "Maya Lin",
                "Cybersecurity",
                "7 Weeks",
                "Beginner",
                0.0,
                4.9,
                1095,
                1150,
                10,
                "#1D4ED8",
                now,
            ),
            (
                "Applied Cryptography & Network Security",
                "Study symmetric and asymmetric encryption, TLS handshakes, digital signatures, and authentication protocols.",
                "Samuel Adeyemi",
                "Cybersecurity",
                "8 Weeks",
                "Intermediate",
                0.0,
                4.8,
                40,
                40,  # Full capacity for Waitlist Queue demonstration
                11,
                "#0369A1",
                now,
            ),
        ]
        cursor.executemany(
            """
            INSERT INTO courses (
                title, description, instructor, category, duration, difficulty,
                price, rating, enrolled_count, capacity, modules_count, image_color, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            sample_courses,
        )

    conn.commit()
    conn.close()
