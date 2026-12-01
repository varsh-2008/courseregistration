package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CourseEntity
import com.example.data.local.CourseHubDatabase
import com.example.data.local.EnrollmentEntity
import com.example.data.local.UserEntity
import com.example.data.local.WaitlistEntity
import com.example.data.repository.CancelledEnrollmentRecord
import com.example.data.repository.CourseHubRepository
import com.example.dsa.CategorySet
import com.example.dsa.CourseHashMap
import com.example.dsa.CourseList
import com.example.dsa.HistoryStack
import com.example.dsa.SearchAlgorithm
import com.example.dsa.SearchAlgorithms
import com.example.dsa.SearchExecutionResult
import com.example.dsa.SortAlgorithm
import com.example.dsa.SortAlgorithms
import com.example.dsa.SortExecutionResult
import com.example.dsa.SortField
import com.example.dsa.WaitlistQueue
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EnrolledCourseDetail(
  val enrollment: EnrollmentEntity,
  val course: CourseEntity,
)

data class WaitlistCourseDetail(
  val waitlist: WaitlistEntity,
  val course: CourseEntity,
  val position: Int,
  val queueSize: Int,
)

data class CourseHubUiState(
  val currentUser: UserEntity? = null,
  val allCourses: List<CourseEntity> = emptyList(),
  val filteredCourses: List<CourseEntity> = emptyList(),
  val categories: List<String> = emptyList(),
  val searchQuery: String = "",
  val selectedCategory: String = "All",
  val searchAlgorithm: SearchAlgorithm = SearchAlgorithm.LINEAR,
  val sortAlgorithm: SortAlgorithm = SortAlgorithm.MERGE,
  val sortField: SortField = SortField.TITLE,
  val sortDescending: Boolean = false,
  val lastSearchResult: SearchExecutionResult? = null,
  val lastSortResult: SortExecutionResult? = null,
  val myEnrollments: List<EnrolledCourseDetail> = emptyList(),
  val myWaitlists: List<WaitlistCourseDetail> = emptyList(),
  val recentlyViewedCourses: List<CourseEntity> = emptyList(),
  val undoAvailable: Boolean = false,
  val totalStudents: Int = 0,
  val allEnrollments: List<EnrollmentEntity> = emptyList(),
  val allWaitlists: List<WaitlistEntity> = emptyList(),
  val allUsers: List<UserEntity> = emptyList(),
  val isLoading: Boolean = true,
)

data class DsaPlaygroundState(
  val queueItems: List<String> = listOf("Alex Rivera", "Priya Nair", "Jordan Lee"),
  val queueNote: String = "FIFO Queue ready. Enqueue at rear, dequeue from front in O(1).",
  val stackItemsTopFirst: List<String> = listOf("Applied ML", "SQLite Design", "Python Basics"),
  val stackNote: String = "LIFO Stack ready. Push and pop from top in O(1).",
  val setItems: List<String> = listOf("CS101", "PY201", "DB301"),
  val setNote: String = "HashSet enforces uniqueness in O(1).",
  val hashLookupCourse: CourseEntity? = null,
  val hashLookupNote: String = "Enter a Course ID to perform an O(1) HashMap lookup.",
)

class CourseHubViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: CourseHubRepository

  private val _currentUser = MutableStateFlow<UserEntity?>(null)
  private val _searchQuery = MutableStateFlow("")
  private val _selectedCategory = MutableStateFlow("All")
  private val _searchAlgo = MutableStateFlow(SearchAlgorithm.LINEAR)
  private val _sortAlgo = MutableStateFlow(SortAlgorithm.MERGE)
  private val _sortField = MutableStateFlow(SortField.TITLE)
  private val _sortDescending = MutableStateFlow(false)
  private val _undoStack = HistoryStack<CancelledEnrollmentRecord>(maxSize = 10)
  private val _undoAvailable = MutableStateFlow(false)
  private val _viewedIds = MutableStateFlow<List<Int>>(emptyList())

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  private val _playground = MutableStateFlow(DsaPlaygroundState())
  val playground: StateFlow<DsaPlaygroundState> = _playground.asStateFlow()

  private val courseMap = CourseHashMap()

  init {
    val db = CourseHubDatabase.getInstance(application)
    repository = CourseHubRepository(db.dao())
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  private val filterFlow = combine(
    _searchQuery,
    _selectedCategory,
    _searchAlgo,
    _sortAlgo,
    _sortField,
  ) { q, cat, sAlgo, sortAlgo, sField ->
    FilterParams(q, cat, sAlgo, sortAlgo, sField)
  }

  private val dbFlow = combine(
    repository.allCourses,
    repository.allEnrollments,
    repository.allWaitlists,
    repository.allUsers,
    repository.studentCount,
  ) { courses, enrollments, waitlists, users, studentCount ->
    DbSnapshot(courses, enrollments, waitlists, users, studentCount)
  }

  val uiState: StateFlow<CourseHubUiState> = combine(
    _currentUser,
    dbFlow,
    filterFlow,
    _sortDescending,
    combine(_undoAvailable, _viewedIds) { u, v -> u to v },
  ) { user, db, filter, descending, (undoAvail, viewedIds) ->
    courseMap.loadCourses(db.courses)
    val categories = CategorySet(db.courses).toSortedList()
    val categoryFiltered = CourseList(db.courses).filterByCategory(filter.category)

    val searchRes = if (filter.query.isNotBlank()) {
      when (filter.searchAlgo) {
        SearchAlgorithm.LINEAR -> SearchAlgorithms.linearSearch(categoryFiltered, filter.query)
        SearchAlgorithm.BINARY -> SearchAlgorithms.binarySearchByTitle(categoryFiltered, filter.query)
      }
    } else null

    val afterSearch = searchRes?.results ?: categoryFiltered
    val effectiveDesc = descending || (filter.sortField != SortField.TITLE && !descending)
    val sortRes = when (filter.sortAlgo) {
      SortAlgorithm.MERGE -> SortAlgorithms.mergeSort(afterSearch, filter.sortField, effectiveDesc)
      SortAlgorithm.BUBBLE -> SortAlgorithms.bubbleSort(afterSearch, filter.sortField, effectiveDesc)
    }

    val myEnr = if (user != null) {
      db.enrollments
        .filter { it.userId == user.id }
        .mapNotNull { enr -> courseMap.getCourse(enr.courseId)?.let { EnrolledCourseDetail(enr, it) } }
    } else emptyList()

    val myWl = if (user != null) {
      db.waitlists
        .filter { it.userId == user.id }
        .mapNotNull { wl ->
          val course = courseMap.getCourse(wl.courseId) ?: return@mapNotNull null
          val courseQueue = db.waitlists.filter { it.courseId == wl.courseId }.sortedBy { it.id }
          val pos = (courseQueue.indexOfFirst { it.userId == user.id } + 1).coerceAtLeast(1)
          WaitlistCourseDetail(wl, course, pos, courseQueue.size)
        }
    } else emptyList()

    val viewedStack = HistoryStack<CourseEntity>(maxSize = 10)
    for (cid in viewedIds) {
      courseMap.getCourse(cid)?.let { viewedStack.push(it) }
    }
    val recentUnique = viewedStack.toListTopFirst().distinctBy { it.id }

    CourseHubUiState(
      currentUser = user,
      allCourses = db.courses,
      filteredCourses = sortRes.results,
      categories = categories,
      searchQuery = filter.query,
      selectedCategory = filter.category,
      searchAlgorithm = filter.searchAlgo,
      sortAlgorithm = filter.sortAlgo,
      sortField = filter.sortField,
      sortDescending = effectiveDesc,
      lastSearchResult = searchRes,
      lastSortResult = sortRes,
      myEnrollments = myEnr,
      myWaitlists = myWl,
      recentlyViewedCourses = recentUnique,
      undoAvailable = undoAvail,
      totalStudents = db.studentCount,
      allEnrollments = db.enrollments,
      allWaitlists = db.waitlists,
      allUsers = db.users,
      isLoading = false,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = CourseHubUiState(),
  )

  fun setSearchQuery(q: String) { _searchQuery.value = q }
  fun setSelectedCategory(cat: String) { _selectedCategory.value = cat }
  fun setSearchAlgorithm(algo: SearchAlgorithm) { _searchAlgo.value = algo }
  fun setSortAlgorithm(algo: SortAlgorithm) { _sortAlgo.value = algo }
  fun setSortField(field: SortField) {
    _sortField.value = field
    _sortDescending.value = field != SortField.TITLE
  }

  fun login(email: String, password: String, onSuccess: (UserEntity) -> Unit = {}) {
    viewModelScope.launch {
      repository.login(email, password)
        .onSuccess { user ->
          _currentUser.value = user
          _events.emit("Welcome back, ${user.name}!")
          onSuccess(user)
        }
        .onFailure { _events.emit(it.message ?: "Login failed") }
    }
  }

  fun register(name: String, email: String, password: String, onSuccess: (UserEntity) -> Unit = {}) {
    viewModelScope.launch {
      repository.registerStudent(name, email, password)
        .onSuccess { user ->
          _currentUser.value = user
          _events.emit("Account created for ${user.name}!")
          onSuccess(user)
        }
        .onFailure { _events.emit(it.message ?: "Registration failed") }
    }
  }

  fun logout() {
    _currentUser.value = null
    _viewedIds.value = emptyList()
    while (!_undoStack.isEmpty()) _undoStack.pop()
    _undoAvailable.value = false
    emitMessage("Signed out.")
  }

  fun recordCourseView(courseId: Int) {
    _viewedIds.value = (_viewedIds.value + courseId).takeLast(20)
    val user = _currentUser.value ?: return
    viewModelScope.launch {
      repository.recordCourseView(user.id, courseId)
    }
  }

  fun enroll(courseId: Int) {
    val user = _currentUser.value ?: run {
      emitMessage("Please sign in first to enroll.")
      return
    }
    viewModelScope.launch {
      repository.enroll(user.id, courseId)
        .onSuccess { emitMessage(it) }
        .onFailure { emitMessage(it.message ?: "Enrollment failed.") }
    }
  }

  fun cancelEnrollment(courseId: Int) {
    val user = _currentUser.value ?: return
    viewModelScope.launch {
      repository.cancelEnrollment(user.id, courseId)
        .onSuccess { record ->
          _undoStack.push(record)
          _undoAvailable.value = true
          emitMessage("Cancelled ${record.courseTitle}. Undo available via Stack.")
        }
        .onFailure { emitMessage(it.message ?: "Could not cancel enrollment.") }
    }
  }

  fun undoLastCancellation() {
    val user = _currentUser.value ?: return
    val record = _undoStack.pop()
    _undoAvailable.value = !_undoStack.isEmpty()
    if (record == null) {
      emitMessage("Undo Stack is empty.")
      return
    }
    viewModelScope.launch {
      repository.restoreCancelledEnrollment(user.id, record)
        .onSuccess { emitMessage(it) }
        .onFailure { emitMessage(it.message ?: "Could not undo cancellation.") }
    }
  }

  fun updateProgress(courseId: Int, progress: Int) {
    val user = _currentUser.value ?: return
    viewModelScope.launch {
      repository.updateProgress(user.id, courseId, progress)
    }
  }

  fun markCompleted(courseId: Int) {
    val user = _currentUser.value ?: return
    viewModelScope.launch {
      repository.markCompleted(user.id, courseId)
      emitMessage("Course marked as completed!")
    }
  }

  fun joinWaitlist(courseId: Int) {
    val user = _currentUser.value ?: run {
      emitMessage("Please sign in to join the waitlist.")
      return
    }
    viewModelScope.launch {
      repository.joinWaitlist(user.id, courseId)
        .onSuccess { pos -> emitMessage("Added to FIFO Waitlist Queue at position #$pos.") }
        .onFailure { emitMessage(it.message ?: "Waitlist error.") }
    }
  }

  fun leaveWaitlist(courseId: Int) {
    val user = _currentUser.value ?: return
    viewModelScope.launch {
      repository.leaveWaitlist(user.id, courseId)
      emitMessage("Removed from waitlist queue.")
    }
  }

  // Admin Operations
  fun adminSaveCourse(course: CourseEntity) {
    viewModelScope.launch {
      if (course.id == 0) {
        repository.adminCreateCourse(course)
        emitMessage("Created course '${course.title}'.")
      } else {
        repository.adminUpdateCourse(course)
        emitMessage("Updated course '${course.title}'.")
      }
    }
  }

  fun adminDeleteCourse(courseId: Int) {
    viewModelScope.launch {
      repository.adminDeleteCourse(courseId)
      emitMessage("Course deleted.")
    }
  }

  fun adminPromoteWaitlist(courseId: Int) {
    viewModelScope.launch {
      repository.adminPromoteWaitlist(courseId)
        .onSuccess { emitMessage(it) }
        .onFailure { emitMessage(it.message ?: "Waitlist empty.") }
    }
  }

  // Interactive DSA Explorer Playgrounds
  fun queueEnqueue(name: String) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    val q = WaitlistQueue(_playground.value.queueItems)
    q.enqueue(clean)
    _playground.value = _playground.value.copy(
      queueItems = q.toList(),
      queueNote = "Enqueued '$clean' at rear in O(1).",
    )
  }

  fun queueDequeue() {
    val q = WaitlistQueue(_playground.value.queueItems)
    val removed = q.dequeue()
    _playground.value = _playground.value.copy(
      queueItems = q.toList(),
      queueNote = if (removed != null) "Dequeued '$removed' from front in O(1)." else "Queue is empty.",
    )
  }

  fun stackPush(title: String) {
    val clean = title.trim()
    if (clean.isEmpty()) return
    val st = HistoryStack(12, _playground.value.stackItemsTopFirst.reversed())
    st.push(clean)
    _playground.value = _playground.value.copy(
      stackItemsTopFirst = st.toListTopFirst(),
      stackNote = "Pushed '$clean' onto top of Stack in O(1).",
    )
  }

  fun stackPop() {
    val st = HistoryStack(12, _playground.value.stackItemsTopFirst.reversed())
    val popped = st.pop()
    _playground.value = _playground.value.copy(
      stackItemsTopFirst = st.toListTopFirst(),
      stackNote = if (popped != null) "Popped '$popped' from top of Stack in O(1)." else "Stack is empty.",
    )
  }

  fun setAdd(code: String) {
    val clean = code.trim().uppercase()
    if (clean.isEmpty()) return
    val current = _playground.value.setItems
    if (current.contains(clean)) {
      _playground.value = _playground.value.copy(
        setNote = "Duplicate '$clean' rejected in O(1) by HashSet!",
      )
    } else {
      _playground.value = _playground.value.copy(
        setItems = current + clean,
        setNote = "Added '$clean' to HashSet in O(1).",
      )
    }
  }

  fun hashMapLookup(courseIdText: String) {
    val id = courseIdText.trim().toIntOrNull()
    if (id == null) {
      _playground.value = _playground.value.copy(
        hashLookupCourse = null,
        hashLookupNote = "Enter a valid numeric Course ID (e.g., 1..14).",
      )
      return
    }
    val found = courseMap.getCourse(id)
    _playground.value = _playground.value.copy(
      hashLookupCourse = found,
      hashLookupNote = if (found != null) {
        "O(1) HashMap hit for key=$id (${courseMap.size()} keys indexed)."
      } else {
        "O(1) HashMap miss: key=$id not found."
      },
    )
  }

  fun emitMessage(msg: String) {
    viewModelScope.launch { _events.emit(msg) }
  }

  private data class FilterParams(
    val query: String,
    val category: String,
    val searchAlgo: SearchAlgorithm,
    val sortAlgo: SortAlgorithm,
    val sortField: SortField,
  )

  private data class DbSnapshot(
    val courses: List<CourseEntity>,
    val enrollments: List<EnrollmentEntity>,
    val waitlists: List<WaitlistEntity>,
    val users: List<UserEntity>,
    val studentCount: Int,
  )
}
