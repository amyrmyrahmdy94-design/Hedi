package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.FinancialCalculator
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import com.example.ui.components.BeautifulButterflyIcon
import com.example.ui.components.BlendedCatPawBadge
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.components.BudgetProgressItem
import com.example.ui.components.CashflowDonutChartCard
import com.example.ui.components.CatEarsPairDecoration
import com.example.ui.components.CatPawWithPencilIcon
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.CuteFishSilhouetteIcon
import com.example.ui.components.CutePlayfulKittenArt
import com.example.ui.components.CuteSleepingKittenArt
import com.example.ui.components.EditCashOnHandDialog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.FunnyMessageBanner
import com.example.ui.components.HediSectionHeader
import com.example.ui.components.IridescentButterflyBadge
import com.example.ui.components.PildarCard
import com.example.ui.components.SoftButterflyWatermark
import com.example.ui.components.rememberSampledImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import com.example.ui.theme.AmberBadgeBgDark
import com.example.ui.theme.AmberBadgeBgLight
import com.example.ui.theme.CatSearchCopperEarBorder
import com.example.ui.theme.CatSearchCopperEarFill
import com.example.ui.theme.CatSearchEarBorder
import com.example.ui.theme.CatSearchEarFill
import com.example.ui.theme.CatSearchGradientEnd
import com.example.ui.theme.CatSearchGradientMid
import com.example.ui.theme.CatSearchGradientStart
import com.example.ui.theme.CatSearchOrangeBadge
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.FeaturedCopperBorderLight
import com.example.ui.theme.FeaturedCopperCardDark
import com.example.ui.theme.FeaturedCopperCardLight
import com.example.ui.theme.RoseBadgeBgLight
import com.example.ui.theme.FeaturedCopperCardDarkEnd
import com.example.ui.components.obsidianBevelledRimBrush
import com.example.ui.components.obsidianGlassOverlay
import com.example.ui.theme.LocalPildarColors
import com.example.ui.theme.ObsidianBentoArrowBg
import com.example.ui.theme.ObsidianBentoArrowBorder
import com.example.ui.theme.ObsidianBentoIconBg
import com.example.ui.theme.ObsidianFilterChipBg
import com.example.ui.theme.ObsidianFrostedSilver
import com.example.ui.theme.ObsidianHeaderPillBg
import com.example.ui.theme.ObsidianHeroCtaBorder
import com.example.ui.theme.ObsidianHeroCtaText
import com.example.ui.theme.ObsidianIceBlue
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.ObsidianSlate
import com.example.ui.theme.RoseAccentDark
import com.example.ui.theme.RoseBadgeBgDark
import com.example.ui.theme.TurquoiseBadgeBgDark
import com.example.viewmodel.PildarUiState

