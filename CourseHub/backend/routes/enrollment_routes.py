"""Enrollment, Progress Tracking, Stack Undo, and Waitlist Queue routes for CourseHub."""

from datetime import datetime, timezone
from flask import Blueprint, jsonify, request, session

from algorithms.data_structures import (
    CourseHashMap,
    EnrollmentSet,
    HistoryStack,
    WaitlistQueue,
)
from database import get_connection
from models import serialize_course
from routes.auth_routes import login_required

enrollment_bp = Blueprint("enrollments", __name__, url_prefix="/api")


def _promote_next_waitlisted_student(conn, course_id: int):
    """Use FIFO WaitlistQueue to promote the earliest waiting student when a seat frees up."""
    rows = conn.execute(
        "SELECT id, user_id, joined_at FROM waitlists WHERE course_id = ? ORDER BY id ASC",
        (course_id,),
    ).fetchall()
    if not rows:
        return None

    queue = WaitlistQueue([dict(r) for r in rows])
    next_entry = queue.dequeue()
    if not next_entry:
        return None

    now = datetime.now(timezone.utc).isoformat()
    conn.execute("DELETE FROM waitlists WHERE id = ?", (next_entry["id"],))
    conn.execute(
        "INSERT OR IGNORE INTO enrollments (user_id, course_id, enrolled_at, progress, is_completed) VALUES (?, ?, ?, 0, 0)",
        (next_entry["user_id"], course_id, now),
    )
    conn.execute(
        "UPDATE courses SET enrolled_count = enrolled_count + 1 WHERE id = ?",
        (course_id,),
    )
    user_row = conn.execute("SELECT name, email FROM users WHERE id = ?", (next_entry["user_id"],)).fetchone()
    return {
        "user_id": next_entry["user_id"],
        "name": user_row["name"] if user_row else "Student",
        "email": user_row["email"] if user_row else "",
    }


