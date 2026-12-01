"""Interactive DSA Explorer API routes for CourseHub."""

from flask import Blueprint, jsonify, request

from algorithms.data_structures import (
    CategorySet,
    CourseHashMap,
    DSA_COMPLEXITY_METADATA,
    EnrollmentSet,
    HistoryStack,
    WaitlistQueue,
)
from algorithms.searching import binary_search_course_by_title, linear_search_courses
from algorithms.sorting import bubble_sort_courses, merge_sort_courses
from database import get_connection
from models import serialize_course

dsa_bp = Blueprint("dsa", __name__, url_prefix="/api/dsa")


@dsa_bp.get("/overview")
def dsa_overview():
    return jsonify({"structures_and_algorithms": DSA_COMPLEXITY_METADATA}), 200


@dsa_bp.post("/search-demo")
def dsa_search_demo():
    data = request.get_json(silent=True) or {}
    query = str(data.get("query", "")).strip()
    algorithm = str(data.get("algorithm", "binary")).strip().lower()

    conn = get_connection()
    try:
        rows = conn.execute("SELECT * FROM courses ORDER BY id ASC").fetchall()
        courses = [serialize_course(r) for r in rows]

        linear_res = linear_search_courses(courses, query)
        binary_res = binary_search_course_by_title(courses, query)

        selected = binary_res if algorithm == "binary" else linear_res
        return jsonify({
            "selected": selected,
            "comparison": {
                "linear_comparisons": linear_res["comparisons"],
                "binary_comparisons": binary_res["comparisons"],
                "dataset_size": len(courses),
            },
        }), 200
    finally:
        conn.close()


@dsa_bp.post("/sort-demo")
def dsa_sort_demo():
    data = request.get_json(silent=True) or {}
    sort_by = str(data.get("sort_by", "title")).strip()
    algorithm = str(data.get("algorithm", "merge")).strip().lower()
    descending = bool(data.get("descending", False))

    conn = get_connection()
    try:
        rows = conn.execute("SELECT * FROM courses ORDER BY id ASC").fetchall()
        courses = [serialize_course(r) for r in rows]

        bubble_res = bubble_sort_courses(courses, sort_by=sort_by, descending=descending)
        merge_res = merge_sort_courses(courses, sort_by=sort_by, descending=descending)
        selected = bubble_res if algorithm == "bubble" else merge_res

        return jsonify({
            "selected": selected,
            "comparison": {
                "bubble_comparisons": bubble_res["comparisons"],
                "bubble_swaps": bubble_res["swaps"],
                "merge_comparisons": merge_res["comparisons"],
                "merge_operations": merge_res["merges"],
                "dataset_size": len(courses),
            },
        }), 200
    finally:
        conn.close()


@dsa_bp.post("/structure-demo")
def dsa_structure_demo():
    """Run live demonstrations for List, HashMap, Set, Queue, and Stack."""
    data = request.get_json(silent=True) or {}
    structure = str(data.get("structure", "queue")).strip().lower()
    items = data.get("items") or ["Python 101", "Flask APIs", "SQLite Design"]
    action = str(data.get("action", "inspect")).strip().lower()
    value = str(data.get("value", "")).strip()

    if structure == "queue":
        q = WaitlistQueue(items)
        note = "Initialized FIFO Queue."
        if action == "enqueue" and value:
            q.enqueue(value)
            note = f"Enqueued '{value}' to rear of Queue in O(1)."
        elif action == "dequeue":
            removed = q.dequeue()
            note = f"Dequeued '{removed}' from front of Queue in O(1)." if removed else "Queue is empty."
        return jsonify({
            "structure": "Queue (FIFO)",
            "items": q.to_list(),
            "front": q.peek(),
            "size": q.size(),
            "note": note,
        }), 200

    if structure == "stack":
        s = HistoryStack(max_size=12, initial_items=items)
        note = "Initialized LIFO Stack."
        if action == "push" and value:
            s.push(value)
            note = f"Pushed '{value}' onto top of Stack in O(1)."
        elif action == "pop":
            popped = s.pop()
            note = f"Popped '{popped}' from top of Stack in O(1)." if popped else "Stack is empty."
        return jsonify({
            "structure": "Stack (LIFO)",
            "items_top_first": s.to_list_top_first(),
            "top": s.peek(),
            "note": note,
        }), 200

    if structure == "set":
        s = EnrollmentSet()
        # Demonstrate duplicate filtering with integers or strings
        unique_items = []
        seen = set()
        for it in items:
            if it not in seen:
                seen.add(it)
                unique_items.append(it)
        note = "Set automatically enforces uniqueness."
        if action == "add" and value:
            if value in seen:
                note = f"Duplicate '{value}' rejected in O(1)!"
            else:
                seen.add(value)
                unique_items.append(value)
                note = f"Added '{value}' to Set in O(1)."
        return jsonify({
            "structure": "Set",
            "items": unique_items,
            "note": note,
        }), 200

    if structure == "dictionary":
        conn = get_connection()
        try:
            rows = conn.execute("SELECT * FROM courses").fetchall()
            courses = [serialize_course(r) for r in rows]
            cmap = CourseHashMap()
            cmap.load_courses(courses)
            lookup_id = int(value) if value.isdigit() else 1
            found = cmap.get_course(lookup_id)
            return jsonify({
                "structure": "Dictionary / Hash Map",
                "total_keys": len(cmap.course_by_id),
                "lookup_key": lookup_id,
                "lookup_result": found,
                "note": f"O(1) Hash Map lookup for course_id={lookup_id}.",
            }), 200
        finally:
            conn.close()

    # Default: List + CategorySet
    conn = get_connection()
    try:
        rows = conn.execute("SELECT * FROM courses").fetchall()
        courses = [serialize_course(r) for r in rows]
        cset = CategorySet(courses)
        return jsonify({
            "structure": "List & Category Set",
            "total_courses": len(courses),
            "categories": cset.to_sorted_list(),
            "sample_titles": [c["title"] for c in courses[:6]],
            "note": "List preserves catalog ordering; CategorySet extracts unique categories.",
        }), 200
    finally:
        conn.close()
