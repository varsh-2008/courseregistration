package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsa.DsaTopicCatalog
import com.example.dsa.SearchAlgorithm
import com.example.dsa.SearchAlgorithms
import com.example.dsa.SortAlgorithm
import com.example.dsa.SortAlgorithms
import com.example.dsa.SortField
import com.example.ui.CourseHubUiState
import com.example.ui.DsaPlaygroundState
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DsaExplorerScreen(
  state: CourseHubUiState,
  playground: DsaPlaygroundState,
  onQueueEnqueue: (String) -> Unit,
  onQueueDequeue: () -> Unit,
  onStackPush: (String) -> Unit,
  onStackPop: () -> Unit,
  onSetAdd: (String) -> Unit,
  onHashMapLookup: (String) -> Unit,
) {
  var queueInput by remember { mutableStateOf("Sam Patel") }
  var stackInput by remember { mutableStateOf("Cybersecurity") }
  var setInput by remember { mutableStateOf("CS101") }
  var mapInput by remember { mutableStateOf("1") }

  var demoQuery by remember { mutableStateOf("Python") }
  var demoSearchAlgo by remember { mutableStateOf(SearchAlgorithm.BINARY) }
  var demoSortField by remember { mutableStateOf(SortField.RATING) }
  var demoSortAlgo by remember { mutableStateOf(SortAlgorithm.MERGE) }

  val liveSearch = remember(state.allCourses, demoQuery, demoSearchAlgo) {
    if (demoSearchAlgo == SearchAlgorithm.BINARY) {
      SearchAlgorithms.binarySearchByTitle(state.allCourses, demoQuery)
    } else {
      SearchAlgorithms.linearSearch(state.allCourses, demoQuery)
    }
  }
  val liveLinearCompare = remember(state.allCourses, demoQuery) {
    SearchAlgorithms.linearSearch(state.allCourses, demoQuery)
  }
  val liveBinaryCompare = remember(state.allCourses, demoQuery) {
    SearchAlgorithms.binarySearchByTitle(state.allCourses, demoQuery)
  }

  val liveSort = remember(state.allCourses, demoSortField, demoSortAlgo) {
    val desc = demoSortField != SortField.TITLE
    if (demoSortAlgo == SortAlgorithm.BUBBLE) {
      SortAlgorithms.bubbleSort(state.allCourses, demoSortField, desc)
    } else {
      SortAlgorithms.mergeSort(state.allCourses, demoSortField, desc)
    }
  }
  val liveBubbleCompare = remember(state.allCourses, demoSortField) {
    SortAlgorithms.bubbleSort(state.allCourses, demoSortField, demoSortField != SortField.TITLE)
  }
  val liveMergeCompare = remember(state.allCourses, demoSortField) {
    SortAlgorithms.mergeSort(state.allCourses, demoSortField, demoSortField != SortField.TITLE)
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column {
        StatusPill("Interactive DSA Engine")
        Spacer(modifier = Modifier.height(6.dp))
        Text("DSA Explorer & Complexity", style = MaterialTheme.typography.headlineMedium)
        Text(
          text = "Live demonstrations of Lists, Dictionaries, Sets, Queues, Stacks, Searching, and Sorting.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Live Search Benchmark Demo
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Searching Demo: Linear vs Binary Search", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = demoQuery,
            onValueChange = { demoQuery = it },
            label = { Text("Search query / title prefix") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dsa_search_input"),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SearchAlgorithm.entries.forEach { algo ->
              FilterChip(
                selected = demoSearchAlgo == algo,
                onClick = { demoSearchAlgo = algo },
                label = { Text("${algo.label} (${algo.bigO})") },
              )
            }
          }
          Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Linear: ${liveLinearCompare.comparisons} comparisons | Binary: ${liveBinaryCompare.comparisons} comparisons",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Matches (${liveSearch.results.size}): ${liveSearch.results.joinToString { it.title }.ifEmpty { "None" }}",
                style = MaterialTheme.typography.bodySmall,
              )
              liveSearch.steps.take(5).forEach { step ->
                Text(
                  text = "Step ${step.stepNumber}: ${step.summary}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    // Live Sort Benchmark Demo
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Sorting Demo: Bubble Sort vs Merge Sort", style = MaterialTheme.typography.titleMedium)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SortField.entries.forEach { field ->
              FilterChip(
                selected = demoSortField == field,
                onClick = { demoSortField = field },
                label = { Text("By ${field.label}") },
              )
            }
            SortAlgorithm.entries.forEach { algo ->
              FilterChip(
                selected = demoSortAlgo == algo,
                onClick = { demoSortAlgo = algo },
                label = { Text(algo.label) },
              )
            }
          }
          Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Bubble: ${liveBubbleCompare.comparisons} comps, ${liveBubbleCompare.secondaryOps} swaps | Merge: ${liveMergeCompare.comparisons} comps, ${liveMergeCompare.secondaryOps} merges",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              liveSort.results.take(4).forEachIndexed { idx, course ->
                Text(
                  text = "${idx + 1}. ${course.title} (${course.rating}★, ${course.enrolledCount})",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }
        }
      }
    }

    // Interactive Queue Playground
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Waitlist Queue Playground (FIFO)", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = queueInput,
            onValueChange = { queueInput = it },
            label = { Text("Student name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
              onClick = { onQueueEnqueue(queueInput) },
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("dsa_queue_enqueue"),
            ) { Text("Enqueue") }
            OutlinedButton(
              onClick = onQueueDequeue,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("dsa_queue_dequeue"),
            ) { Text("Dequeue") }
          }
          StatusPill(text = playground.queueNote)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            playground.queueItems.forEachIndexed { idx, item ->
              StatusPill(
                text = "#${idx + 1} $item",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    // Interactive Stack Playground
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("History & Undo Stack Playground (LIFO)", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = stackInput,
            onValueChange = { stackInput = it },
            label = { Text("Course / Action") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
              onClick = { onStackPush(stackInput) },
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("dsa_stack_push"),
            ) { Text("Push") }
            OutlinedButton(
              onClick = onStackPop,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("dsa_stack_pop"),
            ) { Text("Pop") }
          }
          StatusPill(text = playground.stackNote)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            playground.stackItemsTopFirst.forEachIndexed { idx, item ->
              StatusPill(
                text = if (idx == 0) "TOP: $item" else item,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    // Interactive Set & HashMap Playgrounds
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Duplicate-Prevention Set & HashMap O(1)", style = MaterialTheme.typography.titleMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = setInput,
              onValueChange = { setInput = it },
              label = { Text("Course code") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            Button(
              onClick = { onSetAdd(setInput) },
              modifier = Modifier
                .height(56.dp)
                .testTag("dsa_set_add"),
            ) { Text("Add to Set") }
          }
          StatusPill(
            text = playground.setNote,
            containerColor = AmberSoft,
            contentColor = AmberWarning,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            playground.setItems.forEach { code ->
              StatusPill(text = code, containerColor = EmeraldSoft, contentColor = EmeraldSuccess)
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = mapInput,
              onValueChange = { mapInput = it },
              label = { Text("Course ID key") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            Button(
              onClick = { onHashMapLookup(mapInput) },
              modifier = Modifier
                .height(56.dp)
                .testTag("dsa_map_lookup"),
            ) { Text("Lookup") }
          }
          Text(playground.hashLookupNote, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
          playground.hashLookupCourse?.let { found ->
            Text(
              text = "-> ${found.title} (${found.instructor}, ${found.category})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }

    // Complexity Reference Cards
    item {
      Text("Time & Space Complexity Reference", style = MaterialTheme.typography.titleLarge)
    }

    items(DsaTopicCatalog.topics, key = { it.id }) { topic ->
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(topic.name, style = MaterialTheme.typography.titleMedium)
            StatusPill(text = topic.category)
          }
          Text(topic.howItWorks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            text = "In CourseHub: ${topic.usedInCourseHub}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusPill(text = "Best ${topic.best}", containerColor = EmeraldSoft, contentColor = EmeraldSuccess)
            StatusPill(text = "Avg ${topic.average}")
            StatusPill(text = "Worst ${topic.worst}", containerColor = AmberSoft, contentColor = AmberWarning)
            StatusPill(
              text = "Space ${topic.space}",
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}
