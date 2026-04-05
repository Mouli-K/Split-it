package com.mouli.splitit.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouli.splitit.data.GoogleCredentialClient
import com.mouli.splitit.ui.viewmodel.SplitItViewModel
import kotlinx.coroutines.launch

private sealed class MainDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Home : MainDestination("home", "Home", Icons.Outlined.Home)
    data object Groups : MainDestination("groups", "Groups", Icons.Outlined.Group)
    data object Activity : MainDestination("activity", "Activity", Icons.Outlined.ReceiptLong)
    data object Insights : MainDestination("insights", "Insights", Icons.Outlined.Analytics)
    data object Account : MainDestination("account", "Account", Icons.Outlined.Person)
}

private val mainDestinations = listOf(
    MainDestination.Home,
    MainDestination.Groups,
    MainDestination.Activity,
    MainDestination.Insights,
    MainDestination.Account,
)

@Composable
fun SplitItApp(
    viewModel: SplitItViewModel,
    googleCredentialClient: GoogleCredentialClient,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var notificationsGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED,
        )
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsGranted = it
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(uiState.session.userId) {
        if (uiState.session.userId != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsGranted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(uiState.session.userId, uiState.activity, notificationsGranted) {
        if (uiState.session.userId != null && notificationsGranted) {
            viewModel.notifyForActivities(uiState.activity)
        }
    }

    when {
        !uiState.firebaseConfigured -> {
            SetupRequiredScreen()
        }

        uiState.session.userId == null -> {
            AuthScreen(
                onSignIn = viewModel::signInEmail,
                onSignUp = viewModel::signUpEmail,
                onGoogleSignIn = {
                    scope.launch {
                        googleCredentialClient.requestIdToken(context)
                            .onSuccess(viewModel::signInWithGoogle)
                            .onFailure { viewModel.showMessage(it.message ?: "Google sign-in failed.") }
                    }
                },
            )
        }

        uiState.profile == null -> {
            AppLoadingScreen(
                title = "Loading your space",
                subtitle = "Pulling your profile, balances, and groups from Firebase.",
            )
        }

        uiState.profile?.isProfileComplete == false -> {
            OnboardingScreen(
                session = uiState.session,
                profile = uiState.profile!!,
                onSave = viewModel::completeProfile,
                onSignOut = viewModel::signOut,
            )
        }

        else -> {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route.orEmpty()
            val showBottomBar = currentRoute in mainDestinations.map { it.route }

            // Close app instead of navigating between tabs
            if (showBottomBar) {
                BackHandler {
                    (context as? ComponentActivity)?.finish()
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButtonPosition = FabPosition.Center,
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar {
                            mainDestinations.forEach { destination ->
                                NavigationBarItem(
                                    selected = currentRoute == destination.route,
                                    onClick = {
                                        navController.navigate(destination.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(destination.icon, contentDescription = destination.label) },
                                    label = { Text(destination.label) },
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    when {
                        currentRoute == MainDestination.Home.route ||
                            currentRoute == MainDestination.Groups.route ||
                            currentRoute == MainDestination.Activity.route -> {
                            FloatingActionButton(onClick = { navController.navigate("expense_target") }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add expense")
                            }
                        }

                        currentRoute == "group_detail/{groupId}" -> {
                            val groupId = backStackEntry?.arguments?.getString("groupId").orEmpty()
                            if (groupId.isNotBlank()) {
                                FloatingActionButton(onClick = { navController.navigate("add_expense/$groupId") }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add expense")
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding()),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = MainDestination.Home.route,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(MainDestination.Home.route) {
                            HomeScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onOpenGroup = { groupId -> navController.navigate("group_detail/$groupId") },
                                onAddExpense = { groupId -> navController.navigate("add_expense/$groupId") },
                            )
                        }
                        composable(MainDestination.Groups.route) {
                            GroupsScreen(
                                uiState = uiState,
                                onOpenGroup = { groupId -> navController.navigate("group_detail/$groupId") },
                                onCreateGroup = { navController.navigate("create_group") },
                                onManageFriends = { navController.navigate("friends") },
                            )
                        }
                        composable(MainDestination.Activity.route) {
                            ActivityScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onOpenGroup = { groupId -> navController.navigate("group_detail/$groupId") },
                            )
                        }
                        composable(MainDestination.Insights.route) {
                            InsightsScreen(uiState = uiState)
                        }
                        composable(MainDestination.Account.route) {
                            AccountScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                themeMode = uiState.themeMode,
                                onSelectTheme = viewModel::setThemeMode,
                                onSignOut = viewModel::signOut,
                            )
                        }
                        composable("friends") {
                            FriendsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable("expense_target") {
                            ExpenseTargetScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onCreateGroup = { navController.navigate("create_group") },
                                onSelectGroup = { groupId -> navController.navigate("add_expense/$groupId") },
                                onSelectPerson = { person ->
                                    viewModel.startDirectExpense(person) { groupId ->
                                        navController.navigate("add_expense/$groupId") {
                                            popUpTo("expense_target") { inclusive = true }
                                        }
                                    }
                                },
                                searchUsers = viewModel::searchUsers,
                            )
                        }
                        composable("create_group") {
                            CreateGroupScreen(
                                onBack = { navController.popBackStack() },
                                onCreateGroup = { name, type, members, simplifyDebts ->
                                    viewModel.createGroup(name, type, members, simplifyDebts) { groupId ->
                                        navController.popBackStack()
                                        navController.navigate("group_detail/$groupId")
                                    }
                                },
                                searchUsers = viewModel::searchUsers,
                            )
                        }
                        composable(
                            route = "group_detail/{groupId}",
                            arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId").orEmpty()
                            GroupDetailScreen(
                                viewModel = viewModel,
                                groupId = groupId,
                                onBack = { navController.popBackStack() },
                                onOpenSettings = { navController.navigate("group_settings/$groupId") },
                                onSettleUp = { payeeId, amount ->
                                    navController.navigate("settle/$groupId/$payeeId/$amount")
                                },
                                onAddExpense = { navController.navigate("add_expense/$groupId") },
                                onEditExpense = { expenseId -> navController.navigate("edit_expense/$groupId/$expenseId") },
                            )
                        }
                        composable(
                            route = "group_settings/{groupId}",
                            arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId").orEmpty()
                            GroupSettingsScreen(
                                viewModel = viewModel,
                                groupId = groupId,
                                onBack = { navController.popBackStack() },
                                onDone = { navController.popBackStack() },
                                onAddPeople = { navController.navigate("add_people/$groupId") },
                                onDeleted = {
                                    navController.navigate(MainDestination.Groups.route) {
                                        popUpTo(navController.graph.findStartDestination().id)
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }
                        composable(
                            route = "add_people/{groupId}",
                            arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId").orEmpty()
                            AddPeopleScreen(
                                viewModel = viewModel,
                                groupId = groupId,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(
                            route = "add_expense/{groupId}",
                            arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId").orEmpty()
                            AddExpenseScreen(
                                viewModel = viewModel,
                                groupId = groupId,
                                expenseId = null,
                                onBack = { navController.popBackStack() },
                                onSaved = { navController.popBackStack() },
                            )
                        }
                        composable(
                            route = "edit_expense/{groupId}/{expenseId}",
                            arguments = listOf(
                                navArgument("groupId") { type = NavType.StringType },
                                navArgument("expenseId") { type = NavType.StringType },
                            ),
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId").orEmpty()
                            val expenseId = entry.arguments?.getString("expenseId").orEmpty()
                            AddExpenseScreen(
                                viewModel = viewModel,
                                groupId = groupId,
                                expenseId = expenseId,
                                onBack = { navController.popBackStack() },
                                onSaved = { navController.popBackStack() },
                            )
                        }
                        composable(
                            route = "settle/{groupId}/{payeeId}/{amount}",
                            arguments = listOf(
                                navArgument("groupId") { type = NavType.StringType },
                                navArgument("payeeId") { type = NavType.StringType },
                                navArgument("amount") { type = NavType.StringType },
                            ),
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId").orEmpty()
                            val payeeId = entry.arguments?.getString("payeeId").orEmpty()
                            val amount = entry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                            SettleUpScreen(
                                viewModel = viewModel,
                                groupId = groupId,
                                payeeId = payeeId,
                                amount = amount,
                                onBack = { navController.popBackStack() },
                                onSettled = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
