package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.PersianFormatters
import com.example.core.ProCalculatorEngine
import com.example.data.model.TransactionType
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.components.IridescentButterflyBadge
import com.example.ui.components.PildarCard
import com.example.ui.components.SoftButterflyWatermark
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.FeaturedCopperCardDark
import com.example.ui.theme.LocalPildarColors
import com.example.ui.theme.RoseAccentDark
import com.example.ui.theme.RoseBadgeBgDark
import com.example.ui.theme.TurquoiseBadgeBgDark
import com.example.viewmodel.PildarUiState
import kotlin.math.abs
import kotlin.math.roundToLong

private enum class CalcDomainMode { EXPENSE_FINANCE, STUDY_ACADEMIC }
private enum class FinanceSubTab { EXPENSE_CALC, FINANCIAL_TOOLS }
private enum class StudySubTab { SCIENTIFIC_CALC, UNIT_CONVERTER, STUDY_TOOLS }

private data class CalcHistoryEntry(
    val expression: String,
    val formattedResult: String,
    val numericValue: Double
)

@Composable
fun CalculatorScreen(
    state: PildarUiState,
    onBack: (() -> Unit)? = null,
    onCreateTransactionFromAmount: (TransactionType, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val pildarColors = LocalPildarColors.current
    val isDark = pildarColors.isDark
    val clipboard = LocalClipboardManager.current

    var domainMode by remember { mutableStateOf(CalcDomainMode.EXPENSE_FINANCE) }
    var financeSubTab by remember { mutableStateOf(FinanceSubTab.EXPENSE_CALC) }
    var studySubTab by remember { mutableStateOf(StudySubTab.SCIENTIFIC_CALC) }

    var expression by remember { mutableStateOf("") }
    var lastEvaluatedResult by remember { mutableStateOf<Double?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var useDegrees by remember { mutableStateOf(true) }
    var inverseSciKeys by remember { mutableStateOf(false) }
    var showMemoryBar by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var memoryValue by remember { mutableDoubleStateOf(0.0) }
    var hasMemory by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf(false) }
    var pendingUnitInput by remember { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<CalcHistoryEntry>() }

    val liveEvaluation = remember(expression, useDegrees) {
        if (expression.isBlank()) null
        else ProCalculatorEngine.evaluate(expression, useDegrees).getOrNull()
    }
    val effectiveNumericValue = liveEvaluation ?: lastEvaluatedResult

    val showingKeypad = (domainMode == CalcDomainMode.EXPENSE_FINANCE && financeSubTab == FinanceSubTab.EXPENSE_CALC) ||
        (domainMode == CalcDomainMode.STUDY_ACADEMIC && studySubTab == StudySubTab.SCIENTIFIC_CALC)
    val isStudyScientific = domainMode == CalcDomainMode.STUDY_ACADEMIC && studySubTab == StudySubTab.SCIENTIFIC_CALC

    fun appendToken(token: String) {
        errorMessage = null
        copiedNotice = false
        expression += token
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        ProCalculatorEngine.evaluate(expression, useDegrees).fold(
            onSuccess = { value ->
                val formatted = ProCalculatorEngine.formatResult(value, settings.usePersianDigits)
                history.add(0, CalcHistoryEntry(expression, formatted, value))
                if (history.size > 20) history.removeAt(history.lastIndex)
                lastEvaluatedResult = value
                expression = ProCalculatorEngine.formatResult(value, usePersianDigits = false).replace(",", "")
                errorMessage = null
            },
            onFailure = { err ->
                errorMessage = err.message ?: "عبارت ریاضی نامعتبر است"
            }
        )
    }

    fun clearAll() {
        expression = ""
        lastEvaluatedResult = null
        errorMessage = null
        copiedNotice = false
    }

    fun backspace() {
        errorMessage = null
        copiedNotice = false
        if (expression.isEmpty()) return
        val funcs = listOf("asin(", "acos(", "atan(", "sqrt(", "cbrt(", "sin(", "cos(", "tan(", "log(", "ln(", "abs(", "exp(")
        val matched = funcs.firstOrNull { expression.endsWith(it) }
        expression = if (matched != null) expression.dropLast(matched.length) else expression.dropLast(1)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (onBack != null) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("calculator_screen"),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // 1. Slim Single-Row Header (saves vertical space so entire calculator fits without scrolling)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("calculator_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                }
                IridescentButterflyBadge(size = 36.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (domainMode == CalcDomainMode.STUDY_ACADEMIC) "ماشین‌حساب درسی و علمی" else "ماشین‌حساب هزینه و مالی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showingKeypad) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isStudyScientific) {
                        HeaderBadgeButton(
                            label = if (useDegrees) "DEG" else "RAD",
                            active = useDegrees,
                            onClick = { useDegrees = !useDegrees },
                            modifier = Modifier.testTag("calc_deg_rad_toggle")
                        )
                    }
                    HeaderBadgeButton(
                        label = "M",
                        active = showMemoryBar || hasMemory,
                        onClick = { showMemoryBar = !showMemoryBar },
                        modifier = Modifier.testTag("calc_memory_toggle")
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (showHistory) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showHistory = !showHistory }
                            .testTag("calc_history_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "تاریخچه محاسبات",
                                tint = if (showHistory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Subtle Hedi Bank sunset horizon rim echoing the unified page header style (zero scroll impact)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.7f else 0.85f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                            Color.Transparent
                        )
                    )
                )
        )

        // 2. Compact Primary Domain Switcher: ثبت هزینه و مالی vs درسی و تبدیل واحد
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DomainSegmentButton(
                    label = "ثبت هزینه و مالی",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    selected = domainMode == CalcDomainMode.EXPENSE_FINANCE,
                    onClick = { domainMode = CalcDomainMode.EXPENSE_FINANCE },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_mode_expense")
                )
                DomainSegmentButton(
                    label = "درسی و تبدیل واحد",
                    icon = Icons.Rounded.School,
                    selected = domainMode == CalcDomainMode.STUDY_ACADEMIC,
                    onClick = { domainMode = CalcDomainMode.STUDY_ACADEMIC },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_mode_study")
                )
            }
        }

        // 3. Compact Sub-Tab Pills (slim 32dp height so keypad + display always fit on one screen)
        if (domainMode == CalcDomainMode.EXPENSE_FINANCE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSubTabPill(
                    label = "ماشین‌حساب هزینه",
                    icon = Icons.Rounded.Calculate,
                    selected = financeSubTab == FinanceSubTab.EXPENSE_CALC,
                    onClick = { financeSubTab = FinanceSubTab.EXPENSE_CALC },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_sub_expense")
                )
                CompactSubTabPill(
                    label = "وام، تخفیف، سود و دُنگ",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    selected = financeSubTab == FinanceSubTab.FINANCIAL_TOOLS,
                    onClick = { financeSubTab = FinanceSubTab.FINANCIAL_TOOLS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_tab_financial")
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSubTabPill(
                    label = "علمی",
                    icon = Icons.Rounded.Functions,
                    selected = studySubTab == StudySubTab.SCIENTIFIC_CALC,
                    onClick = { studySubTab = StudySubTab.SCIENTIFIC_CALC },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("calc_tab_scientific")
                )
                CompactSubTabPill(
                    label = "تبدیل واحد",
                    icon = Icons.Rounded.Straighten,
                    selected = studySubTab == StudySubTab.UNIT_CONVERTER,
                    onClick = { studySubTab = StudySubTab.UNIT_CONVERTER },
                    modifier = Modifier
                        .weight(1.05f)
                        .testTag("calc_tab_unit_converter")
                )
                CompactSubTabPill(
                    label = "معدل و معادله",
                    icon = Icons.Rounded.School,
                    selected = studySubTab == StudySubTab.STUDY_TOOLS,
                    onClick = { studySubTab = StudySubTab.STUDY_TOOLS },
                    modifier = Modifier
                        .weight(1.05f)
                        .testTag("calc_tab_study_tools")
                )
            }
        }

        // 4. Main Content Area
        when {
            domainMode == CalcDomainMode.EXPENSE_FINANCE && financeSubTab == FinanceSubTab.FINANCIAL_TOOLS -> {
                FinancialCalculatorToolsPanel(
                    showRial = settings.showRialInsteadOfToman,
                    usePersianDigits = settings.usePersianDigits,
                    onCreateTransactionFromAmount = onCreateTransactionFromAmount,
                    modifier = Modifier.weight(1f)
                )
            }

            domainMode == CalcDomainMode.STUDY_ACADEMIC && studySubTab == StudySubTab.UNIT_CONVERTER -> {
                StudyUnitConverterPanel(
                    usePersianDigits = settings.usePersianDigits,
                    initialInputValue = pendingUnitInput,
                    onConsumeInitialInput = { pendingUnitInput = null },
                    onSendValueToCalculator = { value ->
                        val plain = ProCalculatorEngine.formatResult(value, usePersianDigits = false).replace(",", "")
                        expression = plain
                        lastEvaluatedResult = value
                        studySubTab = StudySubTab.SCIENTIFIC_CALC
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            domainMode == CalcDomainMode.STUDY_ACADEMIC && studySubTab == StudySubTab.STUDY_TOOLS -> {
                StudyExtraToolsPanel(
                    usePersianDigits = settings.usePersianDigits,
                    onSendValueToCalculator = { value ->
                        val plain = ProCalculatorEngine.formatResult(value, usePersianDigits = false).replace(",", "")
                        expression = plain
                        lastEvaluatedResult = value
                        studySubTab = StudySubTab.SCIENTIFIC_CALC
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                // Zero-Scroll Full-Screen Fitted Keypad Layout (Display + Compact 2-Row Scientific + 5-Row Keypad)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    // Collapsible History Drawer (only shown when toggled)
                    AnimatedVisibility(
                        visible = showHistory,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        PildarCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("تاریخچه محاسبات اخیر", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    if (history.isNotEmpty()) {
                                        IconButton(onClick = { history.clear() }, modifier = Modifier.size(26.dp)) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "پاک کردن تاریخچه", modifier = Modifier.size(17.dp))
                                        }
                                    }
                                }
                                if (history.isEmpty()) {
                                    Text(
                                        text = "هنوز محاسبه‌ای ذخیره نشده است.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    history.take(3).forEach { entry ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                .clickable {
                                                    expression = ProCalculatorEngine.formatResult(entry.numericValue, false).replace(",", "")
                                                    lastEvaluatedResult = entry.numericValue
                                                    showHistory = false
                                                }
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (settings.usePersianDigits) PersianFormatters.toPersianDigits(entry.expression) else entry.expression,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "= ${entry.formattedResult}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Always-Visible Compact Luminous Display Card with Warm Gradient & Floating Butterflies
                    val displayBrush = if (isDark) {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2B1A15), Color(0xFF1F161D), Color(0xFF1A1311))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFAF5), Color(0xFFFFF1E6), Color(0xFFFAF0F4))
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(displayBrush)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Subtle Butterfly & Paw Watermarks (just like Home hero aesthetics)
                            SoftButterflyWatermark(
                                size = 46.dp,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.13f else 0.10f),
                                rotationDeg = -18f,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 10.dp, top = 6.dp)
                            )
                            SoftButterflyWatermark(
                                size = 26.dp,
                                tint = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.12f else 0.09f),
                                rotationDeg = 22f,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 52.dp, top = 2.dp)
                            )
                            BlendedCatPawVectorIcon(
                                size = 15.dp,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                rotationDeg = 14f,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 86.dp, top = 8.dp)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (hasMemory) {
                                        Text(
                                            text = "M = ${ProCalculatorEngine.formatResult(memoryValue, settings.usePersianDigits)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            text = if (copiedNotice) "نتیجه کپی شد ✓" else "نتیجه لحظه‌ای",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (copiedNotice) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        text = if (isStudyScientific) "علمی (${if (useDegrees) "درجه" else "رادیان"})" else "تومان",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                            // Math expression & preview rendered strictly LTR
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    val displayedExpr = if (expression.isEmpty()) "0"
                                    else if (settings.usePersianDigits) PersianFormatters.toPersianDigits(expression)
                                    else expression

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text(
                                            text = displayedExpr,
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            modifier = Modifier.testTag("calc_expression_text")
                                        )
                                    }

                                    val previewText = when {
                                        errorMessage != null -> errorMessage!!
                                        effectiveNumericValue != null -> ProCalculatorEngine.formatResult(effectiveNumericValue, settings.usePersianDigits)
                                        else -> if (settings.usePersianDigits) "۰" else "0"
                                    }

                                    Text(
                                        text = previewText,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = if (errorMessage != null) 14.sp else 27.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("calc_result_text")
                                    )
                                }
                            }

                            val positiveToman = effectiveNumericValue
                                ?.takeIf { !it.isNaN() && !it.isInfinite() && abs(it) >= 1.0 }
                                ?.let { abs(it).roundToLong() }

                            if (!isStudyScientific) {
                                // Expense Mode: 1-tap Expense & Income pills + Toman/Rial/VAT strip
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PrimaryCalcActionPill(
                                        label = "ثبت هزینه",
                                        icon = Icons.Rounded.ArrowUpward,
                                        containerColor = if (isDark) FeaturedCopperCardDark else MaterialTheme.colorScheme.primaryContainer,
                                        borderColor = if (isDark) FeaturedCopperBorderDark else MaterialTheme.colorScheme.primary,
                                        contentColor = if (isDark) Color(0xFFFFD8BE) else MaterialTheme.colorScheme.primary,
                                        enabled = positiveToman != null,
                                        onClick = { positiveToman?.let { onCreateTransactionFromAmount(TransactionType.EXPENSE, it) } },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("calc_send_expense")
                                    )
                                    PrimaryCalcActionPill(
                                        label = "ثبت درآمد",
                                        icon = Icons.Rounded.ArrowDownward,
                                        containerColor = if (isDark) TurquoiseBadgeBgDark else MaterialTheme.colorScheme.secondaryContainer,
                                        borderColor = pildarColors.income.copy(alpha = 0.55f),
                                        contentColor = pildarColors.income,
                                        enabled = positiveToman != null,
                                        onClick = { positiveToman?.let { onCreateTransactionFromAmount(TransactionType.INCOME, it) } },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("calc_send_income")
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CalcQuickChip(
                                        label = PersianFormatters.formatDigits("×10 ریال", settings.usePersianDigits),
                                        icon = Icons.Rounded.SwapHoriz,
                                        accent = MaterialTheme.colorScheme.tertiary,
                                        enabled = effectiveNumericValue != null && effectiveNumericValue != 0.0,
                                        onClick = {
                                            effectiveNumericValue?.let { v ->
                                                val converted = v * 10.0
                                                lastEvaluatedResult = converted
                                                expression = ProCalculatorEngine.formatResult(converted, false).replace(",", "")
                                            }
                                        }
                                    )
                                    CalcQuickChip(
                                        label = PersianFormatters.formatDigits("÷10 تومان", settings.usePersianDigits),
                                        icon = Icons.Rounded.SwapHoriz,
                                        accent = MaterialTheme.colorScheme.secondary,
                                        enabled = effectiveNumericValue != null && effectiveNumericValue != 0.0,
                                        onClick = {
                                            effectiveNumericValue?.let { v ->
                                                val converted = v / 10.0
                                                lastEvaluatedResult = converted
                                                expression = ProCalculatorEngine.formatResult(converted, false).replace(",", "")
                                            }
                                        }
                                    )
                                    CalcQuickChip(
                                        label = PersianFormatters.formatDigits("+10% مالیات", settings.usePersianDigits),
                                        icon = Icons.Rounded.Functions,
                                        accent = MaterialTheme.colorScheme.primary,
                                        enabled = effectiveNumericValue != null && effectiveNumericValue != 0.0,
                                        onClick = {
                                            effectiveNumericValue?.let { v ->
                                                val taxed = v * 1.10
                                                lastEvaluatedResult = taxed
                                                expression = ProCalculatorEngine.formatResult(taxed, false).replace(",", "")
                                            }
                                        }
                                    )
                                    CalcQuickChip(
                                        label = "کپی",
                                        icon = Icons.Rounded.ContentCopy,
                                        accent = MaterialTheme.colorScheme.onSurfaceVariant,
                                        enabled = effectiveNumericValue != null,
                                        onClick = {
                                            effectiveNumericValue?.let { v ->
                                                val txt = ProCalculatorEngine.formatResult(v, settings.usePersianDigits)
                                                clipboard.setText(AnnotatedString(txt))
                                                copiedNotice = true
                                            }
                                        }
                                    )
                                }
                            } else {
                                // Study Scientific Mode: Single compact action row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CalcQuickChip(
                                        label = "تبدیل واحد این عدد",
                                        icon = Icons.Rounded.Straighten,
                                        accent = MaterialTheme.colorScheme.primary,
                                        enabled = effectiveNumericValue != null,
                                        onClick = {
                                            effectiveNumericValue?.let { v ->
                                                pendingUnitInput = ProCalculatorEngine.formatResult(v, false).replace(",", "")
                                                studySubTab = StudySubTab.UNIT_CONVERTER
                                            }
                                        },
                                        modifier = Modifier.testTag("calc_send_to_unit_converter")
                                    )
                                    CalcQuickChip(
                                        label = "کپی",
                                        icon = Icons.Rounded.ContentCopy,
                                        accent = MaterialTheme.colorScheme.secondary,
                                        enabled = effectiveNumericValue != null,
                                        onClick = {
                                            effectiveNumericValue?.let { v ->
                                                val txt = ProCalculatorEngine.formatResult(v, settings.usePersianDigits)
                                                clipboard.setText(AnnotatedString(txt))
                                                copiedNotice = true
                                            }
                                        }
                                    )
                                    CalcQuickChip(
                                        label = "ثبت هزینه",
                                        icon = Icons.Rounded.ArrowUpward,
                                        accent = pildarColors.expense,
                                        enabled = positiveToman != null,
                                        onClick = {
                                            positiveToman?.let { onCreateTransactionFromAmount(TransactionType.EXPENSE, it) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                    // Collapsible Memory Row (LTR so M+/M- never mirror; opened via header "M" chip)
                    AnimatedVisibility(
                        visible = showMemoryBar,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                val memAction: (String) -> Unit = { op ->
                                    val cur = effectiveNumericValue ?: 0.0
                                    when (op) {
                                        "MC" -> {
                                            memoryValue = 0.0
                                            hasMemory = false
                                        }
                                        "MR" -> if (hasMemory) appendToken(ProCalculatorEngine.formatResult(memoryValue, false).replace(",", ""))
                                        "M+" -> {
                                            memoryValue += cur
                                            hasMemory = true
                                        }
                                        "M-" -> {
                                            memoryValue -= cur
                                            hasMemory = true
                                        }
                                        "MS" -> {
                                            memoryValue = cur
                                            hasMemory = true
                                        }
                                    }
                                }
                                listOf("MC", "MR", "M+", "M-", "MS").forEach { key ->
                                    SmallToolKey(
                                        label = key,
                                        onClick = { memAction(key) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Compact 2-Row × 6-Column Scientific Panel (LTR so sin/cos/tan/()/1/x/n! render accurately & fit without scrolling!)
                    if (isStudyScientific) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    SmallToolKey(
                                        label = "2nd",
                                        highlighted = inverseSciKeys,
                                        onClick = { inverseSciKeys = !inverseSciKeys },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("calc_2nd_toggle")
                                    )
                                    if (!inverseSciKeys) {
                                        SmallToolKey("sin", { appendToken("sin(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("cos", { appendToken("cos(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("tan", { appendToken("tan(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("log", { appendToken("log(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("ln", { appendToken("ln(") }, modifier = Modifier.weight(1f))
                                    } else {
                                        SmallToolKey("sin⁻¹", { appendToken("asin(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("cos⁻¹", { appendToken("acos(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("tan⁻¹", { appendToken("atan(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("10ˣ", { appendToken("10^") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("eˣ", { appendToken("exp(") }, modifier = Modifier.weight(1f))
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (!inverseSciKeys) {
                                        SmallToolKey("(", { appendToken("(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey(")", { appendToken(")") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("√", { appendToken("√(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("x²", { appendToken("^2") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("xʸ", { appendToken("^") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("π", { appendToken("π") }, modifier = Modifier.weight(1f))
                                    } else {
                                        SmallToolKey("∛", { appendToken("∛(") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("x³", { appendToken("^3") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("n!", { appendToken("!") }, modifier = Modifier.weight(1f))
                                        SmallToolKey("1/x", {
                                            if (expression.isNotBlank()) expression = "1/($expression)"
                                        }, modifier = Modifier.weight(1f))
                                        SmallToolKey("±", {
                                            if (expression.startsWith("-")) expression = expression.drop(1)
                                            else if (expression.isNotEmpty()) expression = "-($expression)"
                                        }, modifier = Modifier.weight(1f))
                                        SmallToolKey("e", { appendToken("e") }, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Main 4-Column × 5-Row Flexible Tactile Keypad — automatically fills remaining screen height with ZERO scroll!
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        val digitBg = MaterialTheme.colorScheme.surface
                        val digitBorder = MaterialTheme.colorScheme.outlineVariant
                        val opBg = if (isDark) TurquoiseBadgeBgDark else MaterialTheme.colorScheme.secondaryContainer
                        val opText = MaterialTheme.colorScheme.secondary
                        val clearBg = if (isDark) RoseBadgeBgDark else MaterialTheme.colorScheme.errorContainer
                        val clearText = if (isDark) RoseAccentDark else MaterialTheme.colorScheme.error
                        val eqBg = if (isDark) FeaturedCopperCardDark else MaterialTheme.colorScheme.primary
                        val eqBorder = if (isDark) FeaturedCopperBorderDark else MaterialTheme.colorScheme.primary
                        val eqText = if (isDark) Color(0xFFFFD8BE) else MaterialTheme.colorScheme.onPrimary

                        fun d(s: String): String = if (settings.usePersianDigits) PersianFormatters.toPersianDigits(s) else s

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                CalcKeyButton("AC", clearBg, clearText, clearText.copy(alpha = 0.35f), { clearAll() }, Modifier.weight(1f).fillMaxHeight().testTag("calc_key_ac"))
                                CalcIconKeyButton(Icons.AutoMirrored.Rounded.Backspace, "پاک کردن", clearBg, clearText, clearText.copy(alpha = 0.35f), { backspace() }, Modifier.weight(1f).fillMaxHeight().testTag("calc_key_backspace"))
                                CalcKeyButton("%", opBg, opText, opText.copy(alpha = 0.35f), { appendToken("%") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton("÷", opBg, opText, opText.copy(alpha = 0.35f), { appendToken("÷") }, Modifier.weight(1f).fillMaxHeight())
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                CalcKeyButton(d("7"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("7") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(d("8"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("8") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(d("9"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("9") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton("×", opBg, opText, opText.copy(alpha = 0.35f), { appendToken("×") }, Modifier.weight(1f).fillMaxHeight())
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                CalcKeyButton(d("4"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("4") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(d("5"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("5") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(d("6"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("6") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton("−", opBg, opText, opText.copy(alpha = 0.35f), { appendToken("-") }, Modifier.weight(1f).fillMaxHeight())
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                CalcKeyButton(d("1"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("1") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(d("2"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("2") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(d("3"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("3") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton("+", opBg, opText, opText.copy(alpha = 0.35f), { appendToken("+") }, Modifier.weight(1f).fillMaxHeight())
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                if (isStudyScientific) {
                                    CalcKeyButton(
                                        label = "Ans",
                                        containerColor = digitBg,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        borderColor = digitBorder,
                                        onClick = {
                                            lastEvaluatedResult?.let {
                                                appendToken(ProCalculatorEngine.formatResult(it, false).replace(",", ""))
                                            }
                                        },
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    )
                                } else {
                                    CalcKeyButton(d("000"), digitBg, MaterialTheme.colorScheme.primary, digitBorder, { appendToken("000") }, Modifier.weight(1f).fillMaxHeight())
                                }
                                CalcKeyButton(d("0"), digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken("0") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(".", digitBg, MaterialTheme.colorScheme.onSurface, digitBorder, { appendToken(".") }, Modifier.weight(1f).fillMaxHeight())
                                CalcKeyButton(
                                    label = "=",
                                    containerColor = eqBg,
                                    contentColor = eqText,
                                    borderColor = eqBorder,
                                    onClick = { evaluateNow() },
                                    showButterflyAccent = true,
                                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("calc_key_equals")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderBadgeButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DomainSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalPildarColors.current.isDark
    val selectedBrush = if (isDark) {
        Brush.horizontalGradient(listOf(Color(0xFF6A331C), Color(0xFF47253C)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFFFDFC7), Color(0xFFF6D9E8)))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(selectedBrush)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.58f), RoundedCornerShape(13.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    if (isDark) Color(0xFFFFD8BE) else MaterialTheme.colorScheme.primary
                } else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    if (isDark) Color(0xFFFFE6D4) else MaterialTheme.colorScheme.primary
                } else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactSubTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrimaryCalcActionPill(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alpha = if (enabled) 1f else 0.4f
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor.copy(alpha = alpha),
        border = BorderStroke(1.dp, borderColor.copy(alpha = alpha)),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor.copy(alpha = alpha),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor.copy(alpha = alpha)
            )
        }
    }
}

@Composable
private fun SmallToolKey(
    label: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val baseColor = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    val keyBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (highlighted) 0.14f else 0.06f),
            Color.Transparent
        )
    )
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = baseColor,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .height(35.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(keyBrush),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (label.length >= 4) 11.sp else 12.sp),
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalcKeyButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showButterflyAccent: Boolean = false
) {
    val isDark = LocalPildarColors.current.isDark
    val glossyBrush = if (showButterflyAccent) {
        Brush.linearGradient(
            if (isDark) listOf(Color(0xFF8A4121), Color(0xFF632B19), Color(0xFF4A2030))
            else listOf(Color(0xFFE0743E), Color(0xFFC45B2A))
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.08f else 0.45f),
                Color.Transparent
            )
        )
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (showButterflyAccent) Color.Transparent else containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glossyBrush),
            contentAlignment = Alignment.Center
        ) {
            if (showButterflyAccent) {
                SoftButterflyWatermark(
                    size = 22.dp,
                    tint = Color.White.copy(alpha = 0.16f),
                    rotationDeg = -18f,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp, top = 4.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = if (label.length >= 3) 15.sp else 20.sp),
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun CalcIconKeyButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalPildarColors.current.isDark
    val glossyBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.08f else 0.4f),
            Color.Transparent
        )
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glossyBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun CalcQuickChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alpha = if (enabled) 1f else 0.4f
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.12f * alpha),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f * alpha)),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent.copy(alpha = alpha),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent.copy(alpha = alpha)
            )
        }
    }
}
