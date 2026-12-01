package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
  entities = [
    UserEntity::class,
    CourseEntity::class,
    EnrollmentEntity::class,
    WaitlistEntity::class,
    ViewedCourseEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class CourseHubDatabase : RoomDatabase() {
  abstract fun dao(): CourseHubDao

  companion object {
    @Volatile private var INSTANCE: CourseHubDatabase? = null

    fun getInstance(context: Context): CourseHubDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          CourseHubDatabase::class.java,
          "coursehub_android.db",
        )
          .addCallback(SeedCallback(context.applicationContext))
          .build()
        INSTANCE = instance
        instance
      }
    }

    suspend fun ensureSeeded(dao: CourseHubDao) {
      if (dao.countUsers() == 0) {
        val adminSalt = PasswordHasher.generateSalt()
        val studentSalt = PasswordHasher.generateSalt()
        val priyaSalt = PasswordHasher.generateSalt()
        dao.insertUser(
          UserEntity(
            name = "CourseHub Admin",
            email = "admin@coursehub.edu",
            passwordHash = PasswordHasher.hashPassword("Admin@123", adminSalt),
            salt = adminSalt,
            role = "admin",
          )
        )
        dao.insertUser(
          UserEntity(
            name = "Alex Rivera",
            email = "alex@coursehub.edu",
            passwordHash = PasswordHasher.hashPassword("Student@123", studentSalt),
            salt = studentSalt,
            role = "student",
          )
        )
        dao.insertUser(
          UserEntity(
            name = "Priya Nair",
            email = "priya@coursehub.edu",
            passwordHash = PasswordHasher.hashPassword("Student@123", priyaSalt),
            salt = priyaSalt,
            role = "student",
          )
        )
      }
      if (dao.countCourses() == 0) {
        dao.insertCourses(SeedCourses)
      }
    }
  }

  private class SeedCallback(private val appContext: Context) : Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
      super.onCreate(db)
      CoroutineScope(Dispatchers.IO).launch {
        ensureSeeded(getInstance(appContext).dao())
      }
    }
  }
}

