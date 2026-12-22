package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.GoalAnalytics
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.FinancialGoalEntity
import com.example.ui.components.BeautifulButterflyIcon
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.components.CatPawWithPencilBadge
import com.example.ui.components.CatPawWithPencilIcon
import com.example.ui.components.CatPiggyBankWithButterflyCoin
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.PildarCard
import com.example.ui.components.SoftButterflyWatermark
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState

private val quickDepositOptions = listOf(
    100_000L to "+۱۰۰ هزار",
    500_000L to "+۵۰۰ هزار",
    1_000_000L to "+۱ میلیون"
)

@Composable
fun GoalsScreen(
    state: PildarUiState,
    openCreateInitially: Boolean,
    onConsumedInitialCreate: () -> Unit,
    onOpenPriceExplorer: () -> Unit,
    onOpenTasks: () -> Unit,
    onSaveGoal: (
        existingId: Long,
        title: String,
        targetAmountToman: Long,
        savedAmountToman: Long,
        targetDateMillis: Long,
        description: String,
        reminderEnabled: Boolean,
        isCompleted: Boolean
    ) -> Unit,
    onAddMoneyToGoal: (FinancialGoalEntity, Long) -> Unit,
    onToggleGoalCompleted: (FinancialGoalEntity) -> Unit,
    onDeleteGoal: (FinancialGoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val isDark = LocalPildarColors.current.isDark
    var showCreateOrEditDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<FinancialGoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<FinancialGoalEntity?>(null) }
    var filterTab by remember { mutableIntStateOf(0) } // 0=همه, 1=فعال, 2=تکمیل‌شده

    if (openCreateInitially && !showCreateOrEditDialog) {
        editingGoal = null
        showCreateOrEditDialog = true
        onConsumedInitialCreate()
    }

    val totalSaved = remember(state.goals) { state.goals.sumOf { it.savedAmountToman } }
    val totalTarget = remember(state.goals) { state.goals.sumOf { it.targetAmountToman } }
    val totalRemaining = (totalTarget - totalSaved).coerceAtLeast(0L)
    val completedCount = remember(state.goals) { state.goals.count { it.isCompleted } }
    val activeCount = (state.goals.size - completedCount).coerceAtLeast(0)
    val overallProgress = if (totalTarget > 0L) (totalSaved.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f) else 0f

    val filteredAnalytics = remember(state.goalAnalytics, filterTab) {
        when (filterTab) {
            1 -> state.goalAnalytics.filter { !it.goal.isCompleted }
            2 -> state.goalAnalytics.filter { it.goal.isCompleted }
            else -> state.goalAnalytics
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("goals_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Unified Brand Header with Cat Paw holding a Pencil
            item {
                HediBrandPageHeader(
                    title = "اهداف مالی و پس‌انداز",
                    subtitle = "رویاهاتو یک‌بهیک با قلک گربه‌ای بساز",
                    badgeContent = { CatPawWithPencilBadge(size = 46.dp) }
                )
            }

            // 2. Luxury Savings Vault Hero Card (Gradient Mesh + Glowing Progress Ring + Cat Piggy Bank + KPI Chips)
            item {
                GoalsVaultHeroCard(
                    totalSaved = totalSaved,
                    totalTarget = totalTarget,
                    totalRemaining = totalRemaining,
                    activeCount = activeCount,
                    completedCount = completedCount,
                    overallProgress = overallProgress,
                    showRial = settings.showRialInsteadOfToman,
                    usePersianDigits = settings.usePersianDigits,
                    hideBalances = settings.hideBalances,
                    isDark = isDark
                )
            }

            // 3. Sleek Side-by-Side Shortcut Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoalsShortcutTile(
                        title = "با پولم چی بخرم؟",
                        subtitle = "کاوشگر قیمت و سبد",
                        accentColor = MaterialTheme.colorScheme.primary,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = "کاوشگر قیمت",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = onOpenPriceExplorer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goals_open_price_explorer")
                    )
                    GoalsShortcutTile(
                        title = "یادداشت و یادآور",
                        subtitle = "با زنگ هشدار گوشی",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        iconContent = { BeautifulButterflyIcon(size = 22.dp) },
                        onClick = onOpenTasks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goals_open_tasks")
                    )
                }
            }

            // 4. Filter Tabs (when user has goals)
            if (state.goals.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterTab == 0,
                            onClick = { filterTab = 0 },
                            label = {
                                Text("همه (${PersianFormatters.formatDigits(state.goals.size.toString(), settings.usePersianDigits)})")
                            },
                            modifier = Modifier.testTag("goals_filter_all")
                        )
                        FilterChip(
                            selected = filterTab == 1,
                            onClick = { filterTab = 1 },
                            label = {
                                Text("در حال پیشرفت (${PersianFormatters.formatDigits(activeCount.toString(), settings.usePersianDigits)})")
                            },
                            modifier = Modifier.testTag("goals_filter_active")
                        )
                        FilterChip(
                            selected = filterTab == 2,
                            onClick = { filterTab = 2 },
                            label = {
                                Text("تکمیل‌شده (${PersianFormatters.formatDigits(completedCount.toString(), settings.usePersianDigits)})")
                            },
                            modifier = Modifier.testTag("goals_filter_completed")
                        )
                    }
                }
            }

            // 5. Goals List / Empty State
            if (state.goalAnalytics.isEmpty()) {
                item {
                    PildarCard(
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CatPawWithPencilBadge(size = 72.dp)
                            Text(
                                text = "اولین رویای مالی‌ت رو بساز!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "خرید گوشی جدید، سفر رویایی، صندوق اضطراری یا پس‌انداز طلا رو ثبت کن تا با قلک گربه‌ای و واریز سریع هر روز نزدیک‌ترش بشی.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    editingGoal = null
                                    showCreateOrEditDialog = true
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ایجاد اولین هدف مالی")
                            }
                        }
                    }
                }
            } else if (filteredAnalytics.isEmpty()) {
                item {
                    PildarCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "هدفی در این دسته نیست",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "می‌توانید فیلتر «همه» را انتخاب کنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredAnalytics, key = { it.goal.id }) { analytics ->
                    GodTierGoalCard(
                        analytics = analytics,
                        showRial = settings.showRialInsteadOfToman,
                        usePersianDigits = settings.usePersianDigits,
                        hideBalances = settings.hideBalances,
                        isDark = isDark,
                        onQuickDeposit = { amount -> onAddMoneyToGoal(analytics.goal, amount) },
                        onAddCustomMoney = { contributingGoal = analytics.goal },
                        onEdit = {
                            editingGoal = analytics.goal
                            showCreateOrEditDialog = true
                        },
                        onToggleComplete = { onToggleGoalCompleted(analytics.goal) },
                        onDelete = { onDeleteGoal(analytics.goal) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingGoal = null
                showCreateOrEditDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_goal_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "افزودن هدف مالی")
        }
    }

    if (showCreateOrEditDialog) {
        GoalEditorDialog(
            editingGoal = editingGoal,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { showCreateOrEditDialog = false },
            onSave = { id, title, target, saved, targetDate, desc, reminder, completed ->
                onSaveGoal(id, title, target, saved, targetDate, desc, reminder, completed)
                showCreateOrEditDialog = false
            }
        )
    }

    contributingGoal?.let { goal ->
        AddMoneyToGoalDialog(
            goal = goal,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { contributingGoal = null },
            onConfirm = { amount ->
                onAddMoneyToGoal(goal, amount)
                contributingGoal = null
            }
        )
    }
}

