package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseHubDao {
  // Users
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun getUserByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun getUserById(id: Int): UserEntity?

  @Query("SELECT * FROM users")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT COUNT(*) FROM users WHERE role = 'student'")
  fun observeStudentCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity): Long

  @Query("SELECT COUNT(*) FROM users")
  suspend fun countUsers(): Int

  // Courses
  @Query("SELECT * FROM courses ORDER BY id ASC")
  fun observeAllCourses(): Flow<List<CourseEntity>>

  @Query("SELECT * FROM courses ORDER BY id ASC")
  suspend fun getAllCoursesOnce(): List<CourseEntity>

  @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
  suspend fun getCourseById(id: Int): CourseEntity?

  @Query("SELECT COUNT(*) FROM courses")
  suspend fun countCourses(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCourse(course: CourseEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCourses(courses: List<CourseEntity>)

  @Update
  suspend fun updateCourse(course: CourseEntity)

  @Delete
  suspend fun deleteCourse(course: CourseEntity)

  @Query("DELETE FROM courses WHERE id = :courseId")
  suspend fun deleteCourseById(courseId: Int)

  // Enrollments
  @Query("SELECT * FROM enrollments ORDER BY enrolledAt DESC")
  fun observeAllEnrollments(): Flow<List<EnrollmentEntity>>

  @Query("SELECT * FROM enrollments WHERE userId = :userId ORDER BY enrolledAt DESC")
  fun observeEnrollmentsForUser(userId: Int): Flow<List<EnrollmentEntity>>

  @Query("SELECT * FROM enrollments WHERE userId = :userId AND courseId = :courseId LIMIT 1")
  suspend fun getEnrollment(userId: Int, courseId: Int): EnrollmentEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertEnrollment(enrollment: EnrollmentEntity): Long

  @Update
  suspend fun updateEnrollment(enrollment: EnrollmentEntity)

  @Query("DELETE FROM enrollments WHERE userId = :userId AND courseId = :courseId")
  suspend fun deleteEnrollment(userId: Int, courseId: Int)

  // Waitlists
  @Query("SELECT * FROM waitlists ORDER BY courseId ASC, id ASC")
  fun observeAllWaitlists(): Flow<List<WaitlistEntity>>

  @Query("SELECT * FROM waitlists WHERE courseId = :courseId ORDER BY id ASC")
  suspend fun getWaitlistForCourse(courseId: Int): List<WaitlistEntity>

  @Query("SELECT * FROM waitlists WHERE userId = :userId AND courseId = :courseId LIMIT 1")
  suspend fun getWaitlistEntry(userId: Int, courseId: Int): WaitlistEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertWaitlist(entry: WaitlistEntity): Long

  @Query("DELETE FROM waitlists WHERE id = :id")
  suspend fun deleteWaitlistById(id: Int)

  @Query("DELETE FROM waitlists WHERE userId = :userId AND courseId = :courseId")
  suspend fun deleteWaitlistForUser(userId: Int, courseId: Int)

  // Viewed courses (for Stack history)
  @Query("SELECT * FROM viewed_courses WHERE userId = :userId ORDER BY id ASC")
  fun observeViewedForUser(userId: Int): Flow<List<ViewedCourseEntity>>

  @Insert
  suspend fun insertViewedCourse(viewed: ViewedCourseEntity)
}
