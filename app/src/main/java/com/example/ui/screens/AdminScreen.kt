package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CourseEntity
import com.example.ui.CourseHubUiState
import com.example.ui.components.KpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning

@Composable
fun AdminScreen(
  state: CourseHubUiState,
  onOpenAuth: () -> Unit,
  onSaveCourse: (CourseEntity) -> Unit,
  onDeleteCourse: (Int) -> Unit,
  onPromoteWaitlist: (Int) -> Unit,
) {
  val user = state.currentUser
  if (user == null || user.role != "admin") {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
          Spacer(modifier = Modifier.height(12.dp))
          Text("Admin Panel", style = MaterialTheme.typography.headlineSmall)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Sign in with Admin credentials (admin@coursehub.edu / Admin@123) to manage courses, capacity, enrollments, and waitlists.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = onOpenAuth,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_signin_button"),
          ) {
            Text("Go to Admin Sign In")
          }
        }
      }
    }
    return
  }

  var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
  var showDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          StatusPill("Administrator Panel")
          Spacer(modifier = Modifier.height(4.dp))
          Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium)
        }
        Button(
          onClick = {
            editingCourse = CourseEntity(
              title = "",
              description = "",
              instructor = "",
              category = "Python",
              duration = "6 Weeks",
              difficulty = "Beginner",
              capacity = 50,
            )
            showDialog = true
          },
          modifier = Modifier
            .height(48.dp)
            .testTag("admin_add_course_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add Course")
        }
      }
    }

    // Analytics KPIs
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard("Students", "${state.totalStudents}", Icons.Rounded.Group, Modifier.weight(1f))
        KpiCard("Courses", "${state.allCourses.size}", Icons.Rounded.Book, Modifier.weight(1f))
        KpiCard("Enrolled", "${state.allEnrollments.size}", Icons.Rounded.CheckCircle, Modifier.weight(1f))
        KpiCard("Waitlist", "${state.allWaitlists.size}", Icons.Rounded.Schedule, Modifier.weight(1f))
      }
    }

    // Waitlist Queue Management
    item {
      Text("Waitlist Queue Management", style = MaterialTheme.typography.titleLarge)
    }
    if (state.allWaitlists.isEmpty()) {
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(
            text = "No students are currently waiting in any course queue.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      }
    } else {
      items(state.allWaitlists, key = { "wl_${it.id}" }) { wl ->
        val studentName = state.allUsers.firstOrNull { it.id == wl.userId }?.name ?: "Student #${wl.userId}"
        val courseTitle = state.allCourses.firstOrNull { it.id == wl.courseId }?.title ?: "Course #${wl.courseId}"
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              StatusPill("Queued", AmberSoft, AmberWarning)
              Spacer(modifier = Modifier.height(4.dp))
              Text(studentName, style = MaterialTheme.typography.titleSmall)
              Text(courseTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(
              onClick = { onPromoteWaitlist(wl.courseId) },
              modifier = Modifier.height(48.dp),
            ) {
              Text("Promote")
            }
          }
        }
      }
    }

    // Course & Capacity Management
    item {
      Text("Course & Capacity Management", style = MaterialTheme.typography.titleLarge)
    }

    items(state.allCourses, key = { "admin_c_${it.id}" }) { course ->
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(course.title, style = MaterialTheme.typography.titleSmall)
            Text(
              text = "${course.category} • ${course.enrolledCount}/${course.capacity} seats",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row {
            IconButton(
              onClick = {
                editingCourse = course
                showDialog = true
              },
              modifier = Modifier.testTag("admin_edit_${course.id}"),
            ) {
              Icon(Icons.Rounded.Edit, contentDescription = "Edit course")
            }
            IconButton(
              onClick = { onDeleteCourse(course.id) },
              modifier = Modifier.testTag("admin_delete_${course.id}"),
            ) {
              Icon(Icons.Rounded.Delete, contentDescription = "Delete course", tint = MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  if (showDialog && editingCourse != null) {
    CourseEditorDialog(
      initial = editingCourse!!,
      onDismiss = { showDialog = false },
      onSave = { updated ->
        onSaveCourse(updated)
        showDialog = false
      },
    )
  }
}

@Composable
private fun CourseEditorDialog(
  initial: CourseEntity,
  onDismiss: () -> Unit,
  onSave: (CourseEntity) -> Unit,
) {
  var title by remember { mutableStateOf(initial.title) }
  var description by remember { mutableStateOf(initial.description) }
  var instructor by remember { mutableStateOf(initial.instructor) }
  var category by remember { mutableStateOf(initial.category) }
  var duration by remember { mutableStateOf(initial.duration) }
  var difficulty by remember { mutableStateOf(initial.difficulty) }
  var capacityText by remember { mutableStateOf(initial.capacity.toString()) }
  var priceText by remember { mutableStateOf(initial.price.toInt().toString()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial.id == 0) "Add New Course" else "Edit Course") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
        OutlinedTextField(value = instructor, onValueChange = { instructor = it }, label = { Text("Instructor") }, singleLine = true)
        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
        OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration") }, singleLine = true)
        OutlinedTextField(value = difficulty, onValueChange = { difficulty = it }, label = { Text("Difficulty") }, singleLine = true)
        OutlinedTextField(value = capacityText, onValueChange = { capacityText = it }, label = { Text("Capacity") }, singleLine = true)
        OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price ($)") }, singleLine = true)
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 3)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isBlank() || instructor.isBlank()) return@Button
          val cap = (capacityText.toIntOrNull() ?: 50).coerceAtLeast(initial.enrolledCount.coerceAtLeast(1))
          val price = (priceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
          onSave(
            initial.copy(
              title = title.trim(),
              description = description.trim().ifEmpty { "Course curriculum for $title" },
              instructor = instructor.trim(),
              category = category.trim().ifEmpty { "Python" },
              duration = duration.trim().ifEmpty { "6 Weeks" },
              difficulty = difficulty.trim().ifEmpty { "Beginner" },
              capacity = cap,
              price = price,
            )
          )
        },
        modifier = Modifier.testTag("admin_save_course_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
