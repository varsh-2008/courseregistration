"""Core Data Structures implemented for CourseHub.

Demonstrates List, Dictionary (Hash Map), Set, Queue (FIFO), and Stack (LIFO)
with clear operational methods, time-complexity metadata, and real usage across
course management, enrollment validation, waitlists, and user history.
"""

from collections import deque
from typing import Any, Dict, Iterable, List, Optional, Set


class CourseList:
    """Dynamic List wrapper for managing ordered course collections."""

    def __init__(self, initial_items: Optional[Iterable[Dict[str, Any]]] = None) -> None:
        self._items: List[Dict[str, Any]] = list(initial_items) if initial_items else []

    def add(self, course: Dict[str, Any]) -> None:
        self._items.append(course)

    def remove_by_id(self, course_id: int) -> bool:
        for index, course in enumerate(self._items):
            if course.get("id") == course_id:
                self._items.pop(index)
                return True
        return False

    def filter_by_category(self, category: str) -> List[Dict[str, Any]]:
        if not category or category.lower() == "all":
            return list(self._items)
        return [c for c in self._items if c.get("category", "").lower() == category.lower()]

    def to_list(self) -> List[Dict[str, Any]]:
        return list(self._items)

    def __len__(self) -> int:
        return len(self._items)


class CourseHashMap:
    """Hash Map (Dictionary) mapping course IDs to details and student IDs to enrolled courses."""

    def __init__(self) -> None:
        self.course_by_id: Dict[int, Dict[str, Any]] = {}
        self.student_enrollments: Dict[int, List[int]] = {}

    def load_courses(self, courses: Iterable[Dict[str, Any]]) -> None:
        self.course_by_id.clear()
        for course in courses:
            self.course_by_id[int(course["id"])] = course

    def put_course(self, course: Dict[str, Any]) -> None:
        self.course_by_id[int(course["id"])] = course

    def get_course(self, course_id: int) -> Optional[Dict[str, Any]]:
        return self.course_by_id.get(int(course_id))

    def map_student_enrollment(self, student_id: int, course_id: int) -> None:
        sid = int(student_id)
        cid = int(course_id)
        if sid not in self.student_enrollments:
            self.student_enrollments[sid] = []
        if cid not in self.student_enrollments[sid]:
            self.student_enrollments[sid].append(cid)

    def get_student_course_ids(self, student_id: int) -> List[int]:
        return list(self.student_enrollments.get(int(student_id), []))

    def get_student_courses(self, student_id: int) -> List[Dict[str, Any]]:
        return [
            self.course_by_id[cid]
            for cid in self.get_student_course_ids(student_id)
            if cid in self.course_by_id
        ]


class EnrollmentSet:
    """Set data structure used for O(1) duplicate enrollment prevention and category tracking."""

    def __init__(self, initial_ids: Optional[Iterable[int]] = None) -> None:
        self._enrolled_ids: Set[int] = set(int(x) for x in initial_ids) if initial_ids else set()

    def contains(self, course_id: int) -> bool:
        return int(course_id) in self._enrolled_ids

    def add(self, course_id: int) -> bool:
        cid = int(course_id)
        if cid in self._enrolled_ids:
            return False
        self._enrolled_ids.add(cid)
        return True

    def remove(self, course_id: int) -> bool:
        cid = int(course_id)
        if cid in self._enrolled_ids:
            self._enrolled_ids.remove(cid)
            return True
        return False

    def to_list(self) -> List[int]:
        return sorted(self._enrolled_ids)


class CategorySet:
    """Set collecting unique course categories."""

    def __init__(self, courses: Optional[Iterable[Dict[str, Any]]] = None) -> None:
        self._categories: Set[str] = set()
        if courses:
            for c in courses:
                cat = c.get("category")
                if cat:
                    self._categories.add(cat)

    def add(self, category: str) -> None:
        if category:
            self._categories.add(category)

    def to_sorted_list(self) -> List[str]:
        return sorted(self._categories)


class WaitlistQueue:
    """FIFO Queue using collections.deque for fair course waitlist processing."""

    def __init__(self, initial_entries: Optional[Iterable[Any]] = None) -> None:
        self._queue: deque = deque(initial_entries) if initial_entries else deque()

    def enqueue(self, entry: Any) -> int:
        self._queue.append(entry)
        return len(self._queue)

    def dequeue(self) -> Optional[Any]:
        if not self._queue:
            return None
        return self._queue.popleft()

    def peek(self) -> Optional[Any]:
        return self._queue[0] if self._queue else None

    def is_empty(self) -> bool:
        return len(self._queue) == 0

    def size(self) -> int:
        return len(self._queue)

    def to_list(self) -> List[Any]:
        return list(self._queue)


