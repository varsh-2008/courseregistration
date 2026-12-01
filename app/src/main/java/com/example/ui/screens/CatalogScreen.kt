package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsa.SearchAlgorithm
import com.example.dsa.SortAlgorithm
import com.example.dsa.SortField
import com.example.ui.CourseHubUiState
import com.example.ui.components.CourseCard

@Composable
fun CatalogScreen(
  state: CourseHubUiState,
  onQueryChange: (String) -> Unit,
  onCategorySelect: (String) -> Unit,
  onSearchAlgoChange: (SearchAlgorithm) -> Unit,
  onSortFieldChange: (SortField) -> Unit,
  onSortAlgoChange: (SortAlgorithm) -> Unit,
  onSelectCourse: (Int) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        Text("Course Catalog", style = MaterialTheme.typography.headlineMedium)
        Text(
          text = "Live Linear/Binary Search & Bubble/Merge Sort across ${state.allCourses.size} SQLite courses.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Search + Algorithm Controls
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onQueryChange,
            placeholder = {
              Text(
                if (state.searchAlgorithm == SearchAlgorithm.BINARY)
                  "Title prefix for Binary Search..."
                else
                  "Search title, instructor, topic..."
              )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
              if (state.searchQuery.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                  Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                }
              }
            },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("catalog_search_input"),
          )

          // Category chips
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = state.selectedCategory == "All",
              onClick = { onCategorySelect("All") },
              label = { Text("All") },
              modifier = Modifier.testTag("filter_cat_all"),
            )
            state.categories.forEach { cat ->
              FilterChip(
                selected = state.selectedCategory == cat,
                onClick = { onCategorySelect(cat) },
                label = { Text(cat) },
                modifier = Modifier.testTag("filter_cat_${cat.lowercase().replace(" ", "_")}"),
              )
            }
          }

          // Search Algo & Sort Field/Algo Chips
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SearchAlgorithm.entries.forEach { algo ->
              FilterChip(
                selected = state.searchAlgorithm == algo,
                onClick = { onSearchAlgoChange(algo) },
                label = { Text("${algo.label} ${algo.bigO}") },
                modifier = Modifier.testTag("search_algo_${algo.name.lowercase()}"),
              )
            }
            SortField.entries.forEach { field ->
              FilterChip(
                selected = state.sortField == field,
                onClick = { onSortFieldChange(field) },
                label = { Text("Sort: ${field.label}") },
                modifier = Modifier.testTag("sort_field_${field.name.lowercase()}"),
              )
            }
            SortAlgorithm.entries.forEach { sAlgo ->
              FilterChip(
                selected = state.sortAlgorithm == sAlgo,
                onClick = { onSortAlgoChange(sAlgo) },
                label = { Text(sAlgo.label) },
                modifier = Modifier.testTag("sort_algo_${sAlgo.name.lowercase()}"),
              )
            }
          }

          // Live DSA Execution Trace Box
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = MaterialTheme.shapes.small,
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Rounded.Memory,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Live DSA Execution Metrics",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              state.lastSearchResult?.let { sr ->
                Text(
                  text = "${sr.algorithm.label}: ${sr.comparisons} comparisons over ${sr.totalItems} items (${sr.algorithm.bigO})",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              state.lastSortResult?.let { sortRes ->
                val opLabel = if (sortRes.algorithm == SortAlgorithm.BUBBLE) "swaps" else "merges"
                Text(
                  text = "${sortRes.algorithm.label} (${sortRes.sortField.label}): ${sortRes.comparisons} comparisons, ${sortRes.secondaryOps} $opLabel (${sortRes.algorithm.bigO})",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }
      }
    }

    if (state.filteredCourses.isEmpty()) {
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("No matching courses found", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = if (state.searchAlgorithm == SearchAlgorithm.BINARY)
                "Binary Search matches sorted title prefixes. Switch to Linear Search for keyword search."
              else
                "Try clearing your filters or searching another keyword.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { onQueryChange(""); onCategorySelect("All") }) {
              Text("Reset Filters")
            }
          }
        }
      }
    } else {
      items(state.filteredCourses, key = { it.id }) { course ->
        CourseCard(
          course = course,
          onClick = { onSelectCourse(course.id) },
        )
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}
