package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.CourseHubViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DsaExplorerScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.theme.CourseHubTheme

object Routes {
  const val LANDING = "landing"
  const val CATALOG = "catalog"
  const val DASHBOARD = "dashboard"
  const val DSA = "dsa"
  const val ADMIN = "admin"
  const val AUTH = "auth"
  const val DETAIL = "course_detail/{courseId}"
  fun detail(courseId: Int) = "course_detail/$courseId"
}

private data class NavDestination(
  val route: String,
  val label: String,
  val icon: ImageVector,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CourseHubTheme {
        CourseHubApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseHubApp(vm: CourseHubViewModel = viewModel()) {
  val state by vm.uiState.collectAsStateWithLifecycle()
  val playground by vm.playground.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStack by navController.currentBackStackEntryAsState()
  val currentRoute = backStack?.destination?.route ?: Routes.LANDING
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  val exportZipLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/zip")
  ) { uri: Uri? ->
    if (uri != null) {
      runCatching {
        context.assets.open("CourseHub_Online_Course_Registration_System.zip").use { input ->
          context.contentResolver.openOutputStream(uri)?.use { output ->
            input.copyTo(output)
          }
        }
      }.onSuccess {
        vm.emitMessage("Exported CourseHub_Online_Course_Registration_System.zip")
      }.onFailure {
        vm.emitMessage("Export failed: ${it.message}")
      }
    }
  }

  LaunchedEffect(Unit) {
    vm.events.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val navItems = listOf(
    NavDestination(Routes.LANDING, "Home", Icons.Rounded.Home),
    NavDestination(Routes.CATALOG, "Catalog", Icons.Rounded.Book),
    NavDestination(Routes.DASHBOARD, "My Hub", Icons.Rounded.Dashboard),
    NavDestination(Routes.DSA, "DSA", Icons.Rounded.Code),
    NavDestination(Routes.ADMIN, "Admin", Icons.Rounded.Shield),
  )

  fun navigateTop(route: String) {
    navController.navigate(route) {
      popUpTo(Routes.LANDING) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          navItems.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateTop(dest.route) },
              icon = { Icon(dest.icon, contentDescription = dest.label) },
              label = { Text(dest.label) },
              modifier = Modifier.testTag("nav_rail_${dest.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
              titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                  color = MaterialTheme.colorScheme.primary,
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.size(30.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = "CH",
                      color = MaterialTheme.colorScheme.onPrimary,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("CourseHub", style = MaterialTheme.typography.titleLarge)
              }
            },
            actions = {
              IconButton(
                onClick = { exportZipLauncher.launch("CourseHub_Online_Course_Registration_System.zip") },
                modifier = Modifier.testTag("topbar_export_zip"),
              ) {
                Icon(Icons.Rounded.Download, contentDescription = "Export Python and React ZIP")
              }
              if (state.currentUser == null) {
                IconButton(
                  onClick = { navController.navigate(Routes.AUTH) },
                  modifier = Modifier.testTag("topbar_login"),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = "Sign In")
                }
              } else {
                IconButton(
                  onClick = { vm.logout() },
                  modifier = Modifier.testTag("topbar_logout"),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out")
                }
              }
            },
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
              navItems.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTop(dest.route) },
                  icon = { Icon(dest.icon, contentDescription = dest.label) },
                  label = { Text(dest.label) },
                  modifier = Modifier.testTag("nav_bar_${dest.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = Routes.LANDING,
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 960.dp),
          ) {
            composable(Routes.LANDING) {
              LandingScreen(
                state = state,
                onSearchSubmit = { q ->
                  vm.setSearchQuery(q)
                  vm.setSelectedCategory("All")
                  navigateTop(Routes.CATALOG)
                },
                onBrowseCatalog = {
                  vm.setSearchQuery("")
                  vm.setSelectedCategory("All")
                  navigateTop(Routes.CATALOG)
                },
                onSelectCategory = { cat ->
                  vm.setSearchQuery("")
                  vm.setSelectedCategory(cat)
                  navigateTop(Routes.CATALOG)
                },
                onSelectCourse = { id -> navController.navigate(Routes.detail(id)) },
                onOpenAuth = { navController.navigate(Routes.AUTH) },
                onOpenDashboard = { navigateTop(Routes.DASHBOARD) },
                onOpenDsa = { navigateTop(Routes.DSA) },
                onExportZip = {
                  exportZipLauncher.launch("CourseHub_Online_Course_Registration_System.zip")
                },
              )
            }

            composable(Routes.CATALOG) {
              CatalogScreen(
                state = state,
                onQueryChange = vm::setSearchQuery,
                onCategorySelect = vm::setSelectedCategory,
                onSearchAlgoChange = vm::setSearchAlgorithm,
                onSortFieldChange = vm::setSortField,
                onSortAlgoChange = vm::setSortAlgorithm,
                onSelectCourse = { id -> navController.navigate(Routes.detail(id)) },
              )
            }

            composable(
              route = Routes.DETAIL,
              arguments = listOf(navArgument("courseId") { type = NavType.IntType }),
            ) { entry ->
              val cid = entry.arguments?.getInt("courseId") ?: 1
              CourseDetailScreen(
                courseId = cid,
                state = state,
                onViewed = vm::recordCourseView,
                onBack = { navController.popBackStack() },
                onRequireAuth = { navController.navigate(Routes.AUTH) },
                onEnroll = vm::enroll,
                onCancel = vm::cancelEnrollment,
                onProgressChange = vm::updateProgress,
                onMarkComplete = vm::markCompleted,
                onJoinWaitlist = vm::joinWaitlist,
                onLeaveWaitlist = vm::leaveWaitlist,
              )
            }

            composable(Routes.DASHBOARD) {
              DashboardScreen(
                state = state,
                onOpenAuth = { navController.navigate(Routes.AUTH) },
                onBrowseCatalog = { navigateTop(Routes.CATALOG) },
                onSelectCourse = { id -> navController.navigate(Routes.detail(id)) },
                onProgressChange = vm::updateProgress,
                onMarkComplete = vm::markCompleted,
                onCancelEnrollment = vm::cancelEnrollment,
                onUndoCancel = vm::undoLastCancellation,
                onLeaveWaitlist = vm::leaveWaitlist,
              )
            }

            composable(Routes.DSA) {
              DsaExplorerScreen(
                state = state,
                playground = playground,
                onQueueEnqueue = vm::queueEnqueue,
                onQueueDequeue = vm::queueDequeue,
                onStackPush = vm::stackPush,
                onStackPop = vm::stackPop,
                onSetAdd = vm::setAdd,
                onHashMapLookup = vm::hashMapLookup,
              )
            }

            composable(Routes.ADMIN) {
              AdminScreen(
                state = state,
                onOpenAuth = { navController.navigate(Routes.AUTH) },
                onSaveCourse = vm::adminSaveCourse,
                onDeleteCourse = vm::adminDeleteCourse,
                onPromoteWaitlist = vm::adminPromoteWaitlist,
              )
            }

            composable(Routes.AUTH) {
              AuthScreen(
                onLogin = { email, password ->
                  vm.login(email, password) { user ->
                    val dest = if (user.role == "admin") Routes.ADMIN else Routes.DASHBOARD
                    navController.navigate(dest) {
                      popUpTo(Routes.AUTH) { inclusive = true }
                    }
                  }
                },
                onRegister = { name, email, password ->
                  vm.register(name, email, password) {
                    navController.navigate(Routes.DASHBOARD) {
                      popUpTo(Routes.AUTH) { inclusive = true }
                    }
                  }
                },
              )
            }
          }
        }
      }
    }
  }
}
