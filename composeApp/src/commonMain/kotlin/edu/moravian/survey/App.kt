package edu.moravian.survey

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import edu.moravian.survey.data.SurveyDatabase
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import surveytaker.composeapp.generated.resources.*

/**
 * The main app composable. Sets up the navigation graph and top app bar.
 */
@Composable
fun App(database: SurveyDatabase) {
    val navController = rememberNavController()
    val dao = database.getDao()
    val viewModel: SurveyViewModel = viewModel { SurveyViewModel(dao) }
    MaterialTheme {
        Scaffold(
            topBar = {
                val curBackStackEntry by navController.currentBackStackEntryAsState()
                val curDestination = curBackStackEntry?.destination
                val onHomeScreen = curDestination?.hasRoute<HomeScreen>() == true
                TopAppBar(
                    back = if (onHomeScreen) null else ({ navController.navigateUp() }),
                )
            },
        ) { innerPadding ->
            NavHost(
                navController,
                startDestination = HomeScreen,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable<HomeScreen> {
                    HomeScreen(
                        viewModel = viewModel,
                        onTakeSurvey = {
                            viewModel.startNewSurvey()
                            navController.navigate(SurveyScreen)
                        },
                        onOpenHistory = { navController.navigate(HistoryScreen) },
                    )
                }

                composable<SurveyScreen> {
                    SurveyScreen(
                        viewModel = viewModel,
                        onCompleted = { navController.navigateUp() }
                    )
                }

                composable<HistoryScreen> {
                    HistoryScreen(
                        viewModel = viewModel,
                        onOpenSurvey = { surveyId ->
                            navController.navigate(ViewSurveyScreenDest(surveyId))
                        }
                    )
                }

                composable<ViewSurveyScreenDest> { navBackStackEntry ->
                    val surveyId = navBackStackEntry
                        .toRoute<ViewSurveyScreenDest>().surveyId

                    ViewSurveyScreen(
                        surveyId = surveyId,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(back: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(stringResource(Res.string.app_name)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        navigationIcon = {
            if (back != null) {
                Button(onClick = back) {
                    Icon(
                        painterResource(Res.drawable.arrow_back),
                        contentDescription = stringResource(Res.string.back),
                    )
                }
            }
        },
    )
}
