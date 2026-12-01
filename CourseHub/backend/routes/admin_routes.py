"""Admin Dashboard routes: Analytics, Course CRUD, Capacity, Enrollments & Waitlists."""

from datetime import datetime, timezone
from flask import Blueprint, jsonify, request

from database import get_connection
from models import serialize_course
from routes.auth_routes import admin_required
from routes.enrollment_routes import _promote_next_waitlisted_student

admin_bp = Blueprint("admin", __name__, url_prefix="/api/admin")


@admin_bp.get("/analytics")
@admin_required
def get_analytics():
    conn = get_connection()
    try:
        total_students = conn.execute("SELECT COUNT(*) FROM users WHERE role = 'student'").fetchone()[0]
        total_courses = conn.execute("SELECT COUNT(*) FROM courses").fetchone()[0]
        total_enrollments = conn.execute("SELECT COUNT(*) FROM enrollments").fetchone()[0]
        total_completed = conn.execute("SELECT COUNT(*) FROM completed_courses").fetchone()[0]
        total_waitlisted = conn.execute("SELECT COUNT(*) FROM waitlists").fetchone()[0]

        enrollments_rows = conn.execute(
            """
            SELECT e.id, e.enrolled_at, e.progress, e.is_completed,
                   u.id AS user_id, u.name AS student_name, u.email AS student_email,
                   c.id AS course_id, c.title AS course_title, c.category
            FROM enrollments e
            JOIN users u ON u.id = e.user_id
            JOIN courses c ON c.id = e.course_id
            ORDER BY e.enrolled_at DESC
            """
        ).fetchall()

        waitlist_rows = conn.execute(
            """
            SELECT w.id, w.joined_at, w.course_id, w.user_id,
                   u.name AS student_name, u.email AS student_email,
                   c.title AS course_title, c.enrolled_count, c.capacity
            FROM waitlists w
            JOIN users u ON u.id = w.user_id
            JOIN courses c ON c.id = w.course_id
            ORDER BY w.course_id ASC, w.id ASC
            """
        ).fetchall()

        course_rows = conn.execute("SELECT * FROM courses ORDER BY id DESC").fetchall()

        return jsonify({
            "analytics": {
                "total_students": total_students,
                "total_courses": total_courses,
                "total_enrollments": total_enrollments,
                "total_completed": total_completed,
                "total_waitlisted": total_waitlisted,
            },
            "courses": [serialize_course(r) for r in course_rows],
            "enrollments": [dict(r) for r in enrollments_rows],
            "waitlists": [dict(r) for r in waitlist_rows],
        }), 200
    finally:
        conn.close()


@admin_bp.post("/courses")
@admin_required
def create_course():
    data = request.get_json(silent=True) or {}
    title = str(data.get("title", "")).strip()
    description = str(data.get("description", "")).strip()
    instructor = str(data.get("instructor", "")).strip()
    category = str(data.get("category", "")).strip()
    duration = str(data.get("duration", "6 Weeks")).strip()
    difficulty = str(data.get("difficulty", "Beginner")).strip()

    if not title or not description or not instructor or not category:
        return jsonify({"error": "Title, description, instructor, and category are required."}), 400
    if difficulty not in ("Beginner", "Intermediate", "Advanced"):
        difficulty = "Beginner"

    try:
        price = max(0.0, float(data.get("price", 0.0)))
        rating = max(1.0, min(5.0, float(data.get("rating", 4.7))))
        capacity = max(1, int(data.get("capacity", 50)))
        modules_count = max(1, int(data.get("modules_count", 8)))
    except (ValueError, TypeError):
        return jsonify({"error": "Invalid numeric values for price, rating, capacity, or modules."}), 400

    now = datetime.now(timezone.utc).isoformat()
    conn = get_connection()
    try:
        cur = conn.execute(
            """
            INSERT INTO courses (
                title, description, instructor, category, duration, difficulty,
                price, rating, enrolled_count, capacity, modules_count, image_color, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, '#2563EB', ?)
            """,
            (title, description, instructor, category, duration, difficulty, price, rating, capacity, modules_count, now),
        )
        conn.commit()
        row = conn.execute("SELECT * FROM courses WHERE id = ?", (cur.lastrowid,)).fetchone()
        return jsonify({"message": "Course created.", "course": serialize_course(row)}), 201
    finally:
        conn.close()


