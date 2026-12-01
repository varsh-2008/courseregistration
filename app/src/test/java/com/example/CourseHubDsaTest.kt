package com.example

import com.example.data.local.CourseEntity
import com.example.dsa.CategorySet
import com.example.dsa.CourseHashMap
import com.example.dsa.CourseList
import com.example.dsa.EnrollmentSet
import com.example.dsa.HistoryStack
import com.example.dsa.SearchAlgorithms
import com.example.dsa.SortAlgorithms
import com.example.dsa.SortField
import com.example.dsa.WaitlistQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseHubDsaTest {
  private val sampleCourses = listOf(
    CourseEntity(
      id = 2,
      title = "Python Programming",
      description = "Core Python and DSA",
      instructor = "Dr. Vance",
      category = "Python",
      duration = "8 Weeks",
      difficulty = "Beginner",
      rating = 4.9,
      enrolledCount = 300,
    ),
    CourseEntity(
      id = 1,
      title = "Algorithms Lab",
      description = "Sorting and searching",
      instructor = "Prof. Kim",
      category = "Data Science",
      duration = "6 Weeks",
      difficulty = "Intermediate",
      rating = 4.6,
      enrolledCount = 150,
    ),
    CourseEntity(
      id = 3,
      title = "SQLite Systems",
      description = "Database indexing",
      instructor = "Grace Tan",
      category = "Database",
      duration = "5 Weeks",
      difficulty = "Beginner",
      rating = 4.8,
      enrolledCount = 220,
    ),
  )

  @Test
  fun testDataStructures() {
    val list = CourseList(sampleCourses)
    assertEquals(1, list.filterByCategory("Python").size)

    val map = CourseHashMap()
    map.loadCourses(sampleCourses)
    assertEquals("Python Programming", map.getCourse(2)?.title)

    val set = EnrollmentSet(listOf(1, 2))
    assertTrue(set.contains(1))
    assertFalse(set.add(1))
    assertTrue(set.add(3))

    val categories = CategorySet(sampleCourses).toSortedList()
    assertEquals(listOf("Data Science", "Database", "Python"), categories)

    val queue = WaitlistQueue<String>()
    queue.enqueue("Alice")
    queue.enqueue("Bob")
    assertEquals("Alice", queue.dequeue())
    assertEquals("Bob", queue.peek())

    val stack = HistoryStack<String>()
    stack.push("First")
    stack.push("Second")
    assertEquals("Second", stack.pop())
    assertEquals("First", stack.pop())
  }

  @Test
  fun testSearchingAndSorting() {
    val linear = SearchAlgorithms.linearSearch(sampleCourses, "Database")
    assertEquals(1, linear.results.size)
    assertEquals(3, linear.results.first().id)

    val binary = SearchAlgorithms.binarySearchByTitle(sampleCourses, "Python")
    assertEquals(1, binary.results.size)
    assertEquals(2, binary.results.first().id)

    val bubble = SortAlgorithms.bubbleSort(sampleCourses, SortField.RATING, descending = true)
    assertEquals(2, bubble.results.first().id)

    val merge = SortAlgorithms.mergeSort(sampleCourses, SortField.TITLE, descending = false)
    assertEquals(1, merge.results.first().id)
  }
}