@Composable
private fun GoalsVaultHeroCard(
    totalSaved: Long,
    totalTarget: Long,
    totalRemaining: Long,
    activeCount: Int,
    completedCount: Int,
    overallProgress: Float,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    isDark: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = overallProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "goalsHeroProgress"
    )
    val heroPrimary = MaterialTheme.colorScheme.primary
    val heroSecondary = MaterialTheme.colorScheme.secondary
    val heroTertiary = MaterialTheme.colorScheme.tertiary

    val heroBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF472318),
                Color(0xFF2B1A2D),
                Color(0xFF142E2B)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFE4CE),
                Color(0xFFF6DAF0),
                Color(0xFFD6F4EC)
            )
        )
    }
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            if (isDark) FeaturedCopperBorderDark else heroPrimary.copy(alpha = 0.72f),
            heroTertiary.copy(alpha = 0.65f),
            heroSecondary.copy(alpha = 0.72f)
        )
    )
    val titleColor = if (isDark) Color(0xFFFFF4EA) else Color(0xFF28150D)
    val subColor = if (isDark) Color(0xFFDDC5B5) else Color(0xFF6B4B3B)
    val chipBg = if (isDark) Color(0x38FFFFFF) else Color(0x80FFFFFF)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        border = BorderStroke(1.4.dp, borderBrush),
        shadowElevation = if (isDark) 8.dp else 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(heroBrush)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SoftButterflyWatermark(
                size = 44.dp,
                tint = heroPrimary.copy(alpha = if (isDark) 0.14f else 0.12f),
                rotationDeg = -22f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = 10.dp)
            )
            BlendedCatPawVectorIcon(
                size = 20.dp,
                tint = heroTertiary.copy(alpha = 0.24f),
                rotationDeg = 18f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Animated Glowing Progress Ring wrapping the Cat Piggy Bank!
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 7.dp.toPx()
                            val inset = stroke / 2f + 2.dp.toPx()
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            val topLeft = Offset(inset, inset)
                            drawArc(
                                color = if (isDark) Color(0x33FFFFFF) else Color(0x28000000),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(heroPrimary, heroTertiary, heroSecondary, heroPrimary)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        CatPiggyBankWithButterflyCoin(
                            width = 86.dp,
                            height = 82.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = heroPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "خزانه پس‌انداز اهداف",
                                style = MaterialTheme.typography.labelMedium,
                                color = subColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = PersianFormatters.formatCurrency(
                                totalSaved,
                                showRial = showRial,
                                hideAmount = hideBalances,
                                usePersianDigits = usePersianDigits
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = heroSecondary.copy(alpha = if (isDark) 0.25f else 0.16f),
                            border = BorderStroke(1.dp, heroSecondary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = heroSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "پیشرفت کل: ${PersianFormatters.formatPercent(overallProgress, usePersianDigits)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDark) Color(0xFFBDF8EE) else heroSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 3 Mini KPI Tiles inside the Vault
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VaultMiniKpi(
                        label = "فعال",
                        value = PersianFormatters.formatDigits(activeCount.toString(), usePersianDigits),
                        bg = chipBg,
                        titleColor = titleColor,
                        subColor = subColor,
                        modifier = Modifier.weight(0.75f)
                    )
                    VaultMiniKpi(
                        label = "تکمیل‌شده",
                        value = PersianFormatters.formatDigits(completedCount.toString(), usePersianDigits),
                        bg = chipBg,
                        titleColor = heroSecondary,
                        subColor = subColor,
                        modifier = Modifier.weight(0.9f)
                    )
                    VaultMiniKpi(
                        label = "باقی‌مانده کل",
                        value = PersianFormatters.formatCurrency(totalRemaining, showRial = showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                        bg = chipBg,
                        titleColor = titleColor,
                        subColor = subColor,
                        modifier = Modifier.weight(1.55f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultMiniKpi(
    label: String,
    value: String,
    bg: Color,
    titleColor: Color,
    subColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = subColor,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GoalsShortcutTile(
    title: String,
    subtitle: String,
    accentColor: Color,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PildarCard(
        onClick = onClick,
        borderColor = accentColor.copy(alpha = 0.4f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GodTierGoalCard(
    analytics: GoalAnalytics,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    isDark: Boolean,
    onQuickDeposit: (Long) -> Unit,
    onAddCustomMoney: () -> Unit,
    onEdit: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val goal = analytics.goal
    val pildarColors = LocalPildarColors.current
    val accent = if (goal.isCompleted) pildarColors.income else MaterialTheme.colorScheme.primary
    val animatedProgress by animateFloatAsState(
        targetValue = analytics.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "goalCardProgress_${goal.id}"
    )

    val daysRemaining = remember(goal.targetDateMillis) {
        ((goal.targetDateMillis - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)
    }

    val cardBgBrush = if (goal.isCompleted) {
        Brush.linearGradient(
            colors = if (isDark) listOf(Color(0xFF15322A), Color(0xFF1B2320))
            else listOf(Color(0xFFE7F9F2), Color(0xFFF6FFFC))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surface
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (goal.isCompleted) 1.5.dp else 1.2.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    accent.copy(alpha = if (goal.isCompleted) 0.72f else 0.42f),
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)
                )
            )
        ),
        shadowElevation = if (isDark) 4.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardBgBrush)
            .animateContentSize()
            .testTag("goal_card_${goal.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SoftButterflyWatermark(
                size = 38.dp,
                tint = accent.copy(alpha = if (isDark) 0.09f else 0.08f),
                rotationDeg = -18f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 10.dp, top = 8.dp)
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Circular Progress Gauge + Title + Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mini Animated Circular Ring showing exact %
                    Box(
                        modifier = Modifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 5.dp.toPx()
                            val inset = stroke / 2f
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            drawArc(
                                color = accent.copy(alpha = 0.16f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accent,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        if (goal.isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "تکمیل‌شده",
                                tint = accent,
                                modifier = Modifier.size(26.dp)
                            )
                        } else {
                            Text(
                                text = PersianFormatters.formatPercent(analytics.progress, usePersianDigits),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (goal.isCompleted) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = accent.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "تکمیل شد",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        if (goal.description.isNotBlank()) {
                            Text(
                                text = goal.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = if (goal.isCompleted) "دمت گرم! این هدف رو با موفقیت زدی" else "تا سررسید: ${PersianFormatters.formatDigits(daysRemaining.toString(), usePersianDigits)} روز",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Glowing Gradient Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        accent,
                                        if (goal.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            )
                    )
                }

                // Saved vs Target vs Remaining Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("پس‌انداز فعلی", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            PersianFormatters.formatCurrency(goal.savedAmountToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                            style = MaterialTheme.typography.labelLarge,
                            color = pildarColors.income,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("باقی‌مانده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            PersianFormatters.formatCurrency(analytics.remainingToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("هدف کل", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            PersianFormatters.formatCurrency(goal.targetAmountToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Metadata chips strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = PersianCalendar.toJalali(goal.targetDateMillis).formatFull(usePersianDigits),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    analytics.estimatedCompletionDate?.let { est ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "برآورد تکمیل: ${est.formatMonthDay(usePersianDigits)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (goal.reminderEnabled && !goal.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "یادآور فعال",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // One-Tap Quick Deposit Pills (only for active goals)
                if (!goal.isCompleted) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickDepositOptions.forEach { (amount, label) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accent.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onQuickDeposit(amount) }
                            ) {
                                Text(
                                    text = if (usePersianDigits) label else "+${amount / 1000}k",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!goal.isCompleted) {
                        Button(
                            onClick = onAddCustomMoney,
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("add_money_goal_${goal.id}")
                        ) {
                            CatPawWithPencilIcon(size = 18.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("واریز مبلغ دلخواه", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onToggleComplete,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("بازگرداندن به فعال", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row {
                        if (!goal.isCompleted) {
                            IconButton(onClick = onToggleComplete) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "علامت‌گذاری تکمیل‌شده", tint = pildarColors.income)
                            }
                        }
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Rounded.Edit, contentDescription = "ویرایش هدف")
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف هدف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalEditorDialog(
    editingGoal: FinancialGoalEntity?,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, String, Long, Long, Long, String, Boolean, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(editingGoal?.title ?: "") }
    var targetText by remember { mutableStateOf(editingGoal?.targetAmountToman?.toString() ?: "") }
    var savedText by remember { mutableStateOf(editingGoal?.savedAmountToman?.toString() ?: "0") }
    var description by remember { mutableStateOf(editingGoal?.description ?: "") }
    var reminderEnabled by remember { mutableStateOf(editingGoal?.reminderEnabled ?: true) }
    var targetDate by remember {
        mutableStateOf(
            PersianCalendar.toJalali(editingGoal?.targetDateMillis ?: PersianCalendar.addDays(System.currentTimeMillis(), 60))
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingGoal != null) "ویرایش هدف مالی" else "افزودن هدف مالی جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان هدف") },
                    placeholder = { Text("مثلاً خرید لپ‌تاپ یا سفر شمال") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_title_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("مبلغ هدف (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_target_input")
                )
                OutlinedTextField(
                    value = savedText,
                    onValueChange = { savedText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                    label = { Text("مبلغ پس‌انداز فعلی (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تاریخ هدف: ${targetDate.formatFull(usePersianDigits)}")
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات (اختیاری)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("یادآور اعلان پیش از سررسید", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = PersianFormatters.parseTomanAmount(targetText) ?: 0L
                    val saved = PersianFormatters.parseTomanAmount(savedText) ?: 0L
                    if (title.isNotBlank() && target > 0L) {
                        onSave(
                            editingGoal?.id ?: 0L,
                            title,
                            target,
                            saved,
                            PersianCalendar.toEpochMillis(targetDate),
                            description,
                            reminderEnabled,
                            editingGoal?.isCompleted ?: false
                        )
                    }
                },
                modifier = Modifier.testTag("save_goal_confirm")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = targetDate,
            title = "انتخاب تاریخ هدف (شمسی)",
            usePersianDigits = usePersianDigits,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                targetDate = it
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun AddMoneyToGoalDialog(
    goal: FinancialGoalEntity,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن پس‌انداز به «${goal.title}»") },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = PersianFormatters.toEnglishDigits(it).filter { c -> c.isDigit() } },
                label = { Text("مبلغ واریزی (تومان)") },
                supportingText = {
                    val v = PersianFormatters.parseTomanAmount(amountText)
                    if (v != null && v > 0L) {
                        Text(PersianFormatters.formatCurrency(v, usePersianDigits = usePersianDigits))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                val amt = PersianFormatters.parseTomanAmount(amountText) ?: 0L
                if (amt > 0L) onConfirm(amt)
            }) {
                Text("افزودن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