@admin_bp.put("/courses/<int:course_id>")
@admin_required
def update_course(course_id: int):
    data = request.get_json(silent=True) or {}
    conn = get_connection()
    try:
        existing = conn.execute("SELECT * FROM courses WHERE id = ?", (course_id,)).fetchone()
        if existing is None:
            return jsonify({"error": "Course not found."}), 404

        title = str(data.get("title", existing["title"])).strip()
        description = str(data.get("description", existing["description"])).strip()
        instructor = str(data.get("instructor", existing["instructor"])).strip()
        category = str(data.get("category", existing["category"])).strip()
        duration = str(data.get("duration", existing["duration"])).strip()
        difficulty = str(data.get("difficulty", existing["difficulty"])).strip()
        if difficulty not in ("Beginner", "Intermediate", "Advanced"):
            difficulty = existing["difficulty"]

        price = max(0.0, float(data.get("price", existing["price"])))
        rating = max(1.0, min(5.0, float(data.get("rating", existing["rating"]))))
        capacity = max(int(existing["enrolled_count"]), int(data.get("capacity", existing["capacity"])))
        modules_count = max(1, int(data.get("modules_count", existing["modules_count"])))

        conn.execute(
            """
            UPDATE courses
            SET title = ?, description = ?, instructor = ?, category = ?, duration = ?,
                difficulty = ?, price = ?, rating = ?, capacity = ?, modules_count = ?
            WHERE id = ?
            """,
            (title, description, instructor, category, duration, difficulty, price, rating, capacity, modules_count, course_id),
        )

        # Auto-promote from FIFO Waitlist Queue if capacity was increased
        promoted_list = []
        current_enrolled = int(existing["enrolled_count"])
        while current_enrolled < capacity:
            promoted = _promote_next_waitlisted_student(conn, course_id)
            if not promoted:
                break
            promoted_list.append(promoted)
            current_enrolled += 1

        conn.commit()
        updated = conn.execute("SELECT * FROM courses WHERE id = ?", (course_id,)).fetchone()
        return jsonify({
            "message": "Course updated.",
            "course": serialize_course(updated),
            "promoted_from_waitlist": promoted_list,
        }), 200
    finally:
        conn.close()


@admin_bp.delete("/courses/<int:course_id>")
@admin_required
def delete_course(course_id: int):
    conn = get_connection()
    try:
        cur = conn.execute("DELETE FROM courses WHERE id = ?", (course_id,))
        conn.commit()
        if cur.rowcount == 0:
            return jsonify({"error": "Course not found."}), 404
        return jsonify({"message": "Course deleted."}), 200
    finally:
        conn.close()


@admin_bp.post("/waitlists/process/<int:course_id>")
@admin_required
def process_waitlist(course_id: int):
    conn = get_connection()
    try:
        course = conn.execute("SELECT * FROM courses WHERE id = ?", (course_id,)).fetchone()
        if course is None:
            return jsonify({"error": "Course not found."}), 404

        if int(course["enrolled_count"]) >= int(course["capacity"]):
            # Expand capacity by 1 so admin can admit the next waitlisted student
            conn.execute("UPDATE courses SET capacity = capacity + 1 WHERE id = ?", (course_id,))

        promoted = _promote_next_waitlisted_student(conn, course_id)
        if not promoted:
            conn.rollback()
            return jsonify({"error": "Waitlist queue is empty for this course."}), 404
        conn.commit()
        return jsonify({"message": f"Promoted {promoted['name']} from waitlist queue.", "promoted": promoted}), 200
    finally:
        conn.close()