@Composable
fun HomeScreen(
    state: PildarUiState,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onQuickAddGoal: () -> Unit,
    onOpenPriceExplorer: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenStudyHub: () -> Unit,
    onOpenJalaliCalendar: () -> Unit,
    onOpenJournal: () -> Unit = {},
    onSetUserDisplayName: (String) -> Unit = {},
    onTransactionClick: (TransactionEntity) -> Unit,
    onUpdateCashOnHand: (Long) -> Unit,
    onTogglePrivacy: () -> Unit,
    onTriggerFunnyMessage: () -> Unit,
    onDismissFunnyMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val pildarColors = LocalPildarColors.current
    val isDark = pildarColors.isDark
    val isObsidian = pildarColors.isObsidianGlass
    val todayShort = remember(settings.usePersianDigits) {
        PersianCalendar.today().formatShort(settings.usePersianDigits)
    }
    var selectedOverviewTab by remember { mutableIntStateOf(2) } // 0=روزانه, 1=هفتگی, 2=ماهانه
    var showCashDialog by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(settings.userDisplayName) { mutableStateOf(settings.userDisplayName) }

    val (greetingHeadline, dailyWarmLine) = remember(settings.userDisplayName) {
        val cal = java.util.Calendar.getInstance()
        val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
        val dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR)
        val timeGreeting = when (hour) {
            in 5..11 -> "صبح بخیر"
            in 12..15 -> "ظهر بخیر"
            in 16..20 -> "عصر بخیر"
            else -> "شب بخیر"
        }
        val cleanName = settings.userDisplayName.trim()
        val headline = if (cleanName.isNotEmpty()) "$timeGreeting، $cleanName" else "$timeGreeting!"
        val messages = listOf(
            "امروز هم قدم‌های کوچک اما قشنگ برداریم",
            "یادت باشه آرامشت از هر خرج و دخلی مهم‌تره",
            "یه نفس عمیق بکش، همه‌چی تحت کنترله",
            "هر روزِ خوب با یه برنامه‌ریزی مهربون شروع می‌شه",
            "مواظب خودت و حالِ دلت باش امروز",
            "یه لبخند کوچیک بهترین سرمایهٔ امروزه",
            "اگه امروز سخت بود، حق داری کمی استراحت کنی"
        )
        headline to messages[dayOfYear % messages.size]
    }

    val affordableCount = remember(state.products, state.overallSummary.currentBalance, settings.selectedCity) {
        state.products.count { product ->
            val minAdj = FinancialCalculator.adjustPriceForCity(
                product.minPriceToman, settings.selectedCity, product.isUserCustom
            )
            state.overallSummary.currentBalance >= minAdj
        }
    }
    val activeTasksCount = remember(state.tasks) { state.tasks.count { !it.task.isCompleted } }
    val journalCount = state.journalEntries.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // 1. Reference Top Brand Header with Blended Cat Paw + "Hedi Bank" + Dual Circular Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        BlendedCatPawBadge(
                            size = 46.dp,
                            showCatEars = true,
                            modifier = Modifier.testTag("hedi_cat_paw_logo")
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hedi Bank",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "مدیریت هوشمند پول و یادداشت‌ها",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val headerBtnShape = if (isObsidian) CircleShape else RoundedCornerShape(14.dp)
                        val headerBtnBg = when {
                            isObsidian -> ObsidianHeaderPillBg
                            isDark -> MaterialTheme.colorScheme.surface
                            else -> Color(0xFFFFF4EA)
                        }
                        val headerBtnBorder = if (isObsidian) {
                            obsidianBevelledRimBrush(ObsidianIceBlue)
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                                )
                            )
                        }

                        // Header sparkle action button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(headerBtnShape)
                                .background(headerBtnBg)
                                .border(1.1.dp, headerBtnBorder, headerBtnShape)
                                .clickable { onTriggerFunnyMessage() }
                                .testTag("sparkle_funny_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "پیام هوشمند Hedi Bank",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            if (!isObsidian) {
                                BlendedCatPawVectorIcon(
                                    size = 10.dp,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                )
                            }
                        }

                        // Header privacy toggle button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(headerBtnShape)
                                .background(if (isObsidian) ObsidianHeaderPillBg else if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFFFF7F0))
                                .border(
                                    1.1.dp,
                                    if (isObsidian) obsidianBevelledRimBrush(ObsidianIceBlue)
                                    else Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.7f else 0.85f),
                                            MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.5f else 0.7f)
                                        )
                                    ),
                                    headerBtnShape
                                )
                                .clickable { onTogglePrivacy() }
                                .testTag("toggle_privacy_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (settings.hideBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (settings.hideBalances) "نمایش مبالغ" else "مخفی کردن مبالغ",
                                tint = if (isObsidian) ObsidianFrostedSilver else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            if (!isObsidian) {
                                BlendedCatPawVectorIcon(
                                    size = 10.dp,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.4f else 0.48f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }
                }

                // Personalized warm greeting row + Persian Date Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                nameDraft = settings.userDisplayName
                                showNameDialog = true
                            }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                            .testTag("home_greeting_banner")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = greetingHeadline,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "تغییر نام نمایشی",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = dailyWarmLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isObsidian) ObsidianHeaderPillBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isObsidian) obsidianBevelledRimBrush(ObsidianIceBlue)
                            else Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
                                )
                            )
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onOpenJalaliCalendar() }
                            .testTag("open_calendar_date_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "تاریخ شمسی امروز",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = todayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("persian_today_date")
                            )
                        }
                    }
                }
            }
        }

        // 2. Search & Quick-Entry Bar (Obsidian Glass 28dp pill vs Cat-Ear Sunset Bar)
        item {
            if (isObsidian) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .obsidianGlassOverlay(cornerRadius = 28.dp, accentColor = ObsidianIceBlue, showInnerWave = false)
                        .border(1.dp, obsidianBevelledRimBrush(ObsidianIceBlue), RoundedCornerShape(28.dp))
                        .clickable { onOpenTransactions() }
                ) {
                    // Glossy vertical sheen strip along the top of the search capsule
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x28FFFFFF), Color.Transparent)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xAA101B29))
                                .border(1.2.dp, ObsidianIceBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "جستجو",
                                tint = ObsidianFrostedSilver,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(11.dp))
                        Text(
                            text = "جستجوی تراکنش، بودجه یا دسته‌بندی...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianHeaderPillBg,
                            border = BorderStroke(1.dp, obsidianBevelledRimBrush(ObsidianIceBlue)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onQuickAddTransaction(TransactionType.EXPENSE) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "ثبت سریع",
                                    tint = ObsidianIceBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "ثبت سریع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianFrostedSilver,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CatEarsPairDecoration(
                        earFillColor = CatSearchEarFill,
                        innerEarColor = Color(0xFF3E2650),
                        borderColor = CatSearchEarBorder,
                        width = 48.dp,
                        height = 14.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp)
                    )
                    CatEarsPairDecoration(
                        earFillColor = CatSearchCopperEarFill,
                        innerEarColor = Color(0xFF632B10),
                        borderColor = CatSearchCopperEarBorder,
                        width = 48.dp,
                        height = 14.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 16.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 11.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(CatSearchGradientStart, CatSearchGradientMid, CatSearchGradientEnd)
                                )
                            )
                            .border(
                                width = 1.2.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(CatSearchCopperEarBorder.copy(alpha = 0.78f), CatSearchEarBorder.copy(alpha = 0.75f))
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onOpenTransactions() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(CatSearchOrangeBadge),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "جستجو",
                                    tint = Color(0xFF1F0C04),
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "جستجوی تراکنش، بودجه یا دسته‌بندی...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFF6EBE2),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0x667C3715),
                                border = BorderStroke(1.dp, Color(0xBBE28D57)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onQuickAddTransaction(TransactionType.EXPENSE) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "ثبت سریع",
                                        tint = Color(0xFFFFDFC7),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "ثبت سریع",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFF4EC),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Tidy Compact Quick Action Pills (5 core everyday actions)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DotActionPill(
                    label = "ثبت درآمد",
                    dotColor = if (isObsidian) ObsidianIceBlue else Color(0xFFEF8150),
                    featured = true,
                    onClick = { onQuickAddTransaction(TransactionType.INCOME) },
                    modifier = Modifier.testTag("quick_add_income")
                )
                DotActionPill(
                    label = "ثبت هزینه",
                    dotColor = if (isObsidian) Color(0xFFFB7185) else Color(0xFFE58454),
                    onClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                    modifier = Modifier.testTag("quick_add_expense")
                )
                DotActionPill(
                    label = "انتقال",
                    dotColor = if (isObsidian) Color(0xFF60A5FA) else Color(0xFFE58454),
                    onClick = { onQuickAddTransaction(TransactionType.TRANSFER) },
                    modifier = Modifier.testTag("quick_add_transfer")
                )
                DotActionPill(
                    label = "هدف مالی",
                    dotColor = if (isObsidian) Color(0xFFF5C451) else Color(0xFFE58454),
                    onClick = onQuickAddGoal,
                    modifier = Modifier.testTag("quick_add_goal")
                )
                DotActionPill(
                    label = "تقسیم درآمد",
                    dotColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenAnalytics,
                    modifier = Modifier.testTag("quick_open_splitter")
                )
            }
        }

        // 4. Sculptural Arch Hero Balance Card (matching reference main showcase banner)
        item {
            HediHeroBalanceCard(
                state = state,
                onAddTransaction = { onQuickAddTransaction(TransactionType.EXPENSE) },
                modifier = Modifier.testTag("main_balance_card")
            )
        }

        // Funny Message Banner (when triggered)
        if (!state.funnyMessage.isNullOrBlank()) {
            item {
                FunnyMessageBanner(
                    message = state.funnyMessage,
                    onDismiss = onDismissFunnyMessage
                )
            }
        }

        // Due recurring reminder pill
        if (state.dueRecurringCount > 0) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTransactions() },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "یادآور دوره‌ای",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${PersianFormatters.formatDigits(state.dueRecurringCount.toString(), settings.usePersianDigits)} تراکنش دوره‌ای سررسید شده؛ برای ثبت کلیک کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 5. Cat-Themed 2x2 Bento Feature Grid (Copper Cat-Ear Notes Card + Sleeping/Playful Kitten & Fish Accents)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Featured Bento Card — Notes & Tasks
                    Box(modifier = Modifier.weight(1f)) {
                        if (!isObsidian) {
                            CatEarsPairDecoration(
                                earFillColor = if (isDark) FeaturedCopperCardDark else FeaturedCopperCardLight,
                                innerEarColor = if (isDark) Color(0xFF3E190B) else Color(0xFFE7A078),
                                borderColor = if (isDark) FeaturedCopperBorderDark else FeaturedCopperBorderLight,
                                width = 40.dp,
                                height = 12.dp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 12.dp)
                            )
                            CatEarsPairDecoration(
                                earFillColor = if (isDark) FeaturedCopperCardDark else FeaturedCopperCardLight,
                                innerEarColor = if (isDark) Color(0xFF3E190B) else Color(0xFFE7A078),
                                borderColor = if (isDark) FeaturedCopperBorderDark else FeaturedCopperBorderLight,
                                width = 40.dp,
                                height = 12.dp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 12.dp)
                            )
                        }
                        BentoCustomCard(
                            title = "یادداشت‌ها و کارها",
                            subtitle = if (activeTasksCount > 0) {
                                "${PersianFormatters.formatDigits(activeTasksCount.toString(), settings.usePersianDigits)} مورد فعال با چک‌لیست"
                            } else {
                                "موضوع دلخواه و چک‌لیست"
                            },
                            containerColor = if (isObsidian) Color.Transparent else if (isDark) FeaturedCopperCardDark else FeaturedCopperCardLight,
                            borderColor = if (isObsidian) ObsidianIceBlue else if (isDark) FeaturedCopperBorderDark else FeaturedCopperBorderLight,
                            badgeBgColor = if (isObsidian) ObsidianBentoIconBg else if (isDark) Color(0xFF77371D) else Color(0xFF6B3117),
                            onClick = onOpenTasks,
                            iconContent = {
                                BeautifulButterflyIcon(size = 28.dp)
                            },
                            cornerDecoration = {
                                if (!isObsidian) {
                                    BlendedCatPawVectorIcon(
                                        size = 22.dp,
                                        tint = if (isDark) Color(0x66FFDCC2) else Color(0x55B54D22),
                                        rotationDeg = -18f,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    )
                                    SoftButterflyWatermark(
                                        size = 20.dp,
                                        tint = if (isDark) Color(0x45FFE2C8) else Color(0x40B54D22),
                                        rotationDeg = 18f,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp)
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (isObsidian) 0.dp else 10.dp)
                                .testTag("open_tasks_card")
                        )
                    }

                    // Top-End Card — Price Explorer with Cute Sleeping Kitten corner art
                    BentoIconCard(
                        title = "با پولم چی بخرم؟",
                        subtitle = if (affordableCount > 0) {
                            "+${PersianFormatters.formatDigits(affordableCount.toString(), settings.usePersianDigits)} کالای قابل خرید"
                        } else {
                            "کاوشگر قیمت و سبد خرید"
                        },
                        icon = Icons.Rounded.ShoppingBag,
                        iconTint = if (isDark) Color(0xFFE58454) else MaterialTheme.colorScheme.primary,
                        badgeBgColor = if (isDark) Color(0xFF342219) else MaterialTheme.colorScheme.primaryContainer,
                        onClick = onOpenPriceExplorer,
                        cornerDecoration = {
                            BlendedCatPawVectorIcon(
                                size = 14.dp,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.26f),
                                rotationDeg = 16f,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            )
                            CuteSleepingKittenArt(
                                width = 54.dp,
                                height = 30.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 6.dp, bottom = 2.dp)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 10.dp)
                            .testTag("open_price_explorer_card")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Bottom-Start Card — Financial Goals with Cat Paw Holding a Pencil Emblem!
                    BentoCustomCard(
                        title = "اهداف مالی",
                        subtitle = "${PersianFormatters.formatDigits(state.goals.size.toString(), settings.usePersianDigits)} هدف پس‌انداز",
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        badgeBgColor = if (isDark) AmberBadgeBgDark else AmberBadgeBgLight,
                        onClick = onQuickAddGoal,
                        iconContent = {
                            CatPawWithPencilIcon(size = 30.dp)
                        },
                        cornerDecoration = {
                            BlendedCatPawVectorIcon(
                                size = 15.dp,
                                tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.26f),
                                rotationDeg = -14f,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // Bottom-End Card — Analytics & Expenses with Fish Silhouette & Peeking Kitten
                    BentoIconCard(
                        title = "آمار و هزینه‌ها",
                        subtitle = "${PersianFormatters.formatDigits(state.budgetStatuses.size.toString(), settings.usePersianDigits)} بودجه و نمودار زنده",
                        icon = Icons.Rounded.BarChart,
                        iconTint = if (isDark) Color(0xFFE58454) else MaterialTheme.colorScheme.error,
                        badgeBgColor = if (isDark) RoseBadgeBgDark else RoseBadgeBgLight,
                        onClick = onOpenAnalytics,
                        cornerDecoration = {
                            CuteFishSilhouetteIcon(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f),
                                size = 24.dp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            )
                            CutePlayfulKittenArt(
                                width = 44.dp,
                                height = 32.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 6.dp, bottom = 2.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Professional Calculator Feature Strip Card with Iridescent Butterfly Badge
                PildarCard(
                    onClick = onOpenCalculator,
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_calculator_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        SoftButterflyWatermark(
                            size = 34.dp,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            rotationDeg = -22f,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 86.dp, top = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IridescentButterflyBadge(size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ماشین‌حساب درسی و ثبت هزینه",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "علمی، تبدیل واحد درسی، معدل، ثبت هزینه و ابزار مالی",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "باز کردن",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact Dual Shortcut Strip: Pomodoro/Weekly Study Schedule + Jalali Calendar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    PildarCard(
                        onClick = onOpenStudyHub,
                        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.42f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_study_hub_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "پومودورو و برنامه درسی",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "پومودورو و درس",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "تایمر و برنامه هفتگی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    PildarCard(
                        onClick = onOpenJalaliCalendar,
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_jalali_calendar_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "تقویم شمسی",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تقویم شمسی",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "تراکنش و یادآورها",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Daily Journal & Optional Voice Notes Shortcut Card
                PildarCard(
                    onClick = onOpenJournal,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_journal_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isObsidian) ObsidianBentoIconBg
                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    )
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.48f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = "خاطرات روزانه",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "خاطرات روزانه و یادداشت صوتی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (journalCount > 0) {
                                        "${PersianFormatters.formatDigits(journalCount.toString(), settings.usePersianDigits)} خاطره ثبت‌شده • با ضبط صدا"
                                    } else {
                                        "ثبت حس‌وحال روزانه با متن و صدای اختیاری"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isObsidian) ObsidianBentoArrowBg else MaterialTheme.colorScheme.primaryContainer)
                                .border(
                                    1.dp,
                                    if (isObsidian) ObsidianBentoArrowBorder else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (isObsidian) ObsidianFrostedSilver else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5.5. Interactive 6-Segment Cashflow Donut Chart (درآمد، خرج‌شده، پس‌انداز، بودجه هزینه، باقی‌مانده، پول نقد)
        item {
            CashflowDonutChartCard(
                overview = state.cashflowDonut,
                showRial = settings.showRialInsteadOfToman,
                usePersianDigits = settings.usePersianDigits,
                hideBalances = settings.hideBalances,
                onEditCashOnHand = { showCashDialog = true },
                onEditBudgetAllocation = onOpenAnalytics
            )
        }

        // 6. Financial Overview (Daily / Weekly / Monthly)
        item {
            HediSectionHeader(
                title = "خلاصه مالی دوره",
                icon = Icons.Rounded.AccountBalanceWallet,
                actionLabel = "آمار کامل",
                onActionClick = onOpenAnalytics
            )
            Spacer(modifier = Modifier.height(10.dp))
            PildarCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("امروز", "این هفته", "این ماه").forEachIndexed { idx, lbl ->
                            FilterChip(
                                selected = selectedOverviewTab == idx,
                                onClick = { selectedOverviewTab = idx },
                                label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val activeSummary = when (selectedOverviewTab) {
                        0 -> state.dailySummary
                        1 -> state.weeklySummary
                        else -> state.monthlySummary
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatBox(
                            title = "درآمد",
                            amountText = PersianFormatters.formatCurrency(
                                activeSummary.totalIncome,
                                showRial = settings.showRialInsteadOfToman,
                                hideAmount = settings.hideBalances,
                                usePersianDigits = settings.usePersianDigits
                            ),
                            accentColor = pildarColors.income,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatBox(
                            title = "هزینه",
                            amountText = PersianFormatters.formatCurrency(
                                activeSummary.totalExpense,
                                showRial = settings.showRialInsteadOfToman,
                                hideAmount = settings.hideBalances,
                                usePersianDigits = settings.usePersianDigits
                            ),
                            accentColor = pildarColors.expense,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("خالص تغییر دوره", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = PersianFormatters.formatCurrency(
                                activeSummary.netChange,
                                showRial = settings.showRialInsteadOfToman,
                                showSign = true,
                                hideAmount = settings.hideBalances,
                                usePersianDigits = settings.usePersianDigits
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeSummary.netChange >= 0L) pildarColors.income else pildarColors.expense
                        )
                    }
                }
            }
        }

        // 7. Budget Section
        item {
            HediSectionHeader(
                title = "وضعیت بودجه ماهانه",
                icon = Icons.Rounded.PieChart,
                actionLabel = "مدیریت بودجه",
                onActionClick = onOpenAnalytics
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (state.budgetStatuses.isEmpty()) {
                PildarCard(onClick = onOpenAnalytics, modifier = Modifier.fillMaxWidth()) {
                    EmptyStateBox(
                        title = "هنوز بودجه‌ای تنظیم نکرده‌اید",
                        subtitle = "برای دریافت هشدار هوشمند قبل از عبور از سقف هزینه، بودجه ماهانه یا دسته‌بندی تعیین کنید.",
                        actionLabel = "تنظیم بودجه",
                        onActionClick = onOpenAnalytics
                    )
                }
            } else {
                PildarCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.budgetStatuses.take(3).forEach { status ->
                            BudgetProgressItem(
                                status = status,
                                showRial = settings.showRialInsteadOfToman,
                                usePersianDigits = settings.usePersianDigits,
                                hideBalances = settings.hideBalances,
                                onClick = onOpenAnalytics
                            )
                        }
                    }
                }
            }
        }

        // Spending Category Overview
        if (state.monthlyCategoryBreakdown.isNotEmpty()) {
            item {
                HediSectionHeader(
                    title = "بیشترین هزینه‌های این ماه",
                    icon = Icons.Rounded.BarChart,
                    actionLabel = "نمودار کامل",
                    onActionClick = onOpenAnalytics
                )
                Spacer(modifier = Modifier.height(10.dp))
                PildarCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.monthlyCategoryBreakdown.take(4).forEach { item ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CategoryIconBadge(category = item.category, sizeDp = 32)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.category.titleFa,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = "${PersianFormatters.formatCurrency(item.amountToman, settings.showRialInsteadOfToman, hideAmount = settings.hideBalances, usePersianDigits = settings.usePersianDigits)} (${PersianFormatters.formatPercent(item.percentage, settings.usePersianDigits)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { item.percentage.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = item.category.color,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Recent Transactions
        item {
            HediSectionHeader(
                title = "تراکنش‌های اخیر",
                icon = Icons.Rounded.ReceiptLong,
                actionLabel = "مشاهده همه",
                onActionClick = onOpenTransactions
            )
        }

        if (state.transactions.isEmpty()) {
            item {
                PildarCard(modifier = Modifier.fillMaxWidth()) {
                    EmptyStateBox(
                        title = "دفتر حساب Hedi Bank آماده ثبت است",
                        subtitle = "اولین درآمد یا هزینه خود را ثبت کنید تا موجودی، نمودارها و گزارش‌ها به‌صورت خودکار محاسبه شوند.",
                        actionLabel = "ثبت اولین تراکنش",
                        onActionClick = { onQuickAddTransaction(TransactionType.INCOME) }
                    )
                }
            }
        } else {
            items(state.transactions.take(6), key = { it.id }) { tx ->
                TransactionRowCard(
                    tx = tx,
                    showRial = settings.showRialInsteadOfToman,
                    usePersianDigits = settings.usePersianDigits,
                    hideBalances = settings.hideBalances,
                    onClick = { onTransactionClick(tx) }
                )
            }
        }
    }

    if (showCashDialog) {
        EditCashOnHandDialog(
            currentCashToman = state.cashflowDonut.cashOnHandToman,
            usePersianDigits = settings.usePersianDigits,
            showRial = settings.showRialInsteadOfToman,
            onDismiss = { showCashDialog = false },
            onSave = { newCash ->
                onUpdateCashOnHand(newCash)
                showCashDialog = false
            }
        )
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("نام نمایشی شما") },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("نام دلخواه برای سلام در صفحه خانه") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSetUserDisplayName(nameDraft.trim())
                    showNameDialog = false
                }) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun DotActionPill(
    label: String,
    dotColor: Color,
    onClick: () -> Unit,
    featured: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pildarColors = LocalPildarColors.current
    val isDark = pildarColors.isDark
    val isObsidian = pildarColors.isObsidianGlass
    val chipShape = RoundedCornerShape(if (isObsidian) 20.dp else 999.dp)
    val bgColor = when {
        isObsidian -> ObsidianFilterChipBg
        featured -> if (isDark) Color(0xFF632B15) else MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderBrush = when {
        isObsidian -> obsidianBevelledRimBrush(if (featured) ObsidianIceBlue else dotColor)
        featured -> Brush.linearGradient(
            listOf(
                if (isDark) Color(0xFFD67844) else MaterialTheme.colorScheme.primary,
                if (isDark) Color(0xFFD67844) else MaterialTheme.colorScheme.primary
            )
        )
        else -> Brush.linearGradient(
            listOf(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.outlineVariant)
        )
    }

    Surface(
        shape = chipShape,
        color = bgColor,
        border = BorderStroke(if (featured && !isObsidian) 1.3.dp else 1.dp, borderBrush),
        modifier = modifier
            .clip(chipShape)
            .clickable(onClick = onClick)
    ) {
        Box {
            if (featured && !isObsidian) {
                BlendedCatPawVectorIcon(
                    size = 9.dp,
                    tint = Color(0x55FFD6B8),
                    rotationDeg = -20f,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp, top = 3.dp)
                )
            }
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (featured) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isObsidian -> ObsidianInk
                        featured -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

@Composable
private fun HediHeroBalanceCard(
    state: PildarUiState,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val summary = state.overallSummary

    val heroBitmap = rememberSampledImageBitmap(
        resId = R.drawable.img_hedi_kitten_hero_1797159686635,
        targetPx = 720
    )
    val horizontalScrim = remember {
        Brush.horizontalGradient(
            0.0f to Color(0x04160F0B),
            0.40f to Color(0x16160F0B),
            0.66f to Color(0x78160F0B),
            1.0f to Color(0xC2140D09)
        )
    }
    val verticalScrim = remember {
        Brush.verticalGradient(
            0.0f to Color(0x14160F0B),
            0.68f to Color.Transparent,
            1.0f to Color(0x6E120A06)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF231610))
            .border(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f), RoundedCornerShape(26.dp))
    ) {
        // Adorable Fluffy Tabby Kitten + Iridescent Butterfly + Ornate Persian Arches Artwork
        if (heroBitmap != null) {
            Image(
                bitmap = heroBitmap,
                contentDescription = "گربه و پروانه کارت موجودی Hedi Bank",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        // Refined directional scrim: leaves the kitten & butterfly on the visual left bright and vivid,
        // while gently deepening the espresso right side behind Persian numbers for crisp contrast.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(horizontalScrim)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(verticalScrim)
        )

        // Subtle paw-print corner stamp matching mockup
        BlendedCatPawVectorIcon(
            size = 18.dp,
            tint = Color(0x45FFDDC2),
            rotationDeg = -18f,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Top Start (Visual Right in RTL): ویژه Hedi Bank warm copper pill + tiny paw
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFE5854D)
                ) {
                    Text(
                        text = "ویژه Hedi Bank",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1E0D04),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }

                // Sleek warm-dark translucent "موجودی کل" pill matching mockup
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xB8281B14),
                    border = BorderStroke(1.dp, Color(0x5CCFA382))
                ) {
                    Text(
                        text = "موجودی کل",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF6E6D8),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
            }

            // Bold Luminous Balance Amount with subtle shadow for effortless legibility
            Text(
                text = PersianFormatters.formatCurrency(
                    summary.currentBalance,
                    showRial = settings.showRialInsteadOfToman,
                    hideAmount = settings.hideBalances,
                    usePersianDigits = settings.usePersianDigits
                ),
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(
                        color = Color(0xD9120804),
                        offset = Offset(0f, 3f),
                        blurRadius = 10f
                    )
                ),
                color = Color(0xFFFFFBF6),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("total_balance_text")
            )

            // Frosted Glassmorphic Income & Expense Cards (matching mockup side-by-side glass panels)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroFlowPill(
                    label = "کل درآمد",
                    value = PersianFormatters.formatCurrency(
                        summary.totalIncome,
                        showRial = settings.showRialInsteadOfToman,
                        hideAmount = settings.hideBalances,
                        usePersianDigits = settings.usePersianDigits
                    ),
                    icon = Icons.Rounded.ArrowDownward,
                    iconBg = Color(0xFF285E45),
                    accent = Color(0xFF7CE8B4),
                    modifier = Modifier.weight(1f)
                )
                HeroFlowPill(
                    label = "کل هزینه‌ها",
                    value = PersianFormatters.formatCurrency(
                        summary.totalExpense,
                        showRial = settings.showRialInsteadOfToman,
                        hideAmount = settings.hideBalances,
                        usePersianDigits = settings.usePersianDigits
                    ),
                    icon = Icons.Rounded.ArrowUpward,
                    iconBg = Color(0xFF7D4023),
                    accent = Color(0xFFFFBA8F),
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom Row: Net amount on Start (Right) + Warm Copper CTA pill on End (Left)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "خالص: ${
                        PersianFormatters.formatCurrency(
                            summary.netChange,
                            showRial = settings.showRialInsteadOfToman,
                            showSign = summary.netChange != 0L,
                            hideAmount = settings.hideBalances,
                            usePersianDigits = settings.usePersianDigits,
                            includeUnit = true
                        )
                    }",
                    style = MaterialTheme.typography.labelMedium.copy(
                        shadow = Shadow(color = Color(0xCC120804), offset = Offset(0f, 2f), blurRadius = 6f)
                    ),
                    color = Color(0xFFF6EBE0),
                    fontWeight = FontWeight.SemiBold
                )

                val isObsidian = LocalPildarColors.current.isObsidianGlass
                Surface(
                    shape = RoundedCornerShape(if (isObsidian) 20.dp else 999.dp),
                    color = if (isObsidian) ObsidianFrostedSilver else Color(0xFFE68B50),
                    border = if (isObsidian) BorderStroke(1.dp, ObsidianHeroCtaBorder) else null,
                    shadowElevation = if (isObsidian) 0.dp else 4.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(if (isObsidian) 20.dp else 999.dp))
                        .clickable(onClick = onAddTransaction)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ثبت تراکنش",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isObsidian) ObsidianHeroCtaText else Color(0xFF1F0E05),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = if (isObsidian) ObsidianHeroCtaText else Color(0xFF1F0E05),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoCustomCard(
    title: String,
    subtitle: String,
    containerColor: Color,
    borderColor: Color,
    badgeBgColor: Color,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit,
    cornerDecoration: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isObsidian = LocalPildarColors.current.isObsidianGlass
    val resolvedBadgeBg = if (isObsidian) ObsidianBentoIconBg else badgeBgColor
    val resolvedBadgeRim = if (isObsidian) ObsidianIceBlue.copy(alpha = 0.55f) else borderColor.copy(alpha = 0.45f)

    PildarCard(
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
        modifier = modifier.height(112.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            cornerDecoration()
            if (isObsidian) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(ObsidianBentoArrowBg)
                        .border(1.dp, ObsidianBentoArrowBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ObsidianFrostedSilver,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(11.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(resolvedBadgeBg)
                        .border(1.dp, resolvedBadgeRim, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent()
                }
                Column(modifier = Modifier.padding(end = if (isObsidian) 26.dp else 0.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(1.dp))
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
}

@Composable
private fun BentoIconCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    badgeBgColor: Color,
    onClick: () -> Unit,
    cornerDecoration: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    BentoCustomCard(
        title = title,
        subtitle = subtitle,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        badgeBgColor = badgeBgColor,
        onClick = onClick,
        iconContent = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        },
        cornerDecoration = cornerDecoration,
        modifier = modifier
    )
}

@Composable
private fun HeroFlowPill(
    label: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x82241812))
            .border(1.dp, Color(0x45F5DEC8), RoundedCornerShape(16.dp))
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCC9B6))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFFBF6),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SummaryStatBox(
    title: String,
    amountText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accentColor.copy(alpha = 0.10f))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amountText,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TransactionRowCard(
    tx: TransactionEntity,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = TransactionCategory.fromKey(tx.categoryKey)
    val type = TransactionType.fromName(tx.type)
    val pildarColors = LocalPildarColors.current
    val amountColor = when (type) {
        TransactionType.INCOME -> pildarColors.income
        TransactionType.EXPENSE -> pildarColors.expense
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.primary
    }
    val signedAmount = when (type) {
        TransactionType.INCOME -> tx.amountToman
        TransactionType.EXPENSE -> -tx.amountToman
        TransactionType.TRANSFER -> tx.amountToman
    }
    val dateLabel = remember(tx.timestampMillis, usePersianDigits) {
        PersianCalendar.toJalali(tx.timestampMillis).formatMonthDay(usePersianDigits)
    }

    PildarCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${tx.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIconBadge(category = category, sizeDp = 44)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(category.titleFa)
                        append(" • ")
                        append(dateLabel)
                        if (tx.timeText.isNotBlank()) {
                            append(" ")
                            append(if (usePersianDigits) PersianFormatters.toPersianDigits(tx.timeText) else tx.timeText)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = PersianFormatters.formatCurrency(
                    signedAmount,
                    showRial = showRial,
                    showSign = type != TransactionType.TRANSFER,
                    hideAmount = hideBalances,
                    usePersianDigits = usePersianDigits
                ),
                style = MaterialTheme.typography.titleSmall,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
