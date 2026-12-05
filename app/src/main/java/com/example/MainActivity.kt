package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.EasyStudyHomeScreen
import com.example.ui.EasyStudyViewModel
import com.example.ui.SearchResultsScreen
import com.example.ui.theme.EasyStudyTheme

object EasyStudyRoutes {
  const val ROUTE_HOME = "home"
  const val ARG_QUERY = "query"
  const val ROUTE_RESULTS = "results/{$ARG_QUERY}"

  fun resultsRoute(query: String): String = "results/${Uri.encode(query)}"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      EasyStudyTheme {
        EasyStudyApp()
      }
    }
  }
}

@Composable
fun EasyStudyApp() {
  val navController = rememberNavController()
  val application = LocalContext.current.applicationContext as android.app.Application
  val viewModel: EasyStudyViewModel = viewModel(factory = EasyStudyViewModel.factory(application))
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  NavHost(
    navController = navController,
    startDestination = EasyStudyRoutes.ROUTE_HOME,
  ) {
    composable(route = EasyStudyRoutes.ROUTE_HOME) {
      EasyStudyHomeScreen(
        uiState = uiState,
        onBoardSelected = viewModel::onBoardSelected,
        onMediumSelected = viewModel::onMediumSelected,
        onClassSelected = viewModel::onClassSelected,
        onSubjectChanged = viewModel::onSubjectChanged,
        onQuickSubjectSelected = viewModel::onQuickSubjectSelected,
        onYearSelected = viewModel::onYearSelected,
        onSearchSubmit = {
          val query = viewModel.submitSearch()
          if (query != null) {
            navController.navigate(EasyStudyRoutes.resultsRoute(query))
          }
        },
        onRecentClick = { item ->
          viewModel.loadRecentIntoForm(item)
          navController.navigate(EasyStudyRoutes.resultsRoute(item.query))
        },
        onRecentFillClick = { item ->
          viewModel.loadRecentIntoForm(item)
        },
        onRecentRemove = viewModel::removeRecentSearch,
        onClearHistory = viewModel::clearHistory,
      )
    }

    composable(
      route = EasyStudyRoutes.ROUTE_RESULTS,
      arguments =
        listOf(
          navArgument(EasyStudyRoutes.ARG_QUERY) {
            type = NavType.StringType
          }
        ),
    ) { backStackEntry ->
      val encodedQuery = backStackEntry.arguments?.getString(EasyStudyRoutes.ARG_QUERY).orEmpty()
      val query = Uri.decode(encodedQuery)
      SearchResultsScreen(
        query = query,
        onNavigateBack = { navController.popBackStack() },
      )
    }
  }
}
