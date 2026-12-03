package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.TerraPlotsDatabase
import com.example.data.TerraPlotsRepository
import com.example.ui.TerraPlotsViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.ListLandScreen
import com.example.ui.screens.PlotDetailScreen
import com.example.ui.theme.TerraPlotsTheme

object TerraRoutes {
    const val EXPLORE = "explore"
    const val LIST_LAND = "list_land"
    const val ADMIN = "admin"
    const val DETAIL = "detail/{plotId}"

    fun detail(plotId: Long) = "detail/$plotId"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topDestinations = listOf(
    TopLevelDestination(
        route = TerraRoutes.EXPLORE,
        label = "Explore",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore",
    ),
    TopLevelDestination(
        route = TerraRoutes.LIST_LAND,
        label = "List Land",
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline,
        testTag = "nav_list_land",
    ),
    TopLevelDestination(
        route = TerraRoutes.ADMIN,
        label = "Admin",
        selectedIcon = Icons.Filled.AdminPanelSettings,
        unselectedIcon = Icons.Outlined.AdminPanelSettings,
        testTag = "nav_admin",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TerraPlotsTheme {
                TerraPlotsApp()
            }
        }
    }
}

@Composable
fun TerraPlotsApp() {
    val context = LocalContext.current
    val repository = remember(context) {
        val db = TerraPlotsDatabase.getInstance(context)
        TerraPlotsRepository(db.plotDao(), db.leadDao())
    }
    val viewModel: TerraPlotsViewModel = viewModel(
        factory = TerraPlotsViewModel.Factory(repository)
    )

    val allPlots by viewModel.allPlots.collectAsStateWithLifecycle()
    val filteredPlots by viewModel.filteredPlots.collectAsStateWithLifecycle()
    val availableCities by viewModel.availableCities.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val allLeads by viewModel.allLeads.collectAsStateWithLifecycle()
    val unlockedPlotIds by viewModel.unlockedPlotIds.collectAsStateWithLifecycle()
    val adminStats by viewModel.adminStats.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topDestinations.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == TerraRoutes.ADMIN && adminStats.pendingCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("${adminStats.pendingCount}") }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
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
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == TerraRoutes.ADMIN && adminStats.pendingCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("${adminStats.pendingCount}") }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = TerraRoutes.EXPLORE,
                    ) {
                        composable(TerraRoutes.EXPLORE) {
                            ExploreScreen(
                                plots = filteredPlots,
                                availableCities = availableCities,
                                filterState = filterState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onCitySelect = viewModel::updateCity,
                                onApprovalSelect = viewModel::updateApproval,
                                onFacingSelect = viewModel::updateFacing,
                                onMaxBudgetChange = viewModel::updateMaxBudgetLakhs,
                                onMinSqYardsChange = viewModel::updateMinSqYards,
                                onToggleCornerOnly = viewModel::toggleCornerOnly,
                                onToggleSavedOnly = viewModel::toggleSavedOnly,
                                onSortChange = viewModel::updateSortOption,
                                onResetFilters = viewModel::resetFilters,
                                onToggleMapView = viewModel::setMapView,
                                onSelectMapPlot = viewModel::selectMapPlot,
                                onToggleSavedPlot = viewModel::toggleSavedPlot,
                                onOpenPlotDetail = { plotId ->
                                    navController.navigate(TerraRoutes.detail(plotId))
                                },
                                modifier = Modifier.statusBarsPadding(),
                            )
                        }

                        composable(TerraRoutes.LIST_LAND) {
                            ListLandScreen(
                                onSubmitListing = viewModel::submitLandListing,
                                onGoToAdmin = { navigateTopLevel(TerraRoutes.ADMIN) },
                                modifier = Modifier.statusBarsPadding(),
                            )
                        }

                        composable(TerraRoutes.ADMIN) {
                            AdminDashboardScreen(
                                stats = adminStats,
                                plots = allPlots,
                                leads = allLeads,
                                onUpdatePlotStatus = viewModel::updatePlotStatus,
                                onToggleFeatured = viewModel::toggleFeatured,
                                onDeletePlot = viewModel::deletePlot,
                                onUpdateLeadStatus = viewModel::updateLeadStatus,
                                onOpenPlotDetail = { plotId ->
                                    navController.navigate(TerraRoutes.detail(plotId))
                                },
                                modifier = Modifier.statusBarsPadding(),
                            )
                        }

                        composable(
                            route = TerraRoutes.DETAIL,
                            arguments = listOf(navArgument("plotId") { type = NavType.LongType }),
                        ) { backStackEntry ->
                            val plotId = backStackEntry.arguments?.getLong("plotId") ?: -1L
                            val plot by viewModel.observePlot(plotId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            PlotDetailScreen(
                                plot = plot,
                                isUnlocked = unlockedPlotIds.contains(plotId),
                                onBack = { navController.popBackStack() },
                                onToggleSaved = viewModel::toggleSavedPlot,
                                onSubmitLead = viewModel::submitLead,
                            )
                        }
                    }
                }
            }
        }
    }
}
