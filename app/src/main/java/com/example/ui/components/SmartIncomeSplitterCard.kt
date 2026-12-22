package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.PersianFormatters
import com.example.data.local.FinancialGoalEntity
import com.example.ui.theme.LocalPildarColors
import kotlin.math.roundToInt

private data class SplitPreset(
    val label: String,
    val needs: Int,
    val wants: Int,
    val savings: Int
)

private val SPLIT_PRESETS = listOf(
    SplitPreset("50/30/20 استاندارد", 50, 30, 20),
    SplitPreset("60/20/20 محتاطانه", 60, 20, 20),
    SplitPreset("70/10/20 ضروری", 70, 10, 20),
    SplitPreset("40/20/40 پس‌انداز قوی", 40, 20, 40)
)

/**
 * Interactive Smart Income Splitter card allowing users to automatically divide any income
 * into Needs, Wants, and Savings, apply the spending cap as their monthly budget,
 * or send the savings portion straight into an active Financial Goal.
 */
@Composable
fun SmartIncomeSplitterCard(
    monthlyIncomeToman: Long,
    goals: List<FinancialGoalEntity>,
    initialNeedsPct: Int,
    initialWantsPct: Int,
    initialSavingsPct: Int,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    onApplyBudget: (spendingLimitToman: Long, needsPct: Int, wantsPct: Int, savingsPct: Int) -> Unit,
    onAllocateSavingsToGoal: (goal: FinancialGoalEntity, savingsToman: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val pildarColors = LocalPildarColors.current
    val unitLabel = if (showRial) "ریال" else "تومان"

    var rawAmount by remember(monthlyIncomeToman, showRial) {
        mutableStateOf(
            if (monthlyIncomeToman > 0L) {
                (if (showRial) monthlyIncomeToman * 10L else monthlyIncomeToman).toString()
            } else ""
        )
    }
    var needsPct by remember(initialNeedsPct) { mutableIntStateOf(initialNeedsPct) }
    var wantsPct by remember(initialWantsPct) { mutableIntStateOf(initialWantsPct) }
    val savingsPct = (100 - needsPct - wantsPct).coerceIn(0, 100)

    var showSliders by remember { mutableStateOf(false) }
    var showGoalPicker by remember { mutableStateOf(false) }

    val parsedDisplay = remember(rawAmount) { PersianFormatters.parseTomanAmount(rawAmount) ?: 0L }
    val amountToman = if (showRial) parsedDisplay / 10L else parsedDisplay

    val needsToman = (amountToman * needsPct) / 100L
    val wantsToman = (amountToman * wantsPct) / 100L
    val savingsToman = (amountToman - needsToman - wantsToman).coerceAtLeast(0L)
    val spendingLimitToman = needsToman + wantsToman

    val needsColor = MaterialTheme.colorScheme.primary
    val wantsColor = MaterialTheme.colorScheme.tertiary
    val savingsColor = MaterialTheme.colorScheme.secondary

    val animNeedsWeight by animateFloatAsState(needsPct.coerceAtLeast(1).toFloat(), tween(320), label = "needsBar")
    val animWantsWeight by animateFloatAsState(wantsPct.coerceAtLeast(1).toFloat(), tween(320), label = "wantsBar")
    val animSavingsWeight by animateFloatAsState(savingsPct.coerceAtLeast(1).toFloat(), tween(320), label = "savingsBar")

    val activeGoals = remember(goals) { goals.filter { !it.isCompleted } }

    PildarCard(
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("smart_income_splitter_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SoftButterflyWatermark(
                size = 44.dp,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                rotationDeg = -18f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "تقسیم هوشمند درآمد",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تقسیم هوشمند درآمد",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "توزیع خودکار درآمد بین هزینه، تفریح و پس‌انداز",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (showSliders) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showSliders = !showSliders }
                            .testTag("splitter_customize_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "تنظیم درصدها",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "سفارشی",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Income Amount Input + Quick Fill Chip
                OutlinedTextField(
                    value = rawAmount,
                    onValueChange = { input ->
                        val digits = PersianFormatters.toEnglishDigits(input).filter { it.isDigit() }
                        if (digits.length <= 13) rawAmount = digits
                    },
                    label = { Text("مبلغ درآمد ($unitLabel)") },
                    placeholder = { Text(PersianFormatters.formatDigits("مثلاً 20000000", usePersianDigits)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        Text(
                            text = unitLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("splitter_amount_input")
                )

                // Rule presets row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (monthlyIncomeToman > 0L) {
                        FilterChip(
                            selected = amountToman == monthlyIncomeToman,
                            onClick = {
                                rawAmount = (if (showRial) monthlyIncomeToman * 10L else monthlyIncomeToman).toString()
                            },
                            label = { Text("درآمد این ماه", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    SPLIT_PRESETS.forEach { preset ->
                        val isSelected = needsPct == preset.needs && wantsPct == preset.wants && savingsPct == preset.savings
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                needsPct = preset.needs
                                wantsPct = preset.wants
                            },
                            label = {
                                Text(
                                    PersianFormatters.formatDigits(preset.label, usePersianDigits),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }

                // Expandable custom sliders
                AnimatedVisibility(
                    visible = showSliders,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "نیازهای ضروری: ${PersianFormatters.formatDigits("$needsPct%", usePersianDigits)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = needsColor,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = needsPct.toFloat(),
                            onValueChange = { raw ->
                                val nextNeeds = raw.roundToInt().coerceIn(0, 90)
                                needsPct = nextNeeds
                                if (needsPct + wantsPct > 100) {
                                    wantsPct = (100 - needsPct).coerceAtLeast(0)
                                }
                            },
                            valueRange = 0f..90f,
                            colors = SliderDefaults.colors(thumbColor = needsColor, activeTrackColor = needsColor)
                        )

                        Text(
                            text = "خواسته‌ها و تفریح: ${PersianFormatters.formatDigits("$wantsPct%", usePersianDigits)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = wantsColor,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = wantsPct.toFloat(),
                            onValueChange = { raw ->
                                wantsPct = raw.roundToInt().coerceIn(0, 100 - needsPct)
                            },
                            valueRange = 0f..(100 - needsPct).coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(thumbColor = wantsColor, activeTrackColor = wantsColor)
                        )
                        Text(
                            text = "پس‌انداز خودکار (باقیمانده): ${PersianFormatters.formatDigits("$savingsPct%", usePersianDigits)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = savingsColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Animated 3-segment proportional bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (needsPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(animNeedsWeight)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(needsColor)
                        )
                    }
                    if (wantsPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(animWantsWeight)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(wantsColor)
                        )
                    }
                    if (savingsPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(animSavingsWeight)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(savingsColor)
                        )
                    }
                }

                // 3 Breakdown Share Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SplitShareTile(
                        title = "نیاز ضروری",
                        percent = needsPct,
                        amountText = PersianFormatters.formatCompactCurrency(needsToman, showRial, usePersianDigits),
                        fullAmount = PersianFormatters.formatCurrency(needsToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits, includeUnit = false),
                        icon = Icons.Rounded.Home,
                        color = needsColor,
                        usePersianDigits = usePersianDigits,
                        modifier = Modifier.weight(1f)
                    )
                    SplitShareTile(
                        title = "تفریح و خرید",
                        percent = wantsPct,
                        amountText = PersianFormatters.formatCompactCurrency(wantsToman, showRial, usePersianDigits),
                        fullAmount = PersianFormatters.formatCurrency(wantsToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits, includeUnit = false),
                        icon = Icons.Rounded.Favorite,
                        color = wantsColor,
                        usePersianDigits = usePersianDigits,
                        modifier = Modifier.weight(1f)
                    )
                    SplitShareTile(
                        title = "پس‌انداز",
                        percent = savingsPct,
                        amountText = PersianFormatters.formatCompactCurrency(savingsToman, showRial, usePersianDigits),
                        fullAmount = PersianFormatters.formatCurrency(savingsToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits, includeUnit = false),
                        icon = Icons.Rounded.Savings,
                        color = savingsColor,
                        usePersianDigits = usePersianDigits,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Actions: Apply spending budget + Allocate savings to a goal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onApplyBudget(spendingLimitToman, needsPct, wantsPct, savingsPct) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("splitter_apply_budget_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ثبت سقف بودجه ماهانه",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (activeGoals.isNotEmpty() && savingsToman > 0L) {
                        OutlinedButton(
                            onClick = { showGoalPicker = !showGoalPicker },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, pildarColors.income.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("splitter_allocate_goal_button")
                        ) {
                            Text(
                                text = "واریز به هدف",
                                style = MaterialTheme.typography.labelSmall,
                                color = pildarColors.income,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showGoalPicker && activeGoals.isNotEmpty() && savingsToman > 0L,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "انتخاب هدف برای واریز ${
                                PersianFormatters.formatCurrency(savingsToman, showRial, hideAmount = hideBalances, usePersianDigits = usePersianDigits)
                            }:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        activeGoals.take(4).forEach { goal ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onAllocateSavingsToGoal(goal, savingsToman)
                                        showGoalPicker = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "واریز سهم پس‌انداز",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pildarColors.income,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitShareTile(
    title: String,
    percent: Int,
    amountText: String,
    fullAmount: String,
    icon: ImageVector,
    color: Color,
    usePersianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.11f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(14.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = PersianFormatters.formatDigits("$percent%", usePersianDigits),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = if (fullAmount.length <= 11) fullAmount else amountText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
