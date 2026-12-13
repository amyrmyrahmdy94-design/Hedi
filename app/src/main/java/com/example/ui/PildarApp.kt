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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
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
import com.example.ui.components.CatPawWithPencilIcon
import com.example.ui.components.InitialBalanceOnboardingDialog
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.FeaturedCopperBorderLight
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
                    // Rich velvety ambient lighting halos tailored equally for Dark & Light modes
                    val topGlow = if (isDark) Color(0x2EE58454) else Color(0x3DE88A52)
                    val sideGlow = if (isDark) Color(0x206A3E78) else Color(0x249B6CB8)
                    val bottomGlow = if (isDark) Color(0x1E2DD4BF) else Color(0x2A23B3A0)
                    val warmCenterWash = if (isDark) Color(0x10F4B976) else Color(0x22FFD5A5)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(topGlow, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.08f),
                            radius = size.width * 0.88f
                        ),
                        radius = size.width * 0.88f,
                        center = Offset(size.width * 0.85f, size.height * 0.08f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(sideGlow, Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.42f),
                            radius = size.width * 0.78f
                        ),
                        radius = size.width * 0.78f,
                        center = Offset(size.width * 0.12f, size.height * 0.42f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(bottomGlow, Color.Transparent),
                            center = Offset(size.width * 0.78f, size.height * 0.88f),
                            radius = size.width * 0.72f
                        ),
                        radius = size.width * 0.72f,
                        center = Offset(size.width * 0.78f, size.height * 0.88f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(warmCenterWash, Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.55f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.5f, size.height * 0.55f)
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
                                        when (tab) {
                                            PildarTab.HOME -> BlendedCatPawVectorIcon(
                                                size = 20.dp,
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            PildarTab.GOALS -> CatPawWithPencilIcon(
                                                size = 21.dp,
                                                modifier = Modifier.alpha(if (selected) 1f else 0.78f)
                                            )
                                            else -> Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelFa
                                            )
                                        }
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

            // First-launch starting balance onboarding dialog
            if (state.isSettingsLoaded &&
                !state.settings.hasCompletedInitialBalanceOnboarding &&
                state.transactions.isEmpty()
            ) {
                InitialBalanceOnboardingDialog(
                    showRial = state.settings.showRialInsteadOfToman,
                    usePersianDigits = state.settings.usePersianDigits,
                    onConfirm = { amountToman, paymentMethod ->
                        viewModel.completeInitialBalanceOnboarding(amountToman, paymentMethod)
                    },
                    onSkip = { viewModel.skipInitialBalanceOnboarding() }
                )
            }
        }
    }
}

/**
 * Floating rounded pill bottom navigation bar with rich copper-gold-turquoise metallic border,
 * an iridescent butterfly perched gracefully right on the top border rim,
 * Cat Paw home icon, and Cat Paw holding a Pencil on the Goals tab.
 */
@Composable
private fun HediFloatingBottomBar(
    currentRoute: String,
    onSelectTab: (PildarTab) -> Unit
) {
    val isDark = LocalPildarColors.current.isDark
    val barBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xF5261B15), Color(0xF519120E))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFAFFFBF6), Color(0xFAFAF0E4))
        )
    }
    val barBorderBrush = Brush.horizontalGradient(
        colors = if (isDark) {
            listOf(
                FeaturedCopperBorderDark.copy(alpha = 0.85f),
                Color(0xA6F4B976),
                Color(0x88A06CC8),
                Color(0x992DD4BF),
                FeaturedCopperBorderDark.copy(alpha = 0.85f)
            )
        } else {
            listOf(
                FeaturedCopperBorderLight,
                Color(0xD9D4843E),
                Color(0xB3935BA8),
                Color(0xCC0D8A7B),
                FeaturedCopperBorderLight
            )
        }
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 8.dp)
    ) {
        // Main floating navigation pill with generous top space for the rim butterfly
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            border = BorderStroke(1.45.dp, barBorderBrush),
            shadowElevation = if (isDark) 12.dp else 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(barBrush)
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
                                colors = if (isDark) {
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFFFDFC7),
                                        Color(0xFFF6C8A4).copy(alpha = 0.72f)
                                    )
                                }
                            )
                        } else {
                            Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Transparent))
                        }
                        val pillBorder = if (selected) {
                            BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.48f else 0.55f)
                            )
                        } else null
                        val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSelectTab(tab) }
                                .testTag(tab.testTag),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = pillBorder
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(pillBrush)
                                    .padding(vertical = 8.dp, horizontal = 1.dp),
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
                                    tab == PildarTab.GOALS -> {
                                        CatPawWithPencilIcon(
                                            size = 21.dp,
                                            modifier = Modifier.alpha(if (selected) 1f else 0.80f)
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

        // Delicate iridescent butterfly perched right ON the top border rim of the bottom bar!
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 22.dp)
                .size(26.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isDark) Color(0x55E58454) else Color(0x66F09B64),
                                Color.Transparent
                            )
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            BeautifulButterflyIcon(
                size = 23.dp,
                modifier = Modifier.rotate(-14f)
            )
        }

        // Subtle matching mini cat-paw jewel resting along the opposite top rim edge
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 5.dp)
                .size(16.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isDark) Color(0x442DD4BF) else Color(0x550D8A7B),
                                Color.Transparent
                            )
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            BlendedCatPawVectorIcon(
                size = 13.dp,
                tint = if (isDark) Color(0xE0F4B976) else MaterialTheme.colorScheme.primary
            )
        }
    }
}
