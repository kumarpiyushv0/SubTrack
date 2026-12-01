package com.example.subtrack.ui.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.InsertChartOutlined
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InsertChart
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.subtrack.core.designsystem.component.SubTrackBottomNavBar
import com.example.subtrack.core.designsystem.component.SubTrackBottomNavItem
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.model.ThemeMode
import com.example.subtrack.ui.screens.AddEditSubscriptionScreen
import com.example.subtrack.ui.screens.CategoriesScreen
import com.example.subtrack.ui.screens.DashboardScreen
import com.example.subtrack.ui.screens.InsightsScreen
import com.example.subtrack.ui.screens.OnboardingScreen
import com.example.subtrack.ui.screens.SettingsScreen
import com.example.subtrack.ui.screens.SubscriptionDetailScreen
import com.example.subtrack.ui.screens.SubscriptionsScreen
import com.example.subtrack.ui.viewmodel.MainViewModel
import com.example.subtrack.ui.viewmodel.SubscriptionFormViewModel
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable
sealed interface SubTrackNavKey : NavKey {
    @Serializable
    data object Home : SubTrackNavKey

    @Serializable
    data object Insights : SubTrackNavKey

    @Serializable
    data object Subscriptions : SubTrackNavKey

    @Serializable
    data object Categories : SubTrackNavKey

    @Serializable
    data object Settings : SubTrackNavKey

    @Serializable
    data class SubscriptionDetail(val id: String) : SubTrackNavKey

    @Serializable
    data class AddEditSubscription(
        val editingId: String? = null,
        val preselectedCategoryId: String? = null,
    ) : SubTrackNavKey
}

private enum class BottomTabId(val id: String) {
    HOME("home"),
    INSIGHTS("insights"),
    SUBSCRIPTIONS("subscriptions"),
    CATEGORIES("categories"),
    SETTINGS("settings"),
}

