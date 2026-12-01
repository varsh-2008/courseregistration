package com.example.dsa

import com.example.data.local.CourseEntity

class CourseList(initial: List<CourseEntity> = emptyList()) {
  private val items: MutableList<CourseEntity> = initial.toMutableList()

  fun filterByCategory(category: String): List<CourseEntity> {
    if (category.isBlank() || category.equals("All", ignoreCase = true)) {
      return items.toList()
    }
    return items.filter { it.category.equals(category, ignoreCase = true) }
  }

  fun toList(): List<CourseEntity> = items.toList()
}

class CourseHashMap {
  private val courseById = HashMap<Int, CourseEntity>()
  private val studentEnrollments = HashMap<Int, MutableList<Int>>()

  fun loadCourses(courses: List<CourseEntity>) {
    courseById.clear()
    for (course in courses) {
      courseById[course.id] = course
    }
  }

  fun getCourse(courseId: Int): CourseEntity? = courseById[courseId]

  fun mapStudentEnrollment(studentId: Int, courseId: Int) {
    val list = studentEnrollments.getOrPut(studentId) { mutableListOf() }
    if (!list.contains(courseId)) list.add(courseId)
  }

  fun size(): Int = courseById.size
}

class EnrollmentSet(initialIds: Collection<Int> = emptyList()) {
  private val enrolledIds = HashSet<Int>(initialIds)

  fun contains(courseId: Int): Boolean = enrolledIds.contains(courseId)

  fun add(courseId: Int): Boolean = enrolledIds.add(courseId)

  fun remove(courseId: Int): Boolean = enrolledIds.remove(courseId)

  fun toList(): List<Int> = enrolledIds.sorted()
}

class CategorySet(courses: List<CourseEntity> = emptyList()) {
  private val categories = HashSet<String>()

  init {
    for (c in courses) {
      if (c.category.isNotBlank()) categories.add(c.category)
    }
  }

  fun toSortedList(): List<String> = categories.sorted()
}

class WaitlistQueue<T>(initial: Collection<T> = emptyList()) {
  private val queue = ArrayDeque<T>(initial)

  fun enqueue(item: T): Int {
    queue.addLast(item)
    return queue.size
  }

  fun dequeue(): T? = if (queue.isEmpty()) null else queue.removeFirst()

  fun peek(): T? = queue.firstOrNull()

  fun size(): Int = queue.size

  fun toList(): List<T> = queue.toList()
}

class HistoryStack<T>(private val maxSize: Int = 20, initial: Collection<T> = emptyList()) {
  private val stack = ArrayDeque<T>(initial)

  fun push(item: T) {
    stack.addLast(item)
    while (stack.size > maxSize) {
      stack.removeFirst()
    }
  }

  fun pop(): T? = if (stack.isEmpty()) null else stack.removeLast()

  fun peek(): T? = stack.lastOrNull()

  fun isEmpty(): Boolean = stack.isEmpty()

  fun toListTopFirst(): List<T> = stack.toList().reversed()
}

data class DsaTopicInfo(
  val id: String,
  val name: String,
  val category: String,
  val howItWorks: String,
  val usedInCourseHub: String,
  val best: String,
  val average: String,
  val worst: String,
  val space: String,
)

object DsaTopicCatalog {
  val topics = listOf(
    DsaTopicInfo(
      id = "list",
      name = "List (Dynamic Array)",
      category = "Data Structure",
      howItWorks = "Stores ordered items in contiguous memory, supporting O(1) indexed access and sequential filtering.",
      usedInCourseHub = "Stores catalog collections and ordered course lists.",
      best = "O(1)",
      average = "O(n) search",
      worst = "O(n)",
      space = "O(n)",
    ),
    DsaTopicInfo(
      id = "dictionary",
      name = "Dictionary / Hash Map",
      category = "Data Structure",
      howItWorks = "Hashes each key to a bucket for constant-time key-value lookup.",
      usedInCourseHub = "Maps courseId -> Course and studentId -> enrolled course IDs.",
      best = "O(1)",
      average = "O(1)",
      worst = "O(n)",
      space = "O(n)",
    ),
    DsaTopicInfo(
      id = "set",
      name = "Set (Hash Set)",
      category = "Data Structure",
      howItWorks = "Enforces strict uniqueness via hashed buckets.",
      usedInCourseHub = "Prevents duplicate enrollments and extracts unique categories.",
      best = "O(1)",
      average = "O(1)",
      worst = "O(n)",
      space = "O(n)",
    ),
    DsaTopicInfo(
      id = "queue",
      name = "Queue (FIFO)",
      category = "Data Structure",
      howItWorks = "First-In, First-Out structure where items enqueue at rear and dequeue from front.",
      usedInCourseHub = "Manages full-course waitlists and promotes earliest waiting student.",
      best = "O(1)",
      average = "O(1)",
      worst = "O(1)",
      space = "O(n)",
    ),
    DsaTopicInfo(
      id = "stack",
      name = "Stack (LIFO)",
      category = "Data Structure",
      howItWorks = "Last-In, First-Out structure where items push and pop from the top.",
      usedInCourseHub = "Tracks recently viewed courses and Undo for last cancellation.",
      best = "O(1)",
      average = "O(1)",
      worst = "O(1)",
      space = "O(n)",
    ),
    DsaTopicInfo(
      id = "linear_search",
      name = "Linear Search",
      category = "Searching",
      howItWorks = "Scans every element sequentially until matches are found.",
      usedInCourseHub = "Searches unsorted catalogs across title, category, and instructor.",
      best = "O(1)",
      average = "O(n)",
      worst = "O(n)",
      space = "O(1)",
    ),
    DsaTopicInfo(
      id = "binary_search",
      name = "Binary Search",
      category = "Searching",
      howItWorks = "Halves a sorted search space on every comparison.",
      usedInCourseHub = "Rapidly locates courses by title on alphabetically sorted catalogs.",
      best = "O(1)",
      average = "O(log n)",
      worst = "O(log n)",
      space = "O(1)",
    ),
    DsaTopicInfo(
      id = "bubble_sort",
      name = "Bubble Sort",
      category = "Sorting",
      howItWorks = "Repeatedly compares and swaps adjacent out-of-order pairs.",
      usedInCourseHub = "Interactive educational sorting by title, rating, or enrollment count.",
      best = "O(n)",
      average = "O(n^2)",
      worst = "O(n^2)",
      space = "O(1)",
    ),
    DsaTopicInfo(
      id = "merge_sort",
      name = "Merge Sort",
      category = "Sorting",
      howItWorks = "Divide-and-conquer recursive split and sorted merge.",
      usedInCourseHub = "High-efficiency catalog sorting with guaranteed O(n log n) worst case.",
      best = "O(n log n)",
      average = "O(n log n)",
      worst = "O(n log n)",
      space = "O(n)",
    ),
  )
}