class HistoryStack:
    """LIFO Stack for recently viewed courses and undoable enrollment cancellations."""

    def __init__(self, max_size: int = 20, initial_items: Optional[Iterable[Any]] = None) -> None:
        self.max_size = max_size
        self._stack: List[Any] = list(initial_items) if initial_items else []

    def push(self, item: Any) -> None:
        self._stack.append(item)
        if len(self._stack) > self.max_size:
            self._stack.pop(0)

    def pop(self) -> Optional[Any]:
        if not self._stack:
            return None
        return self._stack.pop()

    def peek(self) -> Optional[Any]:
        return self._stack[-1] if self._stack else None

    def is_empty(self) -> bool:
        return len(self._stack) == 0

    def to_list_top_first(self) -> List[Any]:
        return list(reversed(self._stack))


DSA_COMPLEXITY_METADATA = [
    {
        "id": "list",
        "name": "List (Dynamic Array)",
        "category": "Data Structure",
        "how_it_works": "Stores ordered elements in contiguous memory slots, supporting fast index access and sequential iteration.",
        "used_in_coursehub": "Stores course catalogs, ordered modules, and student course lists.",
        "best": "O(1) append / index",
        "average": "O(1) append / O(n) search",
        "worst": "O(n) insert/delete",
        "space": "O(n)",
    },
    {
        "id": "dictionary",
        "name": "Dictionary / Hash Map",
        "category": "Data Structure",
        "how_it_works": "Computes a hash of each key to map directly to its value bucket for near-constant time lookups.",
        "used_in_coursehub": "Maps course_id -> course details and student_id -> enrolled courses.",
        "best": "O(1)",
        "average": "O(1)",
        "worst": "O(n) on hash collisions",
        "space": "O(n)",
    },
    {
        "id": "set",
        "name": "Set (Hash Set)",
        "category": "Data Structure",
        "how_it_works": "Maintains a collection of strictly unique elements backed by hashing.",
        "used_in_coursehub": "Prevents duplicate course enrollment and extracts unique course categories.",
        "best": "O(1) lookup/insert",
        "average": "O(1)",
        "worst": "O(n)",
        "space": "O(n)",
    },
    {
        "id": "queue",
        "name": "Queue (FIFO)",
        "category": "Data Structure",
        "how_it_works": "First-In, First-Out linear structure where items enqueue at the rear and dequeue from the front.",
        "used_in_coursehub": "Powers full-course waitlists and promotes the earliest waiting student when a seat opens.",
        "best": "O(1) enqueue/dequeue",
        "average": "O(1)",
        "worst": "O(1) with deque",
        "space": "O(n)",
    },
    {
        "id": "stack",
        "name": "Stack (LIFO)",
        "category": "Data Structure",
        "how_it_works": "Last-In, First-Out structure where elements are pushed and popped from the top.",
        "used_in_coursehub": "Tracks recently viewed courses and enables Undo for the most recent enrollment cancellation.",
        "best": "O(1) push/pop",
        "average": "O(1)",
        "worst": "O(1)",
        "space": "O(n)",
    },
    {
        "id": "linear_search",
        "name": "Linear Search",
        "category": "Searching Algorithm",
        "how_it_works": "Checks each element sequentially from start to finish until all matches are found.",
        "used_in_coursehub": "Searches unsorted courses across title, instructor, category, and description.",
        "best": "O(1)",
        "average": "O(n)",
        "worst": "O(n)",
        "space": "O(1)",
    },
    {
        "id": "binary_search",
        "name": "Binary Search",
        "category": "Searching Algorithm",
        "how_it_works": "Divides a sorted list in half at every step, comparing the target against the middle element.",
        "used_in_coursehub": "Quickly locates courses by title on alphabetically sorted course lists.",
        "best": "O(1)",
        "average": "O(log n)",
        "worst": "O(log n)",
        "space": "O(1)",
    },
    {
        "id": "bubble_sort",
        "name": "Bubble Sort",
        "category": "Sorting Algorithm",
        "how_it_works": "Repeatedly steps through the list, comparing adjacent pairs and swapping them if out of order.",
        "used_in_coursehub": "Interactive educational sorting of courses by title, rating, or enrollment count.",
        "best": "O(n)",
        "average": "O(n^2)",
        "worst": "O(n^2)",
        "space": "O(1)",
    },
    {
        "id": "merge_sort",
        "name": "Merge Sort",
        "category": "Sorting Algorithm",
        "how_it_works": "Divide-and-conquer algorithm that splits lists into halves, recursively sorts them, and merges.",
        "used_in_coursehub": "High-efficiency catalog sorting by title, rating, or student popularity.",
        "best": "O(n log n)",
        "average": "O(n log n)",
        "worst": "O(n log n)",
        "space": "O(n)",
    },
]