@enrollment_bp.post("/enroll")
@login_required
def enroll_in_course():
    data = request.get_json(silent=True) or {}
    course_id = data.get("course_id")
    if not course_id:
        return jsonify({"error": "course_id is required."}), 400

    user_id = session["user_id"]
    conn = get_connection()
    try:
        course_row = conn.execute("SELECT * FROM courses WHERE id = ?", (course_id,)).fetchone()
        if course_row is None:
            return jsonify({"error": "Course not found."}), 404

        # Use EnrollmentSet for duplicate prevention
        enrolled_rows = conn.execute(
            "SELECT course_id FROM enrollments WHERE user_id = ?", (user_id,)
        ).fetchall()
        enrolled_set = EnrollmentSet(r["course_id"] for r in enrolled_rows)

        if enrolled_set.contains(course_id):
            return jsonify({"error": "You are already enrolled in this course (duplicate prevented by Set)."}), 409

        if int(course_row["enrolled_count"]) >= int(course_row["capacity"]):
            return jsonify({
                "error": "Course has reached capacity. You can join the Waitlist Queue instead.",
                "course_full": True,
            }), 409

        now = datetime.now(timezone.utc).isoformat()
        conn.execute(
            "INSERT INTO enrollments (user_id, course_id, enrolled_at, progress, is_completed) VALUES (?, ?, ?, 0, 0)",
            (user_id, course_id, now),
        )
        conn.execute(
            "UPDATE courses SET enrolled_count = enrolled_count + 1 WHERE id = ?",
            (course_id,),
        )
        # Remove from waitlist if previously waiting
        conn.execute(
            "DELETE FROM waitlists WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        )
        conn.commit()
        enrolled_set.add(course_id)
        return jsonify({
            "message": f"Successfully enrolled in {course_row['title']}.",
            "enrolled_set": enrolled_set.to_list(),
        }), 201
    finally:
        conn.close()


@enrollment_bp.post("/enroll/cancel")
@login_required
def cancel_enrollment():
    data = request.get_json(silent=True) or {}
    course_id = data.get("course_id")
    if not course_id:
        return jsonify({"error": "course_id is required."}), 400

    user_id = session["user_id"]
    conn = get_connection()
    try:
        enr = conn.execute(
            "SELECT * FROM enrollments WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        ).fetchone()
        if enr is None:
            return jsonify({"error": "Enrollment not found."}), 404

        course_row = conn.execute("SELECT title FROM courses WHERE id = ?", (course_id,)).fetchone()
        # Push to session Undo Stack
        undo_stack = HistoryStack(max_size=10, initial_items=session.get("undo_cancel_stack", []))
        undo_stack.push({
            "course_id": int(course_id),
            "title": course_row["title"] if course_row else "Course",
            "progress": int(enr["progress"]),
            "is_completed": int(enr["is_completed"]),
            "enrolled_at": enr["enrolled_at"],
        })
        session["undo_cancel_stack"] = list(reversed(undo_stack.to_list_top_first()))

        conn.execute(
            "DELETE FROM enrollments WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        )
        conn.execute(
            "DELETE FROM completed_courses WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        )
        conn.execute(
            "UPDATE courses SET enrolled_count = MAX(0, enrolled_count - 1) WHERE id = ?",
            (course_id,),
        )

        promoted = _promote_next_waitlisted_student(conn, int(course_id))
        conn.commit()

        return jsonify({
            "message": "Enrollment cancelled. You can undo this action from the Stack.",
            "promoted_from_waitlist": promoted,
            "undo_available": True,
        }), 200
    finally:
        conn.close()


@enrollment_bp.post("/enroll/undo")
@login_required
def undo_last_cancellation():
    undo_items = session.get("undo_cancel_stack", [])
    stack = HistoryStack(max_size=10, initial_items=undo_items)
    last_cancelled = stack.pop()
    if last_cancelled is None:
        return jsonify({"error": "No recent cancellation on the Undo Stack."}), 404

    session["undo_cancel_stack"] = list(reversed(stack.to_list_top_first()))
    user_id = session["user_id"]
    course_id = last_cancelled["course_id"]

    conn = get_connection()
    try:
        course = conn.execute("SELECT * FROM courses WHERE id = ?", (course_id,)).fetchone()
        if course is None:
            return jsonify({"error": "Course no longer exists."}), 404
        if int(course["enrolled_count"]) >= int(course["capacity"]):
            return jsonify({"error": "Seat was claimed by the waitlist queue; course is now full."}), 409

        conn.execute(
            """
            INSERT OR IGNORE INTO enrollments (user_id, course_id, enrolled_at, progress, is_completed)
            VALUES (?, ?, ?, ?, ?)
            """,
            (
                user_id,
                course_id,
                last_cancelled["enrolled_at"],
                last_cancelled["progress"],
                last_cancelled["is_completed"],
            ),
        )
        conn.execute(
            "UPDATE courses SET enrolled_count = enrolled_count + 1 WHERE id = ?",
            (course_id,),
        )
        if last_cancelled["is_completed"]:
            conn.execute(
                "INSERT OR IGNORE INTO completed_courses (user_id, course_id, completed_at) VALUES (?, ?, ?)",
                (user_id, course_id, datetime.now(timezone.utc).isoformat()),
            )
        conn.commit()
        return jsonify({
            "message": f"Restored enrollment in {last_cancelled['title']} using Undo Stack.",
            "undo_available": not stack.is_empty(),
        }), 200
    finally:
        conn.close()


@enrollment_bp.get("/my-courses")
@login_required
def my_courses():
    user_id = session["user_id"]
    conn = get_connection()
    try:
        all_course_rows = conn.execute("SELECT * FROM courses").fetchall()
        all_courses = [serialize_course(r) for r in all_course_rows]
        course_map = CourseHashMap()
        course_map.load_courses(all_courses)

        enr_rows = conn.execute(
            "SELECT * FROM enrollments WHERE user_id = ? ORDER BY enrolled_at DESC",
            (user_id,),
        ).fetchall()

        enrolled_list = []
        enrolled_set = EnrollmentSet()
        for r in enr_rows:
            cid = r["course_id"]
            enrolled_set.add(cid)
            course_map.map_student_enrollment(user_id, cid)
            c = course_map.get_course(cid)
            if c:
                enrolled_list.append({
                    "enrollment_id": r["id"],
                    "course_id": cid,
                    "enrolled_at": r["enrolled_at"],
                    "progress": int(r["progress"]),
                    "is_completed": bool(r["is_completed"]),
                    "course": c,
                })

        # Waitlist entries with FIFO queue position
        wl_rows = conn.execute(
            "SELECT * FROM waitlists WHERE user_id = ? ORDER BY id ASC",
            (user_id,),
        ).fetchall()
        my_waitlists = []
        for w in wl_rows:
            cid = w["course_id"]
            queue_rows = conn.execute(
                "SELECT user_id FROM waitlists WHERE course_id = ? ORDER BY id ASC",
                (cid,),
            ).fetchall()
            pos = next((i for i, qr in enumerate(queue_rows, 1) if qr["user_id"] == user_id), 1)
            c = course_map.get_course(cid)
            if c:
                my_waitlists.append({
                    "course_id": cid,
                    "joined_at": w["joined_at"],
                    "position": pos,
                    "queue_size": len(queue_rows),
                    "course": c,
                })

        # Recently viewed Stack (deduplicated top-first)
        viewed_rows = conn.execute(
            "SELECT course_id, viewed_at FROM viewed_courses WHERE user_id = ? ORDER BY id ASC",
            (user_id,),
        ).fetchall()
        viewed_stack = HistoryStack(max_size=12)
        for vr in viewed_rows:
            c = course_map.get_course(vr["course_id"])
            if c:
                viewed_stack.push({
                    "id": c["id"],
                    "title": c["title"],
                    "category": c["category"],
                    "rating": c["rating"],
                    "viewed_at": vr["viewed_at"],
                })
        seen_ids = set()
        recent_unique = []
        for item in viewed_stack.to_list_top_first():
            if item["id"] not in seen_ids:
                seen_ids.add(item["id"])
                recent_unique.append(item)

        # Recommended courses (not yet enrolled, highest rating)
        recommended = [
            c for c in sorted(all_courses, key=lambda x: x["rating"], reverse=True)
            if not enrolled_set.contains(c["id"])
        ][:4]

        completed_count = sum(1 for item in enrolled_list if item["is_completed"])
        avg_progress = (
            round(sum(item["progress"] for item in enrolled_list) / len(enrolled_list))
            if enrolled_list else 0
        )

        return jsonify({
            "enrolled_courses": enrolled_list,
            "waitlists": my_waitlists,
            "recently_viewed": recent_unique[:6],
            "recommended_courses": recommended,
            "undo_available": len(session.get("undo_cancel_stack", [])) > 0,
            "summary": {
                "total_enrolled": len(enrolled_list),
                "completed_courses": completed_count,
                "average_progress": avg_progress,
                "waitlist_count": len(my_waitlists),
            },
        }), 200
    finally:
        conn.close()


@enrollment_bp.post("/enroll/progress")
@login_required
def update_progress():
    data = request.get_json(silent=True) or {}
    course_id = data.get("course_id")
    progress = data.get("progress")
    if course_id is None or progress is None:
        return jsonify({"error": "course_id and progress are required."}), 400

    try:
        progress_val = max(0, min(100, int(progress)))
    except (ValueError, TypeError):
        return jsonify({"error": "progress must be an integer between 0 and 100."}), 400

    user_id = session["user_id"]
    is_completed = 1 if progress_val == 100 else 0
    conn = get_connection()
    try:
        cur = conn.execute(
            "UPDATE enrollments SET progress = ?, is_completed = ? WHERE user_id = ? AND course_id = ?",
            (progress_val, is_completed, user_id, course_id),
        )
        if cur.rowcount == 0:
            return jsonify({"error": "Enrollment not found."}), 404

        if is_completed:
            conn.execute(
                "INSERT OR IGNORE INTO completed_courses (user_id, course_id, completed_at) VALUES (?, ?, ?)",
                (user_id, course_id, datetime.now(timezone.utc).isoformat()),
            )
        else:
            conn.execute(
                "DELETE FROM completed_courses WHERE user_id = ? AND course_id = ?",
                (user_id, course_id),
            )
        conn.commit()
        return jsonify({"message": "Learning progress updated.", "progress": progress_val, "is_completed": bool(is_completed)}), 200
    finally:
        conn.close()


@enrollment_bp.post("/enroll/complete")
@login_required
def mark_complete():
    data = request.get_json(silent=True) or {}
    course_id = data.get("course_id")
    if not course_id:
        return jsonify({"error": "course_id is required."}), 400

    user_id = session["user_id"]
    now = datetime.now(timezone.utc).isoformat()
    conn = get_connection()
    try:
        cur = conn.execute(
            "UPDATE enrollments SET progress = 100, is_completed = 1 WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        )
        if cur.rowcount == 0:
            return jsonify({"error": "Enrollment not found."}), 404

        conn.execute(
            "INSERT OR IGNORE INTO completed_courses (user_id, course_id, completed_at) VALUES (?, ?, ?)",
            (user_id, course_id, now),
        )
        conn.commit()
        return jsonify({"message": "Course marked as completed!"}), 200
    finally:
        conn.close()


@enrollment_bp.post("/waitlist/join")
@login_required
def join_waitlist():
    data = request.get_json(silent=True) or {}
    course_id = data.get("course_id")
    if not course_id:
        return jsonify({"error": "course_id is required."}), 400

    user_id = session["user_id"]
    conn = get_connection()
    try:
        course = conn.execute("SELECT * FROM courses WHERE id = ?", (course_id,)).fetchone()
        if course is None:
            return jsonify({"error": "Course not found."}), 404

        enr = conn.execute(
            "SELECT id FROM enrollments WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        ).fetchone()
        if enr:
            return jsonify({"error": "You are already enrolled in this course."}), 409

        existing_wl = conn.execute(
            "SELECT id FROM waitlists WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        ).fetchone()
        if existing_wl:
            return jsonify({"error": "You are already in the waitlist queue for this course."}), 409

        now = datetime.now(timezone.utc).isoformat()
        conn.execute(
            "INSERT INTO waitlists (user_id, course_id, joined_at) VALUES (?, ?, ?)",
            (user_id, course_id, now),
        )
        conn.commit()

        queue_rows = conn.execute(
            "SELECT user_id FROM waitlists WHERE course_id = ? ORDER BY id ASC",
            (course_id,),
        ).fetchall()
        queue = WaitlistQueue([r["user_id"] for r in queue_rows])
        return jsonify({
            "message": f"Added to Waitlist Queue at position #{queue.size()}.",
            "position": queue.size(),
        }), 201
    finally:
        conn.close()


@enrollment_bp.post("/waitlist/leave")
@login_required
def leave_waitlist():
    data = request.get_json(silent=True) or {}
    course_id = data.get("course_id")
    if not course_id:
        return jsonify({"error": "course_id is required."}), 400

    user_id = session["user_id"]
    conn = get_connection()
    try:
        cur = conn.execute(
            "DELETE FROM waitlists WHERE user_id = ? AND course_id = ?",
            (user_id, course_id),
        )
        conn.commit()
        if cur.rowcount == 0:
            return jsonify({"error": "Waitlist entry not found."}), 404
        return jsonify({"message": "Removed from waitlist queue."}), 200
    finally:
        conn.close()
