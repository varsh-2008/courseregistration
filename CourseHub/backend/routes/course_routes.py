"""Course catalog, searching, sorting, and detail routes for CourseHub."""

from datetime import datetime, timezone
from flask import Blueprint, jsonify, request, session

from algorithms.data_structures import CategorySet, CourseHashMap, CourseList, HistoryStack
from algorithms.searching import binary_search_course_by_title, linear_search_courses
from algorithms.sorting import bubble_sort_courses, merge_sort_courses
from database import get_connection
from models import serialize_course

course_bp = Blueprint("courses", __name__, url_prefix="/api")


def _load_all_courses(conn):
    rows = conn.execute("SELECT * FROM courses ORDER BY id ASC").fetchall()
    return [serialize_course(r) for r in rows]


@course_bp.get("/courses")
def list_courses():
    query = request.args.get("q", "").strip()
    category = request.args.get("category", "All").strip()
    sort_by = request.args.get("sort_by", "title").strip()
    sort_algo = request.args.get("sort_algo", "merge").strip().lower()
    search_algo = request.args.get("search_algo", "linear").strip().lower()
    order = request.args.get("order", "asc").strip().lower()

    if sort_by not in ("title", "rating", "popularity"):
        sort_by = "title"
    descending = order == "desc" or (sort_by in ("rating", "popularity") and order != "asc")

    conn = get_connection()
    try:
        all_courses = _load_all_courses(conn)
        course_list = CourseList(all_courses)
        category_set = CategorySet(all_courses)
        course_map = CourseHashMap()
        course_map.load_courses(all_courses)

        # Category filtering using CourseList
        filtered = course_list.filter_by_category(category)

        # Searching using Linear Search or Binary Search
        search_meta = None
        if query:
            if search_algo == "binary":
                search_res = binary_search_course_by_title(filtered, query)
            else:
                search_res = linear_search_courses(filtered, query)
            filtered = search_res["results"]
            search_meta = {
                "algorithm": search_res["algorithm"],
                "comparisons": search_res["comparisons"],
                "total_items": search_res["total_items"],
                "steps": search_res["steps"][:8],
                "complexity": search_res["complexity"],
            }

        # Sorting using Bubble Sort or Merge Sort
        if sort_algo == "bubble":
            sort_res = bubble_sort_courses(filtered, sort_by=sort_by, descending=descending)
        else:
            sort_res = merge_sort_courses(filtered, sort_by=sort_by, descending=descending)

        # Public platform stats
        total_students = conn.execute("SELECT COUNT(*) FROM users WHERE role = 'student'").fetchone()[0]
        total_enrollments = conn.execute("SELECT COUNT(*) FROM enrollments").fetchone()[0]

        return jsonify({
            "courses": sort_res["results"],
            "categories": category_set.to_sorted_list(),
            "stats": {
                "total_courses": len(all_courses),
                "total_categories": len(category_set.to_sorted_list()),
                "total_students": total_students,
                "total_enrollments": total_enrollments,
            },
            "dsa_metrics": {
                "search": search_meta,
                "sort": {
                    "algorithm": sort_res["algorithm"],
                    "sort_by": sort_by,
                    "descending": descending,
                    "comparisons": sort_res["comparisons"],
                    "complexity": sort_res["complexity"],
                },
            },
        }), 200
    finally:
        conn.close()


@course_bp.get("/courses/search")
def search_courses():
    return list_courses()


@course_bp.get("/courses/<int:course_id>")
def get_course_detail(course_id: int):
    conn = get_connection()
    try:
        all_courses = _load_all_courses(conn)
        course_map = CourseHashMap()
        course_map.load_courses(all_courses)

        # O(1) Hash Map lookup
        course = course_map.get_course(course_id)
        if course is None:
            return jsonify({"error": "Course not found."}), 404

        waitlist_count = conn.execute(
            "SELECT COUNT(*) FROM waitlists WHERE course_id = ?", (course_id,)
        ).fetchone()[0]

        user_id = session.get("user_id")
        enrollment = None
        waitlist_position = None
        recently_viewed = []

        if user_id:
            now = datetime.now(timezone.utc).isoformat()
            conn.execute(
                "INSERT INTO viewed_courses (user_id, course_id, viewed_at) VALUES (?, ?, ?)",
                (user_id, course_id, now),
            )
            conn.commit()

            enr_row = conn.execute(
                "SELECT * FROM enrollments WHERE user_id = ? AND course_id = ?",
                (user_id, course_id),
            ).fetchone()
            if enr_row:
                enrollment = dict(enr_row)

            wl_rows = conn.execute(
                "SELECT user_id FROM waitlists WHERE course_id = ? ORDER BY id ASC",
                (course_id,),
            ).fetchall()
            for idx, r in enumerate(wl_rows, start=1):
                if r["user_id"] == user_id:
                    waitlist_position = idx
                    break

            viewed_rows = conn.execute(
                """
                SELECT course_id, viewed_at FROM viewed_courses
                WHERE user_id = ? ORDER BY id ASC
                """,
                (user_id,),
            ).fetchall()
            stack = HistoryStack(max_size=10)
            for vr in viewed_rows:
                c = course_map.get_course(vr["course_id"])
                if c:
                    stack.push({"id": c["id"], "title": c["title"], "category": c["category"], "viewed_at": vr["viewed_at"]})
            recently_viewed = stack.to_list_top_first()

        return jsonify({
            "course": course,
            "waitlist_count": waitlist_count,
            "enrollment": enrollment,
            "waitlist_position": waitlist_position,
            "recently_viewed_stack": recently_viewed,
        }), 200
    finally:
        conn.close()
