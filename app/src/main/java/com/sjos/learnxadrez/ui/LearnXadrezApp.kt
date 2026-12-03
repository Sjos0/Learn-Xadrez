package com.sjos.learnxadrez.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sjos.learnxadrez.data.local.ChessStudyRepository
import com.sjos.learnxadrez.ui.components.AppIcons
import com.sjos.learnxadrez.ui.screens.FlashCardScreen
import com.sjos.learnxadrez.ui.screens.HomeScreen
import com.sjos.learnxadrez.ui.screens.OnboardingScreen
import com.sjos.learnxadrez.ui.screens.OpeningDetailScreen
import com.sjos.learnxadrez.ui.screens.OpeningPathScreen
import com.sjos.learnxadrez.ui.screens.ProfileScreen
import com.sjos.learnxadrez.ui.theme.AppGradients
import com.sjos.learnxadrez.ui.theme.CobaltBlue
import com.sjos.learnxadrez.ui.theme.IceBlueTint
import com.sjos.learnxadrez.ui.theme.MidnightBlue
import com.sjos.learnxadrez.ui.theme.OceanBlue
import com.sjos.learnxadrez.ui.viewmodel.AppViewModelFactory
import com.sjos.learnxadrez.ui.viewmodel.FlashCardViewModel
import com.sjos.learnxadrez.ui.viewmodel.MainViewModel
import com.sjos.learnxadrez.ui.viewmodel.OpeningDetailViewModel

object AppRoutes {
  const val ONBOARDING = "onboarding"
  const val HOME = "home"
  const val PATH = "path"
  const val PROFILE = "profile"
  const val OPENING_DETAIL = "opening_detail/{openingId}"
  const val FLASHCARDS = "flashcards/{openingId}"

  fun openingDetail(openingId: String) = "opening_detail/$openingId"
  fun flashcards(openingId: String) = "flashcards/$openingId"
}

private data class TopLevelDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val topLevelDestinations =
  listOf(
    TopLevelDestination(
      route = AppRoutes.HOME,
      label = "Início",
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = AppIcons.HomeOutlined,
    ),
    TopLevelDestination(
      route = AppRoutes.PATH,
      label = "Aberturas",
      selectedIcon = AppIcons.Route,
      unselectedIcon = AppIcons.Route,
    ),
    TopLevelDestination(
      route = AppRoutes.PROFILE,
      label = "Perfil",
      selectedIcon = Icons.Rounded.Person,
      unselectedIcon = AppIcons.PersonOutlined,
    ),
  )

