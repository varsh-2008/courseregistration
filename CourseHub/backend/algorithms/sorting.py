"""Sorting Algorithms implemented in Python for CourseHub."""

from typing import Any, Dict, List, Tuple


def _extract_sort_value(course: Dict[str, Any], sort_by: str) -> Any:
    if sort_by == "rating":
        return float(course.get("rating", 0.0))
    if sort_by == "popularity":
        return int(course.get("enrolled_count", 0))
    return str(course.get("title", "")).lower()


def bubble_sort_courses(
    courses: List[Dict[str, Any]],
    sort_by: str = "title",
    descending: bool = False,
) -> Dict[str, Any]:
    """Sort courses using Bubble Sort and track comparisons and swaps."""
    arr = list(courses)
    n = len(arr)
    comparisons = 0
    swaps = 0
    passes = 0

    for i in range(n):
        swapped = False
        passes += 1
        for j in range(0, n - i - 1):
            comparisons += 1
            left_val = _extract_sort_value(arr[j], sort_by)
            right_val = _extract_sort_value(arr[j + 1], sort_by)
            should_swap = left_val < right_val if descending else left_val > right_val
            if should_swap:
                arr[j], arr[j + 1] = arr[j + 1], arr[j]
                swaps += 1
                swapped = True
        if not swapped:
            break

    return {
        "algorithm": "Bubble Sort",
        "sort_by": sort_by,
        "descending": descending,
        "results": arr,
        "comparisons": comparisons,
        "swaps": swaps,
        "passes": passes,
        "total_items": n,
        "complexity": {
            "best": "O(n)",
            "average": "O(n^2)",
            "worst": "O(n^2)",
            "space": "O(1)",
        },
    }


def merge_sort_courses(
    courses: List[Dict[str, Any]],
    sort_by: str = "title",
    descending: bool = False,
) -> Dict[str, Any]:
    """Sort courses using recursive Merge Sort and track comparisons and merge operations."""
    stats = {"comparisons": 0, "merges": 0}

    def _merge(left: List[Dict[str, Any]], right: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
        merged: List[Dict[str, Any]] = []
        i = 0
        j = 0
        stats["merges"] += 1

        while i < len(left) and j < len(right):
            stats["comparisons"] += 1
            lval = _extract_sort_value(left[i], sort_by)
            rval = _extract_sort_value(right[j], sort_by)
            take_left = lval >= rval if descending else lval <= rval
            if take_left:
                merged.append(left[i])
                i += 1
            else:
                merged.append(right[j])
                j += 1

        while i < len(left):
            merged.append(left[i])
            i += 1
        while j < len(right):
            merged.append(right[j])
            j += 1
        return merged

    def _sort(items: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
        if len(items) <= 1:
            return list(items)
        mid = len(items) // 2
        left_sorted = _sort(items[:mid])
        right_sorted = _sort(items[mid:])
        return _merge(left_sorted, right_sorted)

    sorted_items = _sort(list(courses))

    return {
        "algorithm": "Merge Sort",
        "sort_by": sort_by,
        "descending": descending,
        "results": sorted_items,
        "comparisons": stats["comparisons"],
        "merges": stats["merges"],
        "total_items": len(courses),
        "complexity": {
            "best": "O(n log n)",
            "average": "O(n log n)",
            "worst": "O(n log n)",
            "space": "O(n)",
        },
    }
