package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.CourseHubUiState
import com.example.ui.components.CourseCard
import com.example.ui.components.KpiCard
import com.example.ui.components.StatusPill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
  state: CourseHubUiState,
  onSearchSubmit: (String) -> Unit,
  onBrowseCatalog: () -> Unit,
  onSelectCategory: (String) -> Unit,
  onSelectCourse: (Int) -> Unit,
  onOpenAuth: () -> Unit,
  onOpenDashboard: () -> Unit,
  onOpenDsa: () -> Unit,
  onExportZip: () -> Unit,
) {
  var heroQuery by remember { mutableStateOf("") }
  val featuredCourses = state.allCourses.take(4)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Hero Banner Card
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_learning),
            contentDescription = "CourseHub geometric learning illustration",
            modifier = Modifier
              .fillMaxWidth()
              .height(150.dp)
              .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
          )
          Spacer(modifier = Modifier.height(16.dp))
          StatusPill(text = "Online Course Registration & DSA System")
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Learn Without Limits",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Enroll in curated computer science tracks backed by SQLite persistence, FIFO waitlist queues, LIFO undo stacks, and live searching & sorting algorithms.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(16.dp))

          OutlinedTextField(
            value = heroQuery,
            onValueChange = { heroQuery = it },
            placeholder = { Text("Search Python, Flask, Machine Learning...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("landing_search_input"),
            shape = MaterialTheme.shapes.small,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = { onSearchSubmit(heroQuery) },
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("landing_search_button"),
            ) {
              Text("Search")
            }
            OutlinedButton(
              onClick = onBrowseCatalog,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("browse_courses_button"),
            ) {
              Text("Browse All")
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          if (state.currentUser == null) {
            OutlinedButton(
              onClick = onOpenAuth,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("landing_auth_button"),
            ) {
              Text("Student / Admin Login & Registration")
            }
          } else {
            OutlinedButton(
              onClick = onOpenDashboard,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("landing_dashboard_button"),
            ) {
              Text("Open Dashboard (${state.currentUser.name})")
            }
          }
        }
      }
    }

    // Platform Statistics
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        KpiCard(
          label = "Courses",
          value = "${state.allCourses.size}",
          icon = Icons.Rounded.School,
          modifier = Modifier.weight(1f),
        )
        KpiCard(
          label = "Categories",
          value = "${state.categories.size}",
          icon = Icons.Rounded.Layers,
          modifier = Modifier.weight(1f),
        )
        KpiCard(
          label = "DSA Modules",
          value = "9",
          icon = Icons.Rounded.Code,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Categories Section (HashSet)
    item {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Explore Categories", style = MaterialTheme.typography.titleLarge)
          OutlinedButton(
            onClick = onOpenDsa,
            modifier = Modifier.testTag("landing_dsa_button"),
          ) {
            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("DSA Explorer")
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          state.categories.forEach { category ->
            FilterChip(
              selected = false,
              onClick = { onSelectCategory(category) },
              label = { Text(category) },
              modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
            )
          }
        }
      }
    }

    // Export Python + React Source Project ZIP Card
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Python Flask + React Source Project ZIP",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Export the complete Windows-ready CourseHub React + Flask + SQLite + Python DSA source bundle (CourseHub_Online_Course_Registration_System.zip).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = onExportZip,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("export_zip_button"),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export CourseHub Project ZIP")
          }
        }
      }
    }

    // Featured Courses Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Featured Courses", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onBrowseCatalog) {
          Text("See All")
        }
      }
    }

    items(featuredCourses, key = { it.id }) { course ->
      CourseCard(
        course = course,
        onClick = { onSelectCourse(course.id) },
      )
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}
