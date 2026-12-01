package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.CourseHubUiState
import com.example.ui.components.CourseCard
import com.example.ui.components.KpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import java.text.DateFormat
import java.util.Date

@Composable
fun DashboardScreen(
  state: CourseHubUiState,
  onOpenAuth: () -> Unit,
  onBrowseCatalog: () -> Unit,
  onSelectCourse: (Int) -> Unit,
  onProgressChange: (Int, Int) -> Unit,
  onMarkComplete: (Int) -> Unit,
  onCancelEnrollment: (Int) -> Unit,
  onUndoCancel: () -> Unit,
  onLeaveWaitlist: (Int) -> Unit,
) {
  val user = state.currentUser
  if (user == null) {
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
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            Icons.Rounded.Book,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text("Student Dashboard", style = MaterialTheme.typography.headlineSmall)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Sign in or register to view enrolled courses, progress, recently viewed Stack, and waitlist queues.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = onOpenAuth,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("dashboard_signin_button"),
          ) {
            Text("Sign In / Register")
          }
        }
      }
    }
    return
  }

  val enrolledIds = state.myEnrollments.map { it.course.id }.toSet()
  val completedCount = state.myEnrollments.count { it.enrollment.isCompleted }
  val avgProgress = if (state.myEnrollments.isEmpty()) 0 else {
    state.myEnrollments.sumOf { it.enrollment.progress } / state.myEnrollments.size
  }
  val recommended = state.allCourses.filter { it.id !in enrolledIds }.sortedByDescending { it.rating }.take(3)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Welcome Header
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          StatusPill(text = if (user.role == "admin") "Admin Account" else "Student Dashboard")
          Spacer(modifier = Modifier.height(8.dp))
          Text("Welcome back, ${user.name}", style = MaterialTheme.typography.headlineMedium)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = user.email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (state.undoAvailable) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = onUndoCancel,
              modifier = Modifier
                .height(48.dp)
                .testTag("undo_cancellation_button"),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Undo Last Cancellation (Stack Pop)")
            }
          }
        }
      }
    }

    // KPI Row
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard("Enrolled", "${state.myEnrollments.size}", Icons.Rounded.Book, Modifier.weight(1f))
        KpiCard("Completed", "$completedCount", Icons.Rounded.CheckCircle, Modifier.weight(1f))
        KpiCard("Progress", "$avgProgress%", Icons.Rounded.TrendingUp, Modifier.weight(1f))
      }
    }

    // Recently Viewed Stack
    item {
      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Recently Viewed (LIFO Stack)", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (state.recentlyViewedCourses.isEmpty()) {
          Text(
            text = "Open any course to push it onto your Recently Viewed Stack.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            state.recentlyViewedCourses.forEachIndexed { idx, course ->
              AssistChip(
                onClick = { onSelectCourse(course.id) },
                label = { Text("#${idx + 1} ${course.title}") },
              )
            }
          }
        }
      }
    }

    // Enrolled Courses
    item {
      Text("My Enrolled Courses", style = MaterialTheme.typography.titleLarge)
    }

    if (state.myEnrollments.isEmpty()) {
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("No active enrollments yet", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onBrowseCatalog, modifier = Modifier.height(48.dp)) {
              Text("Browse Catalog")
            }
          }
        }
      }
    } else {
      items(state.myEnrollments, key = { it.enrollment.id }) { item ->
        val dateText = DateFormat.getDateInstance().format(Date(item.enrollment.enrolledAt))
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              StatusPill(text = item.course.category)
              if (item.enrollment.isCompleted) {
                StatusPill("Completed", EmeraldSoft, EmeraldSuccess)
              } else {
                StatusPill("${item.enrollment.progress}%", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }

            Text(
              text = item.course.title,
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.clickable { onSelectCourse(item.course.id) },
            )
            Text(
              text = "Enrolled $dateText • ${item.course.instructor}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LinearProgressIndicator(
              progress = { item.enrollment.progress / 100f },
              modifier = Modifier.fillMaxWidth(),
            )
            Slider(
              value = item.enrollment.progress.toFloat(),
              onValueChange = { onProgressChange(item.course.id, it.toInt()) },
              valueRange = 0f..100f,
              steps = 9,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              if (!item.enrollment.isCompleted) {
                Button(
                  onClick = { onMarkComplete(item.course.id) },
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("complete_course_${item.course.id}"),
                ) {
                  Text("Complete")
                }
              }
              OutlinedButton(
                onClick = { onCancelEnrollment(item.course.id) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("cancel_course_${item.course.id}"),
              ) {
                Text("Cancel")
              }
            }
          }
        }
      }
    }

    // Active Waitlists
    if (state.myWaitlists.isNotEmpty()) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Active Waitlist Queues (FIFO)", style = MaterialTheme.typography.titleLarge)
        }
      }
      items(state.myWaitlists, key = { it.waitlist.id }) { wl ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              StatusPill(
                text = "Position #${wl.position} of ${wl.queueSize}",
                containerColor = AmberSoft,
                contentColor = AmberWarning,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(wl.course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = { onLeaveWaitlist(wl.course.id) },
              modifier = Modifier.height(48.dp),
            ) {
              Text("Leave")
            }
          }
        }
      }
    }

    // Recommended Courses
    if (recommended.isNotEmpty()) {
      item {
        Text("Recommended Courses", style = MaterialTheme.typography.titleLarge)
      }
      items(recommended, key = { "rec_${it.id}" }) { course ->
        CourseCard(course = course, onClick = { onSelectCourse(course.id) })
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}
