"""Searching Algorithms implemented in Python for CourseHub."""

from typing import Any, Dict, List


def linear_search_courses(courses: List[Dict[str, Any]], query: str) -> Dict[str, Any]:
    """Perform Linear Search across course title, category, instructor, and description."""
    normalized = query.strip().lower()
    matches: List[Dict[str, Any]] = []
    steps: List[Dict[str, Any]] = []
    comparisons = 0

    for index, course in enumerate(courses):
        comparisons += 1
        haystack = " ".join([
            str(course.get("title", "")),
            str(course.get("category", "")),
            str(course.get("instructor", "")),
            str(course.get("description", "")),
        ]).lower()
        matched = normalized in haystack if normalized else True
        steps.append({
            "step": index + 1,
            "index": index,
            "course_id": course.get("id"),
            "title": course.get("title"),
            "matched": matched,
        })
        if matched:
            matches.append(course)

    return {
        "algorithm": "Linear Search",
        "query": query,
        "results": matches,
        "comparisons": comparisons,
        "total_items": len(courses),
        "steps": steps,
        "complexity": {
            "best": "O(1)",
            "average": "O(n)",
            "worst": "O(n)",
            "space": "O(1)",
        },
    }


def binary_search_course_by_title(courses: List[Dict[str, Any]], query: str) -> Dict[str, Any]:
    """Perform Binary Search on courses sorted alphabetically by title.

    Supports exact title match and prefix/starts-with match while recording every
    [low, mid, high] step for live DSA visualization.
    """
    sorted_courses = sorted(courses, key=lambda c: str(c.get("title", "")).lower())
    target = query.strip().lower()
    steps: List[Dict[str, Any]] = []
    comparisons = 0

    if not target:
        return {
            "algorithm": "Binary Search",
            "query": query,
            "results": sorted_courses,
            "comparisons": 0,
            "total_items": len(sorted_courses),
            "steps": [],
            "complexity": {
                "best": "O(1)",
                "average": "O(log n)",
                "worst": "O(log n)",
                "space": "O(1)",
            },
        }

    low = 0
    high = len(sorted_courses) - 1
    found_index = -1

    while low <= high:
        mid = (low + high) // 2
        mid_course = sorted_courses[mid]
        mid_title = str(mid_course.get("title", "")).lower()
        comparisons += 1

        if mid_title == target or mid_title.startswith(target):
            decision = "MATCH"
            steps.append({
                "step": len(steps) + 1,
                "low": low,
                "mid": mid,
                "high": high,
                "mid_title": mid_course.get("title"),
                "decision": decision,
            })
            found_index = mid
            break
        elif mid_title < target:
            decision = "GO_RIGHT"
            steps.append({
                "step": len(steps) + 1,
                "low": low,
                "mid": mid,
                "high": high,
                "mid_title": mid_course.get("title"),
                "decision": decision,
            })
            low = mid + 1
        else:
            decision = "GO_LEFT"
            steps.append({
                "step": len(steps) + 1,
                "low": low,
                "mid": mid,
                "high": high,
                "mid_title": mid_course.get("title"),
                "decision": decision,
            })
            high = mid - 1

    matches: List[Dict[str, Any]] = []
    if found_index != -1:
        # Collect contiguous prefix matches around found_index
        left = found_index
        while left >= 0 and str(sorted_courses[left].get("title", "")).lower().startswith(target):
            left -= 1
        right = found_index
        while right < len(sorted_courses) and str(sorted_courses[right].get("title", "")).lower().startswith(target):
            right += 1
        matches = sorted_courses[left + 1:right]
    else:
        # Fallback substring check only if caller wants partial hits? Keep strict binary search result
        # and also expose substring fallback separately if needed.
        matches = []

    return {
        "algorithm": "Binary Search",
        "query": query,
        "results": matches,
        "comparisons": comparisons,
        "total_items": len(sorted_courses),
        "steps": steps,
        "sorted_titles": [c.get("title") for c in sorted_courses],
        "complexity": {
            "best": "O(1)",
            "average": "O(log n)",
            "worst": "O(log n)",
            "space": "O(1)",
        },
    }
