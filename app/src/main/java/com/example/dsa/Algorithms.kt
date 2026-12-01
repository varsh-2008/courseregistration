package com.example.dsa

import com.example.data.local.CourseEntity

enum class SearchAlgorithm(val label: String, val bigO: String) {
  LINEAR("Linear Search", "O(n)"),
  BINARY("Binary Search", "O(log n)"),
}

enum class SortAlgorithm(val label: String, val bigO: String) {
  MERGE("Merge Sort", "O(n log n)"),
  BUBBLE("Bubble Sort", "O(n^2)"),
}

enum class SortField(val label: String) {
  TITLE("Title"),
  RATING("Rating"),
  POPULARITY("Popularity"),
}

data class SearchStepTrace(
  val stepNumber: Int,
  val summary: String,
  val matched: Boolean,
)

data class SearchExecutionResult(
  val algorithm: SearchAlgorithm,
  val results: List<CourseEntity>,
  val comparisons: Int,
  val totalItems: Int,
  val steps: List<SearchStepTrace>,
)

data class SortExecutionResult(
  val algorithm: SortAlgorithm,
  val sortField: SortField,
  val results: List<CourseEntity>,
  val comparisons: Int,
  val secondaryOps: Int, // swaps for Bubble, merges for Merge
)

object SearchAlgorithms {
  fun linearSearch(courses: List<CourseEntity>, query: String): SearchExecutionResult {
    val q = query.trim().lowercase()
    if (q.isEmpty()) {
      return SearchExecutionResult(SearchAlgorithm.LINEAR, courses, 0, courses.size, emptyList())
    }
    val matches = mutableListOf<CourseEntity>()
    val steps = mutableListOf<SearchStepTrace>()
    var comparisons = 0

    courses.forEachIndexed { index, course ->
      comparisons++
      val matched = course.title.lowercase().contains(q) ||
        course.category.lowercase().contains(q) ||
        course.instructor.lowercase().contains(q) ||
        course.description.lowercase().contains(q)
      steps.add(
        SearchStepTrace(
          stepNumber = index + 1,
          summary = "idx=$index '${course.title}' -> ${if (matched) "MATCH" else "skip"}",
          matched = matched,
        )
      )
      if (matched) matches.add(course)
    }

    return SearchExecutionResult(SearchAlgorithm.LINEAR, matches, comparisons, courses.size, steps)
  }

  fun binarySearchByTitle(courses: List<CourseEntity>, query: String): SearchExecutionResult {
    val sorted = courses.sortedBy { it.title.lowercase() }
    val target = query.trim().lowercase()
    if (target.isEmpty()) {
      return SearchExecutionResult(SearchAlgorithm.BINARY, sorted, 0, sorted.size, emptyList())
    }

    var low = 0
    var high = sorted.lastIndex
    var comparisons = 0
    var foundIndex = -1
    val steps = mutableListOf<SearchStepTrace>()

    while (low <= high) {
      val mid = (low + high) / 2
      val midCourse = sorted[mid]
      val midTitle = midCourse.title.lowercase()
      comparisons++

      when {
        midTitle == target || midTitle.startsWith(target) -> {
          steps.add(
            SearchStepTrace(
              stepNumber = steps.size + 1,
              summary = "low=$low, mid=$mid ('${midCourse.title}'), high=$high -> MATCH",
              matched = true,
            )
          )
          foundIndex = mid
          break
        }
        midTitle < target -> {
          steps.add(
            SearchStepTrace(
              stepNumber = steps.size + 1,
              summary = "low=$low, mid=$mid ('${midCourse.title}'), high=$high -> GO RIGHT",
              matched = false,
            )
          )
          low = mid + 1
        }
        else -> {
          steps.add(
            SearchStepTrace(
              stepNumber = steps.size + 1,
              summary = "low=$low, mid=$mid ('${midCourse.title}'), high=$high -> GO LEFT",
              matched = false,
            )
          )
          high = mid - 1
        }
      }
    }

    val matches = mutableListOf<CourseEntity>()
    if (foundIndex != -1) {
      var left = foundIndex
      while (left >= 0 && sorted[left].title.lowercase().startsWith(target)) left--
      var right = foundIndex
      while (right < sorted.size && sorted[right].title.lowercase().startsWith(target)) right++
      for (i in (left + 1) until right) {
        matches.add(sorted[i])
      }
    }

    return SearchExecutionResult(SearchAlgorithm.BINARY, matches, comparisons, sorted.size, steps)
  }
}

object SortAlgorithms {
  private fun compareCourses(a: CourseEntity, b: CourseEntity, field: SortField, descending: Boolean): Int {
    val raw = when (field) {
      SortField.TITLE -> a.title.lowercase().compareTo(b.title.lowercase())
      SortField.RATING -> a.rating.compareTo(b.rating)
      SortField.POPULARITY -> a.enrolledCount.compareTo(b.enrolledCount)
    }
    return if (descending) -raw else raw
  }

  fun bubbleSort(
    courses: List<CourseEntity>,
    field: SortField,
    descending: Boolean,
  ): SortExecutionResult {
    val arr = courses.toMutableList()
    val n = arr.size
    var comparisons = 0
    var swaps = 0

    for (i in 0 until n) {
      var swapped = false
      for (j in 0 until n - i - 1) {
        comparisons++
        if (compareCourses(arr[j], arr[j + 1], field, descending) > 0) {
          val tmp = arr[j]
          arr[j] = arr[j + 1]
          arr[j + 1] = tmp
          swaps++
          swapped = true
        }
      }
      if (!swapped) break
    }

    return SortExecutionResult(SortAlgorithm.BUBBLE, field, arr, comparisons, swaps)
  }

  fun mergeSort(
    courses: List<CourseEntity>,
    field: SortField,
    descending: Boolean,
  ): SortExecutionResult {
    var comparisons = 0
    var merges = 0

    fun merge(left: List<CourseEntity>, right: List<CourseEntity>): List<CourseEntity> {
      merges++
      val merged = ArrayList<CourseEntity>(left.size + right.size)
      var i = 0
      var j = 0
      while (i < left.size && j < right.size) {
        comparisons++
        if (compareCourses(left[i], right[j], field, descending) <= 0) {
          merged.add(left[i++])
        } else {
          merged.add(right[j++])
        }
      }
      while (i < left.size) merged.add(left[i++])
      while (j < right.size) merged.add(right[j++])
      return merged
    }

    fun sort(items: List<CourseEntity>): List<CourseEntity> {
      if (items.size <= 1) return items
      val mid = items.size / 2
      return merge(sort(items.subList(0, mid)), sort(items.subList(mid, items.size)))
    }

    val sorted = sort(courses)
    return SortExecutionResult(SortAlgorithm.MERGE, field, sorted, comparisons, merges)
  }
}