val SeedCourses = listOf(
  CourseEntity(
    title = "Python Programming & Data Structures",
    description = "Master Python fundamentals, lists, dictionaries, sets, stacks, queues, recursion, and algorithm analysis with hands-on projects.",
    instructor = "Dr. Elena Vance",
    category = "Python",
    duration = "8 Weeks",
    difficulty = "Beginner",
    price = 0.0,
    rating = 4.9,
    enrolledCount = 1420,
    capacity = 1500,
    modulesCount = 12,
  ),
  CourseEntity(
    title = "Flask REST APIs & Backend Engineering",
    description = "Build production-grade REST APIs using Python Flask, SQLite schemas, session authentication, and modular blueprint architecture.",
    instructor = "Marcus Chen",
    category = "Python",
    duration = "6 Weeks",
    difficulty = "Intermediate",
    price = 0.0,
    rating = 4.8,
    enrolledCount = 890,
    capacity = 950,
    modulesCount = 9,
  ),
  CourseEntity(
    title = "Java Object-Oriented Systems",
    description = "Deep dive into Java classes, interfaces, generics, collections framework, exception handling, and clean software design.",
    instructor = "Prof. David Kim",
    category = "Java",
    duration = "10 Weeks",
    difficulty = "Beginner",
    price = 0.0,
    rating = 4.7,
    enrolledCount = 1105,
    capacity = 1200,
    modulesCount = 14,
  ),
  CourseEntity(
    title = "Spring Boot Microservices Architecture",
    description = "Design scalable Java enterprise services with Spring Boot, REST controllers, JPA persistence, and automated testing.",
    instructor = "Sophia Patel",
    category = "Java",
    duration = "8 Weeks",
    difficulty = "Advanced",
    price = 29.0,
    rating = 4.8,
    enrolledCount = 640,
    capacity = 700,
    modulesCount = 11,
  ),
  CourseEntity(
    title = "Modern React & Vite Frontend Studio",
    description = "Create fast, accessible single-page applications with React hooks, component composition, CSS architecture, and Fetch API integration.",
    instructor = "Liam O'Connor",
    category = "Web Development",
    duration = "7 Weeks",
    difficulty = "Beginner",
    price = 0.0,
    rating = 4.9,
    enrolledCount = 1680,
    capacity = 1800,
    modulesCount = 10,
  ),
  CourseEntity(
    title = "Full-Stack Web Systems & Accessibility",
    description = "Connect responsive web interfaces to RESTful backends with semantic HTML, modern CSS grids, and secure state management.",
    instructor = "Hannah Brooks",
    category = "Web Development",
    duration = "9 Weeks",
    difficulty = "Intermediate",
    price = 0.0,
    rating = 4.7,
    enrolledCount = 760,
    capacity = 800,
    modulesCount = 12,
  ),
  CourseEntity(
    title = "Applied Machine Learning with Python",
    description = "Explore supervised and unsupervised learning, regression, decision trees, model evaluation, and feature engineering.",
    instructor = "Dr. Arjun Mehta",
    category = "AI and Machine Learning",
    duration = "10 Weeks",
    difficulty = "Intermediate",
    price = 0.0,
    rating = 4.9,
    enrolledCount = 1310,
    capacity = 1350,
    modulesCount = 15,
  ),
  CourseEntity(
    title = "Neural Networks & Deep Learning Lab",
    description = "Understand backpropagation, convolutional networks, sequence modeling, and optimization techniques from first principles.",
    instructor = "Dr. Clara Rossi",
    category = "AI and Machine Learning",
    duration = "12 Weeks",
    difficulty = "Advanced",
    price = 39.0,
    rating = 4.8,
    enrolledCount = 50,
    capacity = 50, // Full for Waitlist Queue demo
    modulesCount = 16,
  ),
  CourseEntity(
    title = "Data Science Foundations & Visualization",
    description = "Clean, analyze, and present real-world datasets using statistical reasoning, exploratory workflows, and clear visual storytelling.",
    instructor = "Nadia Al-Mansoor",
    category = "Data Science",
    duration = "6 Weeks",
    difficulty = "Beginner",
    price = 0.0,
    rating = 4.8,
    enrolledCount = 980,
    capacity = 1000,
    modulesCount = 8,
  ),
  CourseEntity(
    title = "Statistical Inference & Predictive Modeling",
    description = "Master hypothesis testing, confidence intervals, A/B experimentation, and time-series forecasting for data teams.",
    instructor = "Prof. Robert Klein",
    category = "Data Science",
    duration = "8 Weeks",
    difficulty = "Intermediate",
    price = 0.0,
    rating = 4.6,
    enrolledCount = 540,
    capacity = 600,
    modulesCount = 10,
  ),
  CourseEntity(
    title = "SQLite & Relational Database Design",
    description = "Learn normalization, entity-relationship modeling, primary and foreign keys, B-tree indexes, and query optimization.",
    instructor = "Grace Tan",
    category = "Database",
    duration = "5 Weeks",
    difficulty = "Beginner",
    price = 0.0,
    rating = 4.9,
    enrolledCount = 1210,
    capacity = 1250,
    modulesCount = 8,
  ),
  CourseEntity(
    title = "Distributed Databases & Indexing Internals",
    description = "Examine ACID transactions, write-ahead logs, concurrency control, partitioning, and replication strategies.",
    instructor = "Victor Alvarez",
    category = "Database",
    duration = "9 Weeks",
    difficulty = "Advanced",
    price = 24.0,
    rating = 4.7,
    enrolledCount = 415,
    capacity = 500,
    modulesCount = 12,
  ),
  CourseEntity(
    title = "Cybersecurity Fundamentals & Defense",
    description = "Understand threat modeling, network security, password hashing, OWASP Top 10 protections, and secure coding habits.",
    instructor = "Maya Lin",
    category = "Cybersecurity",
    duration = "7 Weeks",
    difficulty = "Beginner",
    price = 0.0,
    rating = 4.9,
    enrolledCount = 1095,
    capacity = 1150,
    modulesCount = 10,
  ),
  CourseEntity(
    title = "Applied Cryptography & Network Security",
    description = "Study symmetric and asymmetric encryption, TLS handshakes, digital signatures, and authentication protocols.",
    instructor = "Samuel Adeyemi",
    category = "Cybersecurity",
    duration = "8 Weeks",
    difficulty = "Intermediate",
    price = 0.0,
    rating = 4.8,
    enrolledCount = 40,
    capacity = 40, // Full for Waitlist Queue demo
    modulesCount = 11,
  ),
)
