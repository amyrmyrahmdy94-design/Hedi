package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CashflowDonutOverview
import com.example.core.CashflowMetricType
import com.example.core.PersianFormatters
import kotlin.math.atan2
import kotlin.math.min

/**
 * Interactive 6-segment Cashflow Donut Chart showing:
 * 1) Received Income, 2) Spent Money, 3) Saved Money,
 * 4) Allocated Expense Budget, 5) Remaining Money, 6) Cash on Hand
 * with a side-by-side color-coded legend and quick editors for cash & budget.
 */
@Composable
fun CashflowDonutChartCard(
    overview: CashflowDonutOverview,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    subtitle: String = "نمای حلقه‌ای کامل وضعیت پول، پس‌انداز، بودجه و نقدینگی",
    onEditCashOnHand: () -> Unit,
    onEditBudgetAllocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val segments = overview.segments
    val defaultSelected = remember(segments) {
        segments.indexOfFirst { it.amountToman > 0L }.takeIf { it >= 0 } ?: 0
    }
    var selectedIndex by remember(segments) { mutableIntStateOf(defaultSelected) }
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(overview) { animStarted = true }

    val sweepScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 720),
        label = "cashflowDonutSweep"
    )

    val selectedSeg = segments.getOrNull(selectedIndex) ?: segments.first()
    val surfaceColor = MaterialTheme.colorScheme.surface
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    PildarCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cashflow_donut_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DonutLarge,
                            contentDescription = "نمودار دایره‌ای دخل‌وخرج",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "نمودار دایره‌ای دخل‌وخرج",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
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

            // Main Row: Donut Ring + Side-by-Side 6-Item Color Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Donut Ring
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .pointerInput(segments, overview.hasAnyValue) {
                            detectTapGestures { tapOffset ->
                                if (!overview.hasAnyValue) return@detectTapGestures
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = tapOffset.x - cx
                                val dy = tapOffset.y - cy
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                if (angle < 0f) angle += 360f
                                var cumulative = 0f
                                segments.forEachIndexed { idx, seg ->
                                    if (seg.amountToman > 0L) {
                                        val sweep = seg.share * 360f
                                        if (angle in cumulative..(cumulative + sweep)) {
                                            selectedIndex = idx
                                            return@detectTapGestures
                                        }
                                        cumulative += sweep
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(146.dp)) {
                        val baseStroke = 20.dp.toPx()
                        val diameter = min(size.width, size.height) - baseStroke - 6.dp.toPx()
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)

                        // Subtle base ring track
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = baseStroke, cap = StrokeCap.Butt)
                        )

                        if (overview.hasAnyValue) {
                            var startAngle = -90f
                            segments.forEachIndexed { idx, seg ->
                                if (seg.amountToman > 0L) {
                                    val rawSweep = seg.share * 360f * sweepScale
                                    val sweep = rawSweep.coerceAtLeast(3f)
                                    val isSel = idx == selectedIndex
                                    val segColor = Color(seg.type.colorHex)
                                    drawArc(
                                        color = segColor,
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 2.4f).coerceAtLeast(1.2f),
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(
                                            width = if (isSel) baseStroke + 5.dp.toPx() else baseStroke,
                                            cap = StrokeCap.Butt
                                        )
                                    )
                                    startAngle += sweep
                                }
                            }
                        } else {
                            // Subtle 6-color preview ring when empty so the 6 buckets are visually clear
                            var startAngle = -90f
                            val equalSweep = (360f / segments.size) * sweepScale
                            segments.forEachIndexed { idx, seg ->
                                val isSel = idx == selectedIndex
                                drawArc(
                                    color = Color(seg.type.colorHex).copy(alpha = if (isSel) 0.55f else 0.25f),
                                    startAngle = startAngle,
                                    sweepAngle = (equalSweep - 4f).coerceAtLeast(2f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(
                                        width = if (isSel) baseStroke + 2.dp.toPx() else baseStroke - 2.dp.toPx(),
                                        cap = StrokeCap.Butt
                                    )
                                )
                                startAngle += equalSweep
                            }
                        }

                        drawCircle(
                            color = surfaceColor,
                            radius = (diameter - baseStroke) / 2f
                        )
                    }

                    // Center readout for active segment
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = selectedSeg.type.shortLabelFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (overview.hasAnyValue) {
                                PersianFormatters.formatPercent(selectedSeg.share, usePersianDigits)
                            } else {
                                PersianFormatters.formatPercent(0f, usePersianDigits)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = PersianFormatters.formatCompactCurrency(
                                selectedSeg.amountToman,
                                showRial = showRial,
                                usePersianDigits = usePersianDigits
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Side-by-side 6-color interactive legend
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    segments.forEachIndexed { idx, seg ->
                        val isSel = idx == selectedIndex
                        val segColor = Color(seg.type.colorHex)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSel) segColor.copy(alpha = 0.14f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (isSel) 1.dp else 0.dp,
                                    color = if (isSel) segColor.copy(alpha = 0.45f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedIndex = idx }
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                .testTag("cashflow_legend_${seg.type.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(segColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = seg.type.titleFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = PersianFormatters.formatCurrency(
                                        seg.amountToman,
                                        showRial = showRial,
                                        hideAmount = hideBalances,
                                        usePersianDigits = usePersianDigits
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Highlighted detail pill for currently tapped slice
            val activeColor = Color(selectedSeg.type.colorHex)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = activeColor.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, activeColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = selectedSeg.type.titleFa,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = PersianFormatters.formatCurrency(
                            selectedSeg.amountToman,
                            showRial = showRial,
                            hideAmount = hideBalances,
                            usePersianDigits = usePersianDigits
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Quick interactive buttons for updating Cash on Hand & Allocated Expense Budget
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditCashOnHand,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_cash_on_hand_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color(CashflowMetricType.CASH.colorHex),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "ویرایش پول نقد",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onEditBudgetAllocation,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_allocated_budget_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = Color(CashflowMetricType.ALLOCATED_EXPENSE.colorHex),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "تنظیم بودجه هزینه",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun EditCashOnHandDialog(
    currentCashToman: Long,
    usePersianDigits: Boolean,
    showRial: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var cashInput by remember(currentCashToman) {
        mutableStateOf(if (currentCashToman > 0L) currentCashToman.toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = Color(CashflowMetricType.CASH.colorHex)
            )
        },
        title = {
            Text(
                text = "تنظیم مقدار پول نقد فعلی",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "مبلغ کل پول نقدی که الان در کیف پول یا همراه خود دارید را به تومان وارد کنید. تراکنش‌های نقدی آینده به‌طور خودکار روی این عدد اعمال می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = cashInput,
                    onValueChange = { raw ->
                        cashInput = PersianFormatters.toEnglishDigits(raw).filter { it.isDigit() }
                    },
                    label = { Text("مقدار پول نقد (تومان)") },
                    placeholder = { Text("مثلاً 2500000") },
                    supportingText = {
                        val parsed = PersianFormatters.parseTomanAmount(cashInput) ?: 0L
                        Text(
                            text = PersianFormatters.formatCurrency(
                                parsed,
                                showRial = showRial,
                                usePersianDigits = usePersianDigits
                            ),
                            color = Color(CashflowMetricType.CASH.colorHex)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cash_on_hand_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = PersianFormatters.parseTomanAmount(cashInput) ?: 0L
                    onSave(value.coerceAtLeast(0L))
                },
                modifier = Modifier.testTag("save_cash_on_hand_confirm")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}