@Composable
fun SubTrackApp(
    deepLinkSubscriptionId: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    mainViewModel: MainViewModel = koinViewModel(),
    formViewModel: SubscriptionFormViewModel = koinViewModel(),
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val filterState by mainViewModel.subscriptionsFilter.collectAsStateWithLifecycle()
    val formState by formViewModel.form.collectAsStateWithLifecycle()
    val pendingImport by mainViewModel.pendingImport.collectAsStateWithLifecycle()
    val statusMessage by mainViewModel.statusMessage.collectAsStateWithLifecycle()

    val darkTheme = when (uiState.settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusMessage()
        }
    }

    var openAddAfterOnboarding by remember { mutableStateOf(false) }

    SubTrackTheme(darkTheme = darkTheme) {
        if (uiState.isLoading) {
            return@SubTrackTheme
        }

        if (!uiState.settings.onboardingCompleted) {
            OnboardingScreen(
                initialCurrency = uiState.settings.reportingCurrency,
                onFinishWithAdd = { currency ->
                    openAddAfterOnboarding = true
                    mainViewModel.completeOnboarding(currency, withSampleData = false)
                },
                onFinishWithSample = { currency ->
                    mainViewModel.completeOnboarding(currency, withSampleData = true)
                },
                onSkip = { currency ->
                    mainViewModel.completeOnboarding(currency, withSampleData = false)
                },
            )
            return@SubTrackTheme
        }

        // Independent Nav 3 back stacks for each of the 5 Figma bottom tabs
        val homeBackStack = rememberNavBackStack(SubTrackNavKey.Home)
        val insightsBackStack = rememberNavBackStack(SubTrackNavKey.Insights)
        val subscriptionsBackStack = rememberNavBackStack(SubTrackNavKey.Subscriptions)
        val categoriesBackStack = rememberNavBackStack(SubTrackNavKey.Categories)
        val settingsBackStack = rememberNavBackStack(SubTrackNavKey.Settings)

        var selectedTabId by rememberSaveable { mutableStateOf(BottomTabId.HOME.id) }
        var previousTabIndex by remember { mutableIntStateOf(0) }

        fun tabIndex(id: String): Int = when (id) {
            BottomTabId.HOME.id -> 0
            BottomTabId.INSIGHTS.id -> 1
            BottomTabId.SUBSCRIPTIONS.id -> 2
            BottomTabId.CATEGORIES.id -> 3
            BottomTabId.SETTINGS.id -> 4
            else -> 0
        }

        LaunchedEffect(deepLinkSubscriptionId) {
            val targetId = deepLinkSubscriptionId
            if (!targetId.isNullOrBlank()) {
                previousTabIndex = tabIndex(selectedTabId)
                selectedTabId = BottomTabId.HOME.id
                if (homeBackStack.lastOrNull() != SubTrackNavKey.SubscriptionDetail(targetId)) {
                    homeBackStack.add(SubTrackNavKey.SubscriptionDetail(targetId))
                }
                onDeepLinkConsumed()
            }
        }

        LaunchedEffect(openAddAfterOnboarding, uiState.settings.onboardingCompleted) {
            if (openAddAfterOnboarding && uiState.settings.onboardingCompleted) {
                openAddAfterOnboarding = false
                formViewModel.loadForCreate(
                    defaultCurrency = uiState.settings.reportingCurrency,
                    defaultLeadDays = uiState.settings.defaultReminderLeadDays,
                    preselectedCategoryId = null,
                )
                homeBackStack.add(SubTrackNavKey.AddEditSubscription())
            }
        }

        val activeBackStack = when (selectedTabId) {
            BottomTabId.INSIGHTS.id -> insightsBackStack
            BottomTabId.SUBSCRIPTIONS.id -> subscriptionsBackStack
            BottomTabId.CATEGORIES.id -> categoriesBackStack
            BottomTabId.SETTINGS.id -> settingsBackStack
            else -> homeBackStack
        }

        val navItems = remember {
            listOf(
                SubTrackBottomNavItem(
                    id = BottomTabId.HOME.id,
                    label = "Home",
                    icon = Icons.Outlined.Home,
                    selectedIcon = Icons.Rounded.Home,
                ),
                SubTrackBottomNavItem(
                    id = BottomTabId.INSIGHTS.id,
                    label = "Insights",
                    icon = Icons.Outlined.InsertChartOutlined,
                    selectedIcon = Icons.Rounded.InsertChart,
                ),
                SubTrackBottomNavItem(
                    id = BottomTabId.SUBSCRIPTIONS.id,
                    label = "Subscriptions",
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    selectedIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
                ),
                SubTrackBottomNavItem(
                    id = BottomTabId.CATEGORIES.id,
                    label = "Categories",
                    icon = Icons.Outlined.GridView,
                    selectedIcon = Icons.Rounded.GridView,
                ),
                SubTrackBottomNavItem(
                    id = BottomTabId.SETTINGS.id,
                    label = "Settings",
                    icon = Icons.Outlined.PersonOutline,
                    selectedIcon = Icons.Rounded.Person,
                ),
            )
        }

        val currentTop = activeBackStack.lastOrNull()
        val showBottomBar = currentTop is SubTrackNavKey.Home ||
            currentTop is SubTrackNavKey.Insights ||
            currentTop is SubTrackNavKey.Subscriptions ||
            currentTop is SubTrackNavKey.Categories ||
            currentTop is SubTrackNavKey.Settings

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = SubTrackTheme.colors.sheetSurface,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = tween(250, easing = FastOutSlowInEasing),
                    ) + fadeIn(tween(200)),
                    exit = slideOutVertically(
                        targetOffsetY = { it },
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                    ) + fadeOut(tween(180)),
                ) {
                    SubTrackBottomNavBar(
                        items = navItems,
                        selectedId = selectedTabId,
                        onSelect = { item ->
                            if (selectedTabId == item.id) {
                                while (activeBackStack.size > 1) {
                                    activeBackStack.removeAt(activeBackStack.lastIndex)
                                }
                            } else {
                                previousTabIndex = tabIndex(selectedTabId)
                                selectedTabId = item.id
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                val movingForward = tabIndex(selectedTabId) >= previousTabIndex
                NavDisplay(
                    backStack = activeBackStack,
                    onBack = {
                        if (activeBackStack.size > 1) {
                            activeBackStack.removeAt(activeBackStack.lastIndex)
                        }
                    },
                    transitionSpec = {
                        val dir = if (movingForward) 1 else -1
                        (slideInHorizontally(
                            initialOffsetX = { fullWidth -> dir * (fullWidth / 2) },
                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                        ) + fadeIn(tween(280, easing = FastOutSlowInEasing))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -dir * (fullWidth / 3) },
                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                            ) + fadeOut(tween(220)))
                    },
                    popTransitionSpec = {
                        (slideInHorizontally(
                            initialOffsetX = { fullWidth -> -(fullWidth / 3) },
                            animationSpec = tween(300, easing = FastOutSlowInEasing),
                        ) + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth / 2 },
                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                            ) + fadeOut(tween(220)))
                    },
                    predictivePopTransitionSpec = {
                        (slideInHorizontally(
                            initialOffsetX = { fullWidth -> -(fullWidth / 3) },
                            animationSpec = tween(300, easing = FastOutSlowInEasing),
                        ) + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth / 2 },
                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                            ) + fadeOut(tween(220)))
                    },
                    entryProvider = entryProvider {
                        entry<SubTrackNavKey.Home> {
                            DashboardScreen(
                                uiState = uiState,
                                onAddSubscription = {
                                    formViewModel.loadForCreate(
                                        defaultCurrency = uiState.settings.reportingCurrency,
                                        defaultLeadDays = uiState.settings.defaultReminderLeadDays,
                                        preselectedCategoryId = null,
                                    )
                                    homeBackStack.add(SubTrackNavKey.AddEditSubscription())
                                },
                                onSeedSampleData = mainViewModel::seedSampleData,
                                onClearSampleData = mainViewModel::clearSampleData,
                                onOpenSubscription = { id ->
                                    homeBackStack.add(SubTrackNavKey.SubscriptionDetail(id))
                                },
                                onConfirmRenewal = mainViewModel::confirmRenewal,
                                onConvertTrial = mainViewModel::convertTrialToPaid,
                                onSeeAllSubscriptions = {
                                    mainViewModel.clearSubscriptionFilters()
                                    previousTabIndex = tabIndex(selectedTabId)
                                    selectedTabId = BottomTabId.SUBSCRIPTIONS.id
                                },
                                onOpenSettings = {
                                    previousTabIndex = tabIndex(selectedTabId)
                                    selectedTabId = BottomTabId.SETTINGS.id
                                },
                            )
                        }

                        entry<SubTrackNavKey.Insights> {
                            InsightsScreen(
                                uiState = uiState,
                                onAddSubscription = {
                                    formViewModel.loadForCreate(
                                        defaultCurrency = uiState.settings.reportingCurrency,
                                        defaultLeadDays = uiState.settings.defaultReminderLeadDays,
                                        preselectedCategoryId = null,
                                    )
                                    insightsBackStack.add(SubTrackNavKey.AddEditSubscription())
                                },
                            )
                        }

                        entry<SubTrackNavKey.Subscriptions> {
                            SubscriptionsScreen(
                                uiState = uiState,
                                filterState = filterState,
                                onSearchQueryChange = mainViewModel::updateSearchQuery,
                                onStatusFilterChange = mainViewModel::setStatusFilter,
                                onCategoryFilterChange = mainViewModel::setCategoryFilter,
                                onSortOptionChange = mainViewModel::setSortOption,
                                onClearAllFilters = mainViewModel::clearSubscriptionFilters,
                                onAddSubscription = {
                                    formViewModel.loadForCreate(
                                        defaultCurrency = uiState.settings.reportingCurrency,
                                        defaultLeadDays = uiState.settings.defaultReminderLeadDays,
                                        preselectedCategoryId = filterState.selectedCategoryId,
                                    )
                                    subscriptionsBackStack.add(SubTrackNavKey.AddEditSubscription())
                                },
                                onOpenSubscription = { id ->
                                    subscriptionsBackStack.add(SubTrackNavKey.SubscriptionDetail(id))
                                },
                            )
                        }

                        entry<SubTrackNavKey.Categories> {
                            CategoriesScreen(
                                uiState = uiState,
                                onSelectCategory = { catId ->
                                    mainViewModel.setCategoryFilter(catId)
                                    previousTabIndex = tabIndex(selectedTabId)
                                    selectedTabId = BottomTabId.SUBSCRIPTIONS.id
                                },
                                onAddCustomCategory = mainViewModel::addCustomCategory,
                            )
                        }

                        entry<SubTrackNavKey.Settings> {
                            SettingsScreen(
                                uiState = uiState,
                                viewModel = mainViewModel,
                                pendingImport = pendingImport,
                            )
                        }

                        entry<SubTrackNavKey.SubscriptionDetail> { key ->
                            val sub = uiState.subscriptions.firstOrNull { it.id == key.id }
                            val cat = uiState.categories.firstOrNull { it.id == sub?.categoryId }
                            SubscriptionDetailScreen(
                                subscription = sub,
                                category = cat,
                                onBack = {
                                    if (activeBackStack.size > 1) {
                                        activeBackStack.removeAt(activeBackStack.lastIndex)
                                    }
                                },
                                onEdit = { editingSub ->
                                    formViewModel.loadForEdit(editingSub)
                                    activeBackStack.add(SubTrackNavKey.AddEditSubscription(editingId = editingSub.id))
                                },
                                onConfirmRenewal = mainViewModel::confirmRenewal,
                                onConvertTrial = mainViewModel::convertTrialToPaid,
                                onUpdateStatus = mainViewModel::updateStatus,
                                onDelete = mainViewModel::deleteSubscription,
                            )
                        }

                        entry<SubTrackNavKey.AddEditSubscription> {
                            AddEditSubscriptionScreen(
                                formState = formState,
                                formViewModel = formViewModel,
                                categories = uiState.categories,
                                existingSubscriptions = uiState.subscriptions,
                                onBack = {
                                    if (activeBackStack.size > 1) {
                                        activeBackStack.removeAt(activeBackStack.lastIndex)
                                    }
                                },
                                onSaved = {
                                    if (activeBackStack.size > 1) {
                                        activeBackStack.removeAt(activeBackStack.lastIndex)
                                    }
                                },
                            )
                        }
                    },
                )
            }
        }
    }
}
