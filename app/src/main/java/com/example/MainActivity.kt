package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContactMail
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.CosmicBackground
import com.example.ui.components.TutorialModalDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AlgorithmsScreen
import com.example.ui.screens.ApplicationsScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.VisualizerScreen
import com.example.ui.theme.GraphColoringTheme
import com.example.viewmodel.GraphColoringViewModel

object Routes {
  const val HOME = "home"
  const val ABOUT = "about"
  const val ALGORITHMS = "algorithms"
  const val VISUALIZER = "visualizer"
  const val APPLICATIONS = "applications"
  const val CONTACT = "contact"
}

private data class NavDestinationItem(
  val route: String,
  val shortLabel: String,
  val fullLabel: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val AppDestinations = listOf(
  NavDestinationItem(
    route = Routes.HOME,
    shortLabel = "Home",
    fullLabel = "Home",
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
  ),
  NavDestinationItem(
    route = Routes.ABOUT,
    shortLabel = "About",
    fullLabel = "About",
    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
  ),
  NavDestinationItem(
    route = Routes.ALGORITHMS,
    shortLabel = "Algos",
    fullLabel = "Algorithms",
    selectedIcon = Icons.Filled.CompareArrows,
    unselectedIcon = Icons.Outlined.CompareArrows,
  ),
  NavDestinationItem(
    route = Routes.VISUALIZER,
    shortLabel = "Visual",
    fullLabel = "Visualizer",
    selectedIcon = Icons.Filled.Hub,
    unselectedIcon = Icons.Outlined.Hub,
  ),
  NavDestinationItem(
    route = Routes.APPLICATIONS,
    shortLabel = "Apps",
    fullLabel = "Applications",
    selectedIcon = Icons.Filled.Apps,
    unselectedIcon = Icons.Outlined.Apps,
  ),
  NavDestinationItem(
    route = Routes.CONTACT,
    shortLabel = "Contact",
    fullLabel = "Contact",
    selectedIcon = Icons.Filled.ContactMail,
    unselectedIcon = Icons.Outlined.ContactMail,
  ),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: GraphColoringViewModel = viewModel()
      val uiState by vm.uiState.collectAsStateWithLifecycle()

      GraphColoringTheme(darkTheme = uiState.isDarkTheme) {
        GraphColoringAppShell(viewModel = vm)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphColoringAppShell(viewModel: GraphColoringViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

  fun navigateTo(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  CosmicBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 720.dp

      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
              titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.Hub,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Graph Coloring",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            },
            actions = {
              IconButton(
                onClick = { viewModel.openTutorial() },
                modifier = Modifier.testTag("topbar_tutorial_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                  contentDescription = "Interactive tutorial",
                )
              }
              IconButton(
                onClick = { viewModel.resetAll() },
                modifier = Modifier.testTag("topbar_reset_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.RestartAlt,
                  contentDescription = "Reset workspace",
                )
              }
              IconButton(
                onClick = { viewModel.toggleTheme() },
                modifier = Modifier.testTag("topbar_theme_toggle"),
              ) {
                Icon(
                  imageVector = if (uiState.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                  contentDescription = if (uiState.isDarkTheme) "Switch to light mode" else "Switch to dark mode",
                )
              }
            },
          )
        },
        bottomBar = {
          if (!useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
              windowInsets = WindowInsets.navigationBars,
            ) {
              AppDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTo(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.fullLabel,
                    )
                  },
                  label = {
                    Text(
                      text = dest.shortLabel,
                      fontSize = 10.sp,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  alwaysShowLabel = true,
                  modifier = Modifier.testTag("nav_${dest.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useNavigationRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            ) {
              AppDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTo(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.fullLabel,
                    )
                  },
                  label = { Text(dest.fullLabel, maxLines = 1) },
                  modifier = Modifier.testTag("rail_${dest.route}"),
                )
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
              .weight(1f)
              .fillMaxSize(),
          ) {
            composable(Routes.HOME) {
              HomeScreen(
                projectInfo = uiState.projectInfo,
                onStartVisualization = { navigateTo(Routes.VISUALIZER) },
                onLearnMore = { navigateTo(Routes.ABOUT) },
                onOpenTutorial = { viewModel.openTutorial() },
                onOpenAlgorithms = { navigateTo(Routes.ALGORITHMS) },
              )
            }
            composable(Routes.ABOUT) {
              AboutScreen(
                quizState = uiState.quizState,
                onSelectQuizOption = viewModel::selectQuizOption,
                onSubmitQuizQuestion = viewModel::submitQuizQuestion,
                onResetQuiz = viewModel::resetQuiz,
                onNavigateToApplications = { navigateTo(Routes.APPLICATIONS) },
                onNavigateToVisualizer = { navigateTo(Routes.VISUALIZER) },
              )
            }
            composable(Routes.ALGORITHMS) {
              AlgorithmsScreen(
                currentGraph = uiState.graph,
                benchmarks = uiState.benchmarks,
                maxBacktrackingColors = uiState.maxBacktrackingColors,
                onRunInVisualizer = { algo ->
                  viewModel.selectAlgorithm(algo)
                  viewModel.prepareAlgorithmIfNeeded()
                  navigateTo(Routes.VISUALIZER)
                },
              )
            }
            composable(Routes.VISUALIZER) {
              VisualizerScreen(
                uiState = uiState,
                onSelectTool = viewModel::selectEditorTool,
                onSelectPaintColor = viewModel::selectPaintColor,
                onAddVertex = viewModel::addVertexAt,
                onVertexTap = viewModel::onVertexTapped,
                onMoveVertex = viewModel::moveVertex,
                onDeleteEdge = viewModel::deleteEdge,
                onLoadPreset = viewModel::loadGraph,
                onRandomGraph = viewModel::generateRandomGraph,
                onClearGraph = viewModel::clearGraph,
                onClearColors = viewModel::clearColorsOnly,
                onSelectAlgorithm = viewModel::selectAlgorithm,
                onSetMaxColors = viewModel::setMaxBacktrackingColors,
                onPlayPause = viewModel::runAndPlayAlgorithm,
                onNextStep = viewModel::nextStep,
                onPrevStep = viewModel::prevStep,
                onResetAlgo = viewModel::clearColorsOnly,
                onJumpFinish = viewModel::jumpToFinalStep,
                onSetSpeed = viewModel::setPlaybackSpeed,
                onOpenTutorial = viewModel::openTutorial,
              )
            }
            composable(Routes.APPLICATIONS) {
              ApplicationsScreen(
                onLoadScenarioInVisualizer = { graphData ->
                  viewModel.loadGraph(graphData)
                  navigateTo(Routes.VISUALIZER)
                },
              )
            }
            composable(Routes.CONTACT) {
              ContactScreen(
                projectInfo = uiState.projectInfo,
                onUpdateProjectInfo = viewModel::updateProjectInfo,
              )
            }
          }
        }
      }

      if (uiState.showTutorial) {
        TutorialModalDialog(
          stepIndex = uiState.tutorialStepIndex,
          onNext = viewModel::nextTutorialStep,
          onPrev = viewModel::prevTutorialStep,
          onDismiss = viewModel::closeTutorial,
        )
      }
    }
  }
}
