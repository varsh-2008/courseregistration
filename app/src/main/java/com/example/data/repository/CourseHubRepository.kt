package com.example.data.repository

import com.example.data.local.CourseEntity
import com.example.data.local.CourseHubDao
import com.example.data.local.CourseHubDatabase
import com.example.data.local.EnrollmentEntity
import com.example.data.local.PasswordHasher
import com.example.data.local.UserEntity
import com.example.data.local.ViewedCourseEntity
import com.example.data.local.WaitlistEntity
import com.example.dsa.EnrollmentSet
import com.example.dsa.WaitlistQueue
import kotlinx.coroutines.flow.Flow

data class CancelledEnrollmentRecord(
  val courseId: Int,
  val courseTitle: String,
  val enrolledAt: Long,
  val progress: Int,
  val isCompleted: Boolean,
  val completedAt: Long?,
)

class CourseHubRepository(private val dao: CourseHubDao) {
  val allCourses: Flow<List<CourseEntity>> = dao.observeAllCourses()
  val allUsers: Flow<List<UserEntity>> = dao.observeAllUsers()
  val allEnrollments: Flow<List<EnrollmentEntity>> = dao.observeAllEnrollments()
  val allWaitlists: Flow<List<WaitlistEntity>> = dao.observeAllWaitlists()
  val studentCount: Flow<Int> = dao.observeStudentCount()

  suspend fun ensureSeeded() {
    CourseHubDatabase.ensureSeeded(dao)
  }

  fun observeEnrollmentsForUser(userId: Int): Flow<List<EnrollmentEntity>> =
    dao.observeEnrollmentsForUser(userId)

  fun observeViewedForUser(userId: Int): Flow<List<ViewedCourseEntity>> =
    dao.observeViewedForUser(userId)

  suspend fun registerStudent(name: String, email: String, password: String): Result<UserEntity> {
    val cleanEmail = email.trim().lowercase()
    if (name.trim().length < 2) return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return Result.failure(IllegalArgumentException("Please enter a valid email address."))
    }
    if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
    if (dao.getUserByEmail(cleanEmail) != null) {
      return Result.failure(IllegalStateException("An account with this email already exists."))
    }

