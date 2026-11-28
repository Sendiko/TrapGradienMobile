package id.my.gradien.cloud.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.my.gradien.cloud.alerts.presentation.AlertsEvent
import id.my.gradien.cloud.alerts.presentation.AlertsScreen
import id.my.gradien.cloud.alerts.presentation.AlertsViewModel
import id.my.gradien.cloud.clusters.presentation.ClustersScreen
import id.my.gradien.cloud.clusters.presentation.ClustersViewModel
import id.my.gradien.cloud.core.di.sharedModules
import id.my.gradien.cloud.core.ui.snackbar.SnackbarEvent
import id.my.gradien.cloud.core.ui.snackbar.SnackbarManager
import id.my.gradien.cloud.core.ui.theme.AppTheme
import id.my.gradien.cloud.core.ui.theme.StatusCritical
import id.my.gradien.cloud.home.presentation.HomeScreen
import id.my.gradien.cloud.home.presentation.HomeViewModel
import id.my.gradien.cloud.login.presentation.LoginScreen
import id.my.gradien.cloud.login.presentation.LoginViewModel
import id.my.gradien.cloud.nodes.detail.presentation.NodeDetailScreen
import id.my.gradien.cloud.nodes.detail.presentation.NodeDetailViewModel
import id.my.gradien.cloud.nodes.list.presentation.NodeListScreen
import id.my.gradien.cloud.nodes.list.presentation.NodeListViewModel
import id.my.gradien.cloud.profile.presentation.ProfileScreen
import id.my.gradien.cloud.profile.presentation.ProfileViewModel
import id.my.gradien.cloud.splash.presentation.SplashScreen
import id.my.gradien.cloud.splash.presentation.SplashScreenViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import id.my.gradien.cloud.core.navigation.AlertsScreen as RouteAlertsScreen
import id.my.gradien.cloud.core.navigation.ClustersScreen as RouteClustersScreen
import id.my.gradien.cloud.core.navigation.HomeScreen as RouteHomeScreen
import id.my.gradien.cloud.core.navigation.LoginScreen as RouteLoginScreen
import id.my.gradien.cloud.core.navigation.NodeListScreen as RouteNodeListScreen
import id.my.gradien.cloud.core.navigation.NodeScreen as RouteNodeScreen
import id.my.gradien.cloud.core.navigation.ProfileScreen as RouteProfileScreen
import id.my.gradien.cloud.core.navigation.SplashScreen as RouteSplashScreen

@Composable
fun App() {
    AppTheme(
        darkTheme = false
    ) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            SnackbarManager.events.collectLatest { event ->
                when (event) {
                    is SnackbarEvent.ShowSnackbar -> {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = event.message,
                                actionLabel = event.actionLabel,
                                duration = when (event.duration) {
                                    id.my.gradien.cloud.core.ui.snackbar.SnackbarDuration.Short -> SnackbarDuration.Short
                                    id.my.gradien.cloud.core.ui.snackbar.SnackbarDuration.Long -> SnackbarDuration.Long
                                    id.my.gradien.cloud.core.ui.snackbar.SnackbarDuration.Indefinite -> SnackbarDuration.Indefinite
                                }
                            )
                        }
                    }
                }
            }
        }

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val mainTabs = listOf(RouteHomeScreen, RouteClustersScreen, RouteAlertsScreen, RouteProfileScreen)
        val isMainTab = mainTabs.any { currentDestination?.hasRoute(it::class) == true }

        val alertsViewModel = koinViewModel<AlertsViewModel>()
        val alertsState by alertsViewModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(isMainTab) {
            if (isMainTab) {
                alertsViewModel.onEvent(AlertsEvent.OnLoadLogs)
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AnimatedVisibility(
                    visible = isMainTab,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab::class) == true
                            val (icon, label) = when (tab) {
                                RouteHomeScreen -> Icons.Default.Dashboard to "Home"
                                RouteClustersScreen -> Icons.Default.Hub to "Clusters"
                                RouteAlertsScreen -> Icons.Default.Notifications to "Alerts"
                                RouteProfileScreen -> Icons.Default.AccountCircle to "Profile"
                                else -> Icons.Default.Dashboard to ""
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab) {
                                        popUpTo(navController.graph.findStartDestination().displayName) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    if (tab == RouteAlertsScreen && alertsState.totalUnresolvedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = StatusCritical,
                                                    contentColor = Color.White
                                                ) {
                                                    Text(alertsState.totalUnresolvedCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(icon, contentDescription = label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = label)
                                    }
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = RouteSplashScreen,
                modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding())
            ) {
                composable<RouteSplashScreen> {
                    val viewModel = koinViewModel<SplashScreenViewModel>()
                    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

                    SplashScreen(
                        isLoggedIn = isLoggedIn,
                        onNavigate = { loggedIn ->
                            val destination = if (loggedIn) RouteHomeScreen else RouteLoginScreen
                            navController.navigate(destination) {
                                popUpTo(RouteSplashScreen) { inclusive = true }
                            }
                        }
                    )
                }
                composable<RouteLoginScreen> {
                    val viewModel = koinViewModel<LoginViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    LoginScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = {
                            navController.navigate(RouteHomeScreen) {
                                popUpTo(RouteHomeScreen) { inclusive = true }
                            }
                        }
                    )
                }
                composable<RouteHomeScreen> {
                    val viewModel = koinViewModel<HomeViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    HomeScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onSeeAllClusters = {
                            navController.navigate(RouteClustersScreen) {
                                popUpTo(navController.graph.findStartDestination().displayName) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onSeeAllNodes = {
                            navController.navigate(RouteNodeListScreen) {
                                popUpTo(navController.graph.findStartDestination().displayName) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNodeClick = { id, key ->
                            navController.navigate(RouteNodeScreen(id, key))
                        }
                    )
                }
                composable<RouteClustersScreen> {
                    val viewModel = koinViewModel<ClustersViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ClustersScreen(
                        onEvent = viewModel::onEvent,
                        state = state,
                        onNodeClick = { id, key ->
                            navController.navigate(RouteNodeScreen(id, key))
                        }
                    )
                }
                composable<RouteNodeListScreen> {
                    val viewModel = koinViewModel<NodeListViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    NodeListScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigate = { navController.navigate(it) }
                    )
                }
                composable<RouteAlertsScreen> {
                    AlertsScreen(
                        state = alertsState,
                        onEvent = alertsViewModel::onEvent
                    )
                }
                composable<RouteNodeScreen> { backStackEntry ->
                    val args = backStackEntry.toRoute<RouteNodeScreen>()
                    val viewModel = koinViewModel<NodeDetailViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    LaunchedEffect(args.id, args.key) {
                        viewModel.initNode(args.id, args.key)
                    }

                    NodeDetailScreen(
                        state = state,
                        onEvent = viewModel::onEvent,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                composable<RouteProfileScreen> {
                    val viewModel = koinViewModel<ProfileViewModel>()
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    ProfileScreen(
                        state = state,
                        onLogout = viewModel::logout,
                        onNavigateToLogin = {
                            navController.navigate(RouteLoginScreen) {
                                popUpTo(RouteHomeScreen) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun AppPreview() {
    KoinApplication(application = {
        modules(sharedModules)
    }) {
        App()
    }
}
