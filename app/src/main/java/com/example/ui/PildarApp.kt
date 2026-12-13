package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.BeautifulButterflyIcon
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.theme.LocalPildarColors
import com.example.ui.screens.AddEditTransactionSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PriceExplorerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.PildarTheme
import com.example.viewmodel.PildarViewModel

private enum class PildarTab(
    val route: String,
    val labelFa: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", "خانه", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TRANSACTIONS("transactions", "تراکنش‌ها", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_transactions"),
    ANALYTICS("analytics", "آمار", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_analytics"),
    GOALS("goals", "اهداف", Icons.Rounded.Flag, Icons.Outlined.Flag, "nav_goals"),
    CALCULATOR("calculator", "ماشین‌حساب", Icons.Rounded.Calculate, Icons.Outlined.Calculate, "nav_calculator"),
    SETTINGS("settings", "تنظیمات", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

private const val ROUTE_PRICE_EXPLORER = "price_explorer"
private const val ROUTE_TASKS = "tasks"

@Composable
fun PildarApp(
    viewModel: PildarViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PildarTab.HOME.route

    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var sheetInitialAmount by remember { mutableStateOf<Long?>(null) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var openCreateGoalOnGoalsScreen by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusSnackbar) {
        val msg = state.statusSnackbar
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    PildarTheme(themeMode = state.settings.themeMode) {
        val showPrimaryNav = currentRoute != ROUTE_PRICE_EXPLORER &&
            currentRoute != ROUTE_TASKS
        val isDark = LocalPildarColors.current.isDark
        val baseBg = MaterialTheme.colorScheme.background

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(baseBg)
                .drawBehind {
                    // Velvety ambient lighting halos so screens feel warm, alive, and never flat/dry
                    val topGlow = if (isDark) Color(0x2AE58454) else Color(0x28E58454)
                    val sideGlow = if (isDark) Color(0x1C6A3E78) else Color(0x1C2DD4BF)
                    val bottomGlow = if (isDark) Color(0x182DD4BF) else Color(0x20F6C28B)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(topGlow, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.08f),
                            radius = size.width * 0.85f
                        ),
                        radius = size.width * 0.85f,
                        center = Offset(size.width * 0.85f, size.height * 0.08f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(sideGlow, Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.42f),
                            radius = size.width * 0.75f
                        ),
                        radius = size.width * 0.75f,
                        center = Offset(size.width * 0.12f, size.height * 0.42f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(bottomGlow, Color.Transparent),
                            center = Offset(size.width * 0.78f, size.height * 0.88f),
                            radius = size.width * 0.7f
                        ),
                        radius = size.width * 0.7f,
                        center = Offset(size.width * 0.78f, size.height * 0.88f)
                    )
                }
        ) {
            val useNavRail = maxWidth >= 680.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showPrimaryNav && !useNavRail) {
                        HediFloatingBottomBar(
                            currentRoute = currentRoute,
                            onSelectTab = { navigateToTab(it.route) }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showPrimaryNav && useNavRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            PildarTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelFa
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.labelFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = PildarTab.HOME.route,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(PildarTab.HOME.route) {
                            HomeScreen(
                                state = state,
                                onQuickAddTransaction = { type ->
                                    editingTransaction = null
                                    sheetInitialAmount = null
                                    sheetInitialType = type
                                    showTransactionSheet = true
                                },
                                onQuickAddGoal = {
                                    openCreateGoalOnGoalsScreen = true
                                    navigateToTab(PildarTab.GOALS.route)
                                },
                                onOpenPriceExplorer = { navController.navigate(ROUTE_PRICE_EXPLORER) },
                                onOpenTasks = { navController.navigate(ROUTE_TASKS) },
                                onOpenCalculator = { navigateToTab(PildarTab.CALCULATOR.route) },
                                onOpenTransactions = { navigateToTab(PildarTab.TRANSACTIONS.route) },
                                onOpenAnalytics = { navigateToTab(PildarTab.ANALYTICS.route) },
                                onTransactionClick = { tx ->
                                    editingTransaction = tx
                                    sheetInitialAmount = null
                                    sheetInitialType = TransactionType.fromName(tx.type)
                                    showTransactionSheet = true
                                },
                                onUpdateCashOnHand = { viewModel.setCashOnHandToman(it) },
                                onTogglePrivacy = { viewModel.setHideBalances(!state.settings.hideBalances) },
                                onTriggerFunnyMessage = { viewModel.triggerRandomFunnyPreview() },
                                onDismissFunnyMessage = { viewModel.dismissFunnyMessage() }
                            )
                        }

                        composable(PildarTab.TRANSACTIONS.route) {
                            TransactionsScreen(
                                state = state,
                                onAddNew = {
                                    editingTransaction = null
                                    sheetInitialAmount = null
                                    sheetInitialType = TransactionType.EXPENSE
                                    showTransactionSheet = true
                                },
                                onEditTransaction = { tx ->
                                    editingTransaction = tx
                                    sheetInitialAmount = null
                                    sheetInitialType = TransactionType.fromName(tx.type)
                                    showTransactionSheet = true
                                },
                                onDeleteTransaction = { viewModel.deleteTransaction(it) },
                                onAddRecurring = { type, amt, title, cat, pm, days, due ->
                                    viewModel.addRecurringTransaction(type, amt, title, cat, pm, days, due)
                                },
                                onExecuteRecurring = { viewModel.executeRecurringNow(it) },
                                onDeleteRecurring = { viewModel.deleteRecurring(it) }
                            )
                        }

                        composable(PildarTab.ANALYTICS.route) {
                            AnalyticsScreen(
                                state = state,
                                onSaveBudget = { catKey, limit -> viewModel.saveBudget(catKey, limit) },
                                onDeleteBudget = { viewModel.deleteBudget(it) },
                                onUpdateCashOnHand = { viewModel.setCashOnHandToman(it) },
                                onOpenCalculator = { navigateToTab(PildarTab.CALCULATOR.route) }
                            )
                        }

                        composable(PildarTab.GOALS.route) {
                            GoalsScreen(
                                state = state,
                                openCreateInitially = openCreateGoalOnGoalsScreen,
                                onConsumedInitialCreate = { openCreateGoalOnGoalsScreen = false },
                                onOpenPriceExplorer = { navController.navigate(ROUTE_PRICE_EXPLORER) },
                                onOpenTasks = { navController.navigate(ROUTE_TASKS) },
                                onSaveGoal = { id, title, target, saved, date, desc, rem, done ->
                                    viewModel.saveGoal(id, title, target, saved, date, desc, rem, done)
                                },
                                onAddMoneyToGoal = { goal, amt -> viewModel.addMoneyToGoal(goal, amt) },
                                onToggleGoalCompleted = { viewModel.toggleGoalCompleted(it) },
                                onDeleteGoal = { viewModel.deleteGoal(it) }
                            )
                        }

                        composable(PildarTab.SETTINGS.route) {
                            SettingsScreen(
                                state = state,
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onSetFunnyMessages = { viewModel.setFunnyMessagesEnabled(it) },
                                onPreviewFunnyMessage = {
                                    viewModel.triggerRandomFunnyPreview()
                                    navigateToTab(PildarTab.HOME.route)
                                },
                                onSetShowRial = { viewModel.setShowRial(it) },
                                onSetUsePersianDigits = { viewModel.setUsePersianDigits(it) },
                                onSetHideBalances = { viewModel.setHideBalances(it) },
                                onSetNotificationsEnabled = { viewModel.setNotificationsEnabled(it) },
                                onSetBudgetAlerts = { viewModel.setBudgetAlertsEnabled(it) },
                                onSetGoalReminders = { viewModel.setGoalRemindersEnabled(it) },
                                onSetRecurringReminders = { viewModel.setRecurringRemindersEnabled(it) },
                                onSetPriceAlerts = { viewModel.setPriceAlertsEnabled(it) },
                                onSendTestNotification = { viewModel.sendTestNotification() },
                                onSelectCity = { viewModel.setSelectedCity(it) },
                                onSaveAuthorizedPriceUrl = { viewModel.setAuthorizedPriceProviderUrl(it) },
                                onCreateBackupJson = { viewModel.createBackupJson() },
                                onRestoreBackupJson = { viewModel.restoreFromBackupJson(it) },
                                onExportCsvReport = { viewModel.exportCsvReport() },
                                onResetAllData = { viewModel.resetAllData() }
                            )
                        }

                        composable(ROUTE_PRICE_EXPLORER) {
                            PriceExplorerScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectCity = { viewModel.setSelectedCity(it) },
                                onToggleFollow = { viewModel.toggleProductFollow(it) },
                                onToggleCart = { viewModel.toggleProductInCart(it) },
                                onUpdateCartQty = { prod, delta -> viewModel.updateProductCartQuantity(prod, delta) },
                                onClearCart = { viewModel.clearShoppingCart() },
                                onUpdatePriceManually = { prod, minP, maxP, source ->
                                    viewModel.updateProductPriceManually(prod, minP, maxP, source)
                                },
                                onAddCustomProduct = { name, cat, minP, maxP, source ->
                                    viewModel.addCustomProduct(name, cat, minP, maxP, source)
                                },
                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                onSyncAuthorizedProvider = { viewModel.syncPricesFromAuthorizedProvider() }
                            )
                        }

                        composable(ROUTE_TASKS) {
                            TasksScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSaveTask = { id, title, reminderMillis, subTitles, existingSubs, done, expanded ->
                                    viewModel.saveTask(id, title, reminderMillis, subTitles, existingSubs, done, expanded)
                                },
                                onToggleTaskCompleted = { viewModel.toggleTaskCompleted(it) },
                                onToggleTaskExpanded = { viewModel.toggleTaskExpanded(it) },
                                onAddSubtask = { taskId, title, count -> viewModel.addSubtask(taskId, title, count) },
                                onToggleSubtaskCompleted = { viewModel.toggleSubtaskCompleted(it) },
                                onDeleteSubtask = { viewModel.deleteSubtask(it) },
                                onDeleteTask = { viewModel.deleteTask(it) }
                            )
                        }

                        composable(PildarTab.CALCULATOR.route) {
                            CalculatorScreen(
                                state = state,
                                onBack = null,
                                onCreateTransactionFromAmount = { type, amount ->
                                    editingTransaction = null
                                    sheetInitialType = type
                                    sheetInitialAmount = amount
                                    showTransactionSheet = true
                                }
                            )
                        }
                    }
                }
            }

            if (showTransactionSheet) {
                AddEditTransactionSheet(
                    initialType = sheetInitialType,
                    initialAmountToman = sheetInitialAmount,
                    editingTransaction = editingTransaction,
                    goals = state.goals,
                    usePersianDigits = state.settings.usePersianDigits,
                    showRial = state.settings.showRialInsteadOfToman,
                    onDismiss = {
                        showTransactionSheet = false
                        editingTransaction = null
                        sheetInitialAmount = null
                    },
                    onSave = { id, type, amt, title, desc, cat, ts, time, pm, notes, goalId ->
                        viewModel.saveTransaction(id, type, amt, title, desc, cat, ts, time, pm, notes, goalId)
                        showTransactionSheet = false
                        editingTransaction = null
                        sheetInitialAmount = null
                    }
                )
            }
        }
    }
}

/**
 * Floating rounded pill bottom navigation bar inspired by the reference screenshot,
 * with warm copper active tab highlight and safe navigationBarsPadding().
 */
@Composable
private fun HediFloatingBottomBar(
    currentRoute: String,
    onSelectTab: (PildarTab) -> Unit
) {
    val isDark = LocalPildarColors.current.isDark
    val barBg = if (isDark) Color(0xF01E1611) else MaterialTheme.colorScheme.surface
    val barBorderBrush = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.outlineVariant,
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = barBg,
            border = BorderStroke(1.1.dp, barBorderBrush),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PildarTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val pillBrush = if (selected) {
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Transparent))
                    }
                    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillBrush)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 8.dp, horizontal = 1.dp)
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when {
                            tab == PildarTab.HOME -> {
                                BlendedCatPawVectorIcon(
                                    size = 20.dp,
                                    tint = tint
                                )
                            }
                            tab == PildarTab.CALCULATOR && selected -> {
                                BeautifulButterflyIcon(size = 21.dp)
                            }
                            else -> {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelFa,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.labelFa,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
