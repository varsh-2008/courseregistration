package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.CourseHubUiState
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import java.text.DateFormat
import java.util.Date

@Composable
fun CourseDetailScreen(
  courseId: Int,
  state: CourseHubUiState,
  onViewed: (Int) -> Unit,
  onBack: () -> Unit,
  onRequireAuth: () -> Unit,
  onEnroll: (Int) -> Unit,
  onCancel: (Int) -> Unit,
  onProgressChange: (Int, Int) -> Unit,
  onMarkComplete: (Int) -> Unit,
  onJoinWaitlist: (Int) -> Unit,
  onLeaveWaitlist: (Int) -> Unit,
) {
  LaunchedEffect(courseId) {
    onViewed(courseId)
  }

  val course = state.allCourses.firstOrNull { it.id == courseId }
  if (course == null) {
    Column(modifier = Modifier.padding(16.dp)) {
      OutlinedButton(onClick = onBack) { Text("Back") }
      Spacer(modifier = Modifier.height(12.dp))
      Text("Course not found.")
    }
    return
  }

  val enrollment = state.myEnrollments.firstOrNull { it.course.id == courseId }?.enrollment
  val waitlist = state.myWaitlists.firstOrNull { it.course.id == courseId }
  val courseWaitlistCount = state.allWaitlists.count { it.courseId == courseId }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    OutlinedButton(
      onClick = onBack,
      modifier = Modifier
        .height(48.dp)
        .testTag("detail_back_button"),
    ) {
      Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Back to Catalog")
    }

    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          StatusPill(text = course.category)
          StatusPill(
            text = course.difficulty,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          StatusPill(
            text = if (course.price == 0.0) "Free" else "$${course.price.toInt()}",
            containerColor = EmeraldSoft,
            contentColor = EmeraldSuccess,
          )
        }

        Text(course.title, style = MaterialTheme.typography.headlineMedium)
        Text(
          text = course.description,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
          text = "Instructor: ${course.instructor}",
          style = MaterialTheme.typography.titleSmall,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("${course.rating}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(course.duration, style = MaterialTheme.typography.bodyMedium)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Book, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("${course.modulesCount} modules", style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    }

    // Enrollment / Capacity / Waitlist Card
    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Seats: ${course.enrolledCount} / ${course.capacity}", style = MaterialTheme.typography.titleMedium)
          }
          StatusPill(
            text = if (course.isFull) "Full" else "${course.seatsRemaining} left",
            containerColor = if (course.isFull) AmberSoft else EmeraldSoft,
            contentColor = if (course.isFull) AmberWarning else EmeraldSuccess,
          )
        }

        if (courseWaitlistCount > 0) {
          Text(
            text = "$courseWaitlistCount student(s) waiting in FIFO Waitlist Queue",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        when {
          state.currentUser == null -> {
            Button(
              onClick = onRequireAuth,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_signin_to_enroll"),
            ) {
              Text("Sign In to Enroll or Join Waitlist")
            }
          }

          enrollment != null -> {
            val dateText = DateFormat.getDateInstance().format(Date(enrollment.enrolledAt))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Enrolled on $dateText",
                style = MaterialTheme.typography.titleSmall,
                color = EmeraldSuccess,
              )
            }

            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Learning Progress", style = MaterialTheme.typography.bodyMedium)
                Text("${enrollment.progress}%", style = MaterialTheme.typography.titleSmall)
              }
              Spacer(modifier = Modifier.height(6.dp))
              LinearProgressIndicator(
                progress = { enrollment.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
              )
              Slider(
                value = enrollment.progress.toFloat(),
                onValueChange = { onProgressChange(courseId, it.toInt()) },
                valueRange = 0f..100f,
                steps = 9,
                modifier = Modifier.testTag("detail_progress_slider"),
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
              if (!enrollment.isCompleted) {
                Button(
                  onClick = { onMarkComplete(courseId) },
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_mark_complete"),
                ) {
                  Text("Mark Completed")
                }
              }
              OutlinedButton(
                onClick = { onCancel(courseId) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("detail_cancel_enrollment"),
              ) {
                Text("Cancel")
              }
            }
          }

          waitlist != null -> {
            StatusPill(
              text = "Queue Position #${waitlist.position} of ${waitlist.queueSize}",
              containerColor = AmberSoft,
              contentColor = AmberWarning,
            )
            OutlinedButton(
              onClick = { onLeaveWaitlist(courseId) },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_leave_waitlist"),
            ) {
              Text("Leave Waitlist Queue")
            }
          }

          course.isFull -> {
            Button(
              onClick = { onJoinWaitlist(courseId) },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_join_waitlist"),
            ) {
              Text("Join Waitlist Queue (FIFO)")
            }
          }

          else -> {
            Button(
              onClick = { onEnroll(courseId) },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_enroll_button"),
            ) {
              Text("Enroll Now")
            }
          }
        }
      }
    }
  }
}
