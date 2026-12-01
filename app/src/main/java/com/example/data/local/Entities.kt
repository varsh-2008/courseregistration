package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "users",
  indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val email: String,
  val passwordHash: String,
  val salt: String,
  val role: String = "student",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "courses",
  indices = [Index(value = ["category"]), Index(value = ["title"])],
)
data class CourseEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val description: String,
  val instructor: String,
  val category: String,
  val duration: String,
  val difficulty: String,
  val price: Double = 0.0,
  val rating: Double = 4.8,
  val enrolledCount: Int = 0,
  val capacity: Int = 50,
  val modulesCount: Int = 8,
) {
  val seatsRemaining: Int get() = (capacity - enrolledCount).coerceAtLeast(0)
  val isFull: Boolean get() = enrolledCount >= capacity
}

@Entity(
  tableName = "enrollments",
  indices = [
    Index(value = ["userId", "courseId"], unique = true),
    Index(value = ["courseId"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["userId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = CourseEntity::class,
      parentColumns = ["id"],
      childColumns = ["courseId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
)
data class EnrollmentEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val userId: Int,
  val courseId: Int,
  val enrolledAt: Long = System.currentTimeMillis(),
  val progress: Int = 0,
  val isCompleted: Boolean = false,
  val completedAt: Long? = null,
)

@Entity(
  tableName = "waitlists",
  indices = [
    Index(value = ["userId", "courseId"], unique = true),
    Index(value = ["courseId"]),
  ],
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["userId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = CourseEntity::class,
      parentColumns = ["id"],
      childColumns = ["courseId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
)
data class WaitlistEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val userId: Int,
  val courseId: Int,
  val joinedAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "viewed_courses",
  indices = [Index(value = ["userId"]), Index(value = ["courseId"])],
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["userId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = CourseEntity::class,
      parentColumns = ["id"],
      childColumns = ["courseId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
)
data class ViewedCourseEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val userId: Int,
  val courseId: Int,
  val viewedAt: Long = System.currentTimeMillis(),
)