@Composable
fun LearnXadrezApp(repository: ChessStudyRepository) {
  val mainFactory = remember(repository) { AppViewModelFactory(repository = repository) }
  val mainViewModel: MainViewModel = viewModel(factory = mainFactory)
  val mainUiState by mainViewModel.uiState.collectAsStateWithLifecycle()

  if (mainUiState.isLoading || mainUiState.userStats == null) {
    Box(
      modifier = Modifier.fillMaxSize().background(AppGradients.DeepToSkyHero),
      contentAlignment = Alignment.Center,
    ) {
      CircularProgressIndicator(color = Color.White)
    }
    return
  }

  val startDestination =
    if (mainUiState.userStats?.hasCompletedOnboarding == true) {
      AppRoutes.HOME
    } else {
      AppRoutes.ONBOARDING
    }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val isTopLevelRoute =
    topLevelDestinations.any { dest ->
      currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 700.dp

    Scaffold(
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (isTopLevelRoute && !useNavRail) {
          NavigationBar(
            containerColor = Color.White,
            tonalElevation = 8.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            topLevelDestinations.forEach { dest ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == dest.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = {
                  navController.navigate(dest.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                      saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = CobaltBlue,
                    selectedTextColor = CobaltBlue,
                    indicatorColor = IceBlueTint,
                    unselectedIconColor = MidnightBlue.copy(alpha = 0.55f),
                    unselectedTextColor = MidnightBlue.copy(alpha = 0.6f),
                  ),
                modifier = Modifier.testTag("nav_item_${dest.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding())) {
        if (isTopLevelRoute && useNavRail) {
          NavigationRail(
            containerColor = Color.White,
            modifier = Modifier.statusBarsPadding(),
          ) {
            topLevelDestinations.forEach { dest ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == dest.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = {
                  navController.navigate(dest.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                      saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = CobaltBlue,
                    selectedTextColor = CobaltBlue,
                    indicatorColor = IceBlueTint,
                    unselectedIconColor = MidnightBlue.copy(alpha = 0.55f),
                    unselectedTextColor = MidnightBlue.copy(alpha = 0.6f),
                  ),
                modifier = Modifier.testTag("nav_rail_${dest.route}"),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = startDestination,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(AppRoutes.ONBOARDING) {
            OnboardingScreen(
              onFinishOnboarding = {
                mainViewModel.completeOnboarding()
                navController.navigate(AppRoutes.HOME) {
                  popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                }
              }
            )
          }

          composable(AppRoutes.HOME) {
            HomeScreen(
              uiState = mainUiState,
              onOpenOpeningDetail = { openingId ->
                navController.navigate(AppRoutes.openingDetail(openingId)) {
                  launchSingleTop = true
                }
              },
              onStartFlashCards = { openingId ->
                navController.navigate(AppRoutes.flashcards(openingId)) {
                  launchSingleTop = true
                }
              },
              onNavigateToPath = {
                navController.navigate(AppRoutes.PATH) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                  restoreState = true
                }
              },
            )
          }

          composable(AppRoutes.PATH) {
            OpeningPathScreen(
              openings = mainUiState.openings,
              onOpenOpeningDetail = { openingId ->
                navController.navigate(AppRoutes.openingDetail(openingId)) {
                  launchSingleTop = true
                }
              },
              onStartFlashCards = { openingId ->
                navController.navigate(AppRoutes.flashcards(openingId)) {
                  launchSingleTop = true
                }
              },
            )
          }

          composable(AppRoutes.PROFILE) {
            ProfileScreen(
              stats = mainUiState.userStats,
              openings = mainUiState.openings,
            )
          }

          composable(
            route = AppRoutes.OPENING_DETAIL,
            arguments = listOf(navArgument("openingId") { type = NavType.StringType }),
          ) { backStackEntry ->
            val openingId = backStackEntry.arguments?.getString("openingId") ?: return@composable
            val detailFactory =
              remember(repository, openingId) {
                AppViewModelFactory(repository = repository, openingId = openingId)
              }
            val detailViewModel: OpeningDetailViewModel = viewModel(factory = detailFactory)
            val detailUiState by detailViewModel.uiState.collectAsStateWithLifecycle()

            OpeningDetailScreen(
              uiState = detailUiState,
              onBack = { navController.popBackStack() },
              onSelectLineMode = detailViewModel::setLineMode,
              onStepTo = detailViewModel::goToStep,
              onStepForward = detailViewModel::stepForward,
              onStepBackward = detailViewModel::stepBackward,
              onBoardMove = detailViewModel::tryBoardMove,
              onMarkTheoryCompleted = detailViewModel::markTheoryCompleted,
              onStartFlashCards = {
                navController.navigate(AppRoutes.flashcards(openingId)) {
                  launchSingleTop = true
                }
              },
              onDismissToast = detailViewModel::dismissToast,
              onAnalyzePosition = detailViewModel::analyzeCurrentPosition,
              onCancelAnalysis = detailViewModel::cancelAnalysis,
            )
          }

          composable(
            route = AppRoutes.FLASHCARDS,
            arguments = listOf(navArgument("openingId") { type = NavType.StringType }),
          ) { backStackEntry ->
            val openingId = backStackEntry.arguments?.getString("openingId") ?: return@composable
            val cardsFactory =
              remember(repository, openingId) {
                AppViewModelFactory(repository = repository, openingId = openingId)
              }
            val flashCardViewModel: FlashCardViewModel = viewModel(factory = cardsFactory)
            val sessionUiState by flashCardViewModel.uiState.collectAsStateWithLifecycle()

            FlashCardScreen(
              uiState = sessionUiState,
              onBack = { navController.popBackStack() },
              onMoveAttempt = flashCardViewModel::onMoveAttempt,
              onNextCard = flashCardViewModel::nextCard,
              onRestart = flashCardViewModel::restartSession,
              onAnalyzeWrongCard = flashCardViewModel::analyzeWrongCardPosition,
              onCancelAnalysis = flashCardViewModel::cancelAnalysis,
            )
          }
        }
      }
    }
  }
}