    val salt = PasswordHasher.generateSalt()
    val hash = PasswordHasher.hashPassword(password, salt)
    val user = UserEntity(
      name = name.trim(),
      email = cleanEmail,
      passwordHash = hash,
      salt = salt,
      role = "student",
    )
    val id = dao.insertUser(user).toInt()
    return Result.success(user.copy(id = id))
  }

  suspend fun login(email: String, password: String): Result<UserEntity> {
    val cleanEmail = email.trim().lowercase()
    val user = dao.getUserByEmail(cleanEmail)
      ?: return Result.failure(IllegalArgumentException("Invalid email or password."))
    if (!PasswordHasher.verifyPassword(password, user.salt, user.passwordHash)) {
      return Result.failure(IllegalArgumentException("Invalid email or password."))
    }
    return Result.success(user)
  }

  suspend fun recordCourseView(userId: Int, courseId: Int) {
    dao.insertViewedCourse(ViewedCourseEntity(userId = userId, courseId = courseId))
  }

  suspend fun enroll(userId: Int, courseId: Int): Result<String> {
    val course = dao.getCourseById(courseId)
      ?: return Result.failure(IllegalStateException("Course not found."))

    // Use EnrollmentSet for duplicate prevention
    val existing = dao.getEnrollment(userId, courseId)
    val enrolledSet = EnrollmentSet(if (existing != null) listOf(courseId) else emptyList())
    if (enrolledSet.contains(courseId)) {
      return Result.failure(IllegalStateException("Already enrolled (duplicate prevented by Set)."))
    }
    if (course.isFull) {
      return Result.failure(IllegalStateException("Course capacity is full. Join the Waitlist Queue instead."))
    }

    dao.insertEnrollment(EnrollmentEntity(userId = userId, courseId = courseId))
    dao.updateCourse(course.copy(enrolledCount = course.enrolledCount + 1))
    dao.deleteWaitlistForUser(userId, courseId)
    return Result.success("Enrolled in ${course.title}")
  }

  suspend fun cancelEnrollment(userId: Int, courseId: Int): Result<CancelledEnrollmentRecord> {
    val enrollment = dao.getEnrollment(userId, courseId)
      ?: return Result.failure(IllegalStateException("Enrollment not found."))
    val course = dao.getCourseById(courseId)
      ?: return Result.failure(IllegalStateException("Course not found."))

    val record = CancelledEnrollmentRecord(
      courseId = courseId,
      courseTitle = course.title,
      enrolledAt = enrollment.enrolledAt,
      progress = enrollment.progress,
      isCompleted = enrollment.isCompleted,
      completedAt = enrollment.completedAt,
    )

    dao.deleteEnrollment(userId, courseId)
    val updatedCourse = course.copy(enrolledCount = (course.enrolledCount - 1).coerceAtLeast(0))
    dao.updateCourse(updatedCourse)

    // Promote first student from FIFO Waitlist Queue if any waiting
    promoteNextFromWaitlist(courseId)

    return Result.success(record)
  }

  suspend fun restoreCancelledEnrollment(userId: Int, record: CancelledEnrollmentRecord): Result<String> {
    val course = dao.getCourseById(record.courseId)
      ?: return Result.failure(IllegalStateException("Course no longer exists."))
    if (course.isFull) {
      return Result.failure(IllegalStateException("Seat was claimed by the waitlist queue; course is full."))
    }
    if (dao.getEnrollment(userId, record.courseId) != null) {
      return Result.failure(IllegalStateException("Already enrolled in ${record.courseTitle}."))
    }
    dao.insertEnrollment(
      EnrollmentEntity(
        userId = userId,
        courseId = record.courseId,
        enrolledAt = record.enrolledAt,
        progress = record.progress,
        isCompleted = record.isCompleted,
        completedAt = record.completedAt,
      )
    )
    dao.updateCourse(course.copy(enrolledCount = course.enrolledCount + 1))
    return Result.success("Restored ${record.courseTitle} from Undo Stack.")
  }

  suspend fun updateProgress(userId: Int, courseId: Int, progress: Int) {
    val enr = dao.getEnrollment(userId, courseId) ?: return
    val clamped = progress.coerceIn(0, 100)
    val completed = clamped == 100
    dao.updateEnrollment(
      enr.copy(
        progress = clamped,
        isCompleted = completed,
        completedAt = if (completed) enr.completedAt ?: System.currentTimeMillis() else null,
      )
    )
  }

  suspend fun markCompleted(userId: Int, courseId: Int) {
    updateProgress(userId, courseId, 100)
  }

  suspend fun joinWaitlist(userId: Int, courseId: Int): Result<Int> {
    if (dao.getEnrollment(userId, courseId) != null) {
      return Result.failure(IllegalStateException("Already enrolled in this course."))
    }
    if (dao.getWaitlistEntry(userId, courseId) != null) {
      return Result.failure(IllegalStateException("Already in the waitlist queue."))
    }
    dao.insertWaitlist(WaitlistEntity(userId = userId, courseId = courseId))
    val queue = WaitlistQueue(dao.getWaitlistForCourse(courseId))
    return Result.success(queue.size())
  }

  suspend fun leaveWaitlist(userId: Int, courseId: Int) {
    dao.deleteWaitlistForUser(userId, courseId)
  }

  suspend fun promoteNextFromWaitlist(courseId: Int): String? {
    val entries = dao.getWaitlistForCourse(courseId)
    val queue = WaitlistQueue(entries)
    val next = queue.dequeue() ?: return null
    val course = dao.getCourseById(courseId) ?: return null
    if (course.isFull) return null

    dao.deleteWaitlistById(next.id)
    if (dao.getEnrollment(next.userId, courseId) == null) {
      dao.insertEnrollment(EnrollmentEntity(userId = next.userId, courseId = courseId))
      dao.updateCourse(course.copy(enrolledCount = course.enrolledCount + 1))
    }
    val user = dao.getUserById(next.userId)
    return user?.name ?: "Student"
  }

  suspend fun adminCreateCourse(course: CourseEntity): Long {
    return dao.insertCourse(course)
  }

  suspend fun adminUpdateCourse(course: CourseEntity) {
    dao.updateCourse(course)
    // Auto-promote waitlisted students if capacity expanded
    var current = dao.getCourseById(course.id) ?: return
    while (!current.isFull) {
      val promoted = promoteNextFromWaitlist(course.id) ?: break
      if (promoted.isEmpty()) break
      current = dao.getCourseById(course.id) ?: break
    }
  }

  suspend fun adminDeleteCourse(courseId: Int) {
    dao.deleteCourseById(courseId)
  }

  suspend fun adminPromoteWaitlist(courseId: Int): Result<String> {
    val course = dao.getCourseById(courseId)
      ?: return Result.failure(IllegalStateException("Course not found."))
    if (course.isFull) {
      dao.updateCourse(course.copy(capacity = course.capacity + 1))
    }
    val name = promoteNextFromWaitlist(courseId)
      ?: return Result.failure(IllegalStateException("Waitlist queue is empty."))
    return Result.success("Promoted $name from Waitlist Queue.")
  }
}
