package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CategoryBreakdownItem
import com.example.core.PersianFormatters
import com.example.core.TimeSeriesPoint
import com.example.ui.theme.LocalPildarColors
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun InteractiveExpensePieChart(
    items: List<CategoryBreakdownItem>,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        EmptyStateBox(
            title = "هنوز هزینه‌ای در این بازه ثبت نشده",
            subtitle = "پس از ثبت اولین هزینه، نمودار دایره‌ای دسته‌بندی‌ها به‌صورت خودکار رسم می‌شود."
        )
        return
    }

    var selectedIndex by remember(items) { mutableIntStateOf(0) }
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(items) { animStarted = true }
    val sweepScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "pieSweep"
    )

    val totalAmount = remember(items) { items.sumOf { it.amountToman } }
    val selectedItem = items.getOrNull(selectedIndex) ?: items.first()
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("expense_pie_chart"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(216.dp)
                .pointerInput(items) {
                    detectTapGestures { tapOffset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = tapOffset.x - cx
                        val dy = tapOffset.y - cy
                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                        if (angle < 0f) angle += 360f
                        var cumulative = 0f
                        items.forEachIndexed { idx, item ->
                            val sweep = item.percentage * 360f
                            if (angle in cumulative..(cumulative + sweep)) {
                                selectedIndex = idx
                                return@detectTapGestures
                            }
                            cumulative += sweep
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(204.dp)) {
                val strokeWidth = 30.dp.toPx()
                val diameter = min(size.width, size.height) - strokeWidth
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)

                var startAngle = -90f
                items.forEachIndexed { idx, item ->
                    val sweep = (item.percentage * 360f * sweepScale).coerceAtLeast(1.5f)
                    val isSelected = idx == selectedIndex
                    drawArc(
                        color = item.category.color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSelected) strokeWidth + 6.dp.toPx() else strokeWidth,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += sweep
                }

                // Clean center disc
                drawCircle(
                    color = surfaceColor,
                    radius = (diameter - strokeWidth) / 2f
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    text = selectedItem.category.titleFa,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = PersianFormatters.formatPercent(selectedItem.percentage, usePersianDigits),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = PersianFormatters.formatCurrency(
                        selectedItem.amountToman,
                        showRial = showRial,
                        hideAmount = hideBalances,
                        usePersianDigits = usePersianDigits
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "مجموع هزینه‌ها: ${
                PersianFormatters.formatCurrency(
                    totalAmount,
                    showRial = showRial,
                    hideAmount = hideBalances,
                    usePersianDigits = usePersianDigits
                )
            }",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Detailed interactive legend with BOTH percentage and exact Toman amount
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { idx, item ->
                val isSelected = idx == selectedIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) item.category.color.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) item.category.color.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedIndex = idx }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(item.category.color)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.category.titleFa,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = PersianFormatters.formatPercent(item.percentage, usePersianDigits),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = PersianFormatters.formatCurrency(
                            item.amountToman,
                            showRial = showRial,
                            hideAmount = hideBalances,
                            usePersianDigits = usePersianDigits
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveFinanceLineChart(
    points: List<TimeSeriesPoint>,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        EmptyStateBox(
            title = "داده‌ای برای نمودار خطی وجود ندارد",
            subtitle = "با ثبت تراکنش‌ها، روند درآمد، هزینه و مانده حساب در طول زمان نمایش داده می‌شود."
        )
        return
    }

    val pildarColors = LocalPildarColors.current
    val incomeColor = pildarColors.income
    val expenseColor = pildarColors.expense
    val balanceColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    var showIncome by remember { mutableStateOf(true) }
    var showExpense by remember { mutableStateOf(true) }
    var showBalance by remember { mutableStateOf(true) }
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex) }

    val activeValues = buildList {
        points.forEach { p ->
            if (showIncome) add(p.incomeToman)
            if (showExpense) add(p.expenseToman)
            if (showBalance) add(p.balanceToman)
        }
    }
    val minVal = min(0L, activeValues.minOrNull() ?: 0L)
    val maxVal = max(100_000L, activeValues.maxOrNull() ?: 100_000L)
    val rangeVal = max(1L, maxVal - minVal)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("finance_line_chart")
    ) {
        // Legend toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = showIncome,
                onClick = { showIncome = !showIncome },
                label = { Text("درآمد", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(incomeColor))
                }
            )
            FilterChip(
                selected = showExpense,
                onClick = { showExpense = !showExpense },
                label = { Text("هزینه", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(expenseColor))
                }
            )
            FilterChip(
                selected = showBalance,
                onClick = { showBalance = !showBalance },
                label = { Text("موجودی", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(balanceColor))
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Selected point inspection readout
        val selectedPoint = points.getOrNull(selectedIdx) ?: points.last()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text("دوره: ${selectedPoint.label}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(
                    "مانده: ${
                        PersianFormatters.formatCurrency(
                            selectedPoint.balanceToman,
                            showRial = showRial,
                            hideAmount = hideBalances,
                            usePersianDigits = usePersianDigits
                        )
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = balanceColor
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "درآمد: ${
                        PersianFormatters.formatCompactCurrency(selectedPoint.incomeToman, showRial, usePersianDigits)
                    }",
                    style = MaterialTheme.typography.labelSmall,
                    color = incomeColor
                )
                Text(
                    "هزینه: ${
                        PersianFormatters.formatCompactCurrency(selectedPoint.expenseToman, showRial, usePersianDigits)
                    }",
                    style = MaterialTheme.typography.labelSmall,
                    color = expenseColor
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Canvas Line Chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.size > 1) {
                            val padX = 16.dp.toPx()
                            val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                            val frac = ((offset.x - padX) / usableW).coerceIn(0f, 1f)
                            selectedIdx = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                        }
                    }
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                val padX = 16.dp.toPx()
                val padTop = 14.dp.toPx()
                val padBottom = 14.dp.toPx()
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

                // Horizontal grid lines
                for (g in 0..3) {
                    val y = padTop + chartH * (g / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                fun xAt(i: Int): Float {
                    return if (points.size <= 1) padX + chartW / 2f
                    else padX + (i.toFloat() / (points.size - 1).toFloat()) * chartW
                }

                fun yAt(v: Long): Float {
                    val norm = ((v - minVal).toDouble() / rangeVal.toDouble()).toFloat().coerceIn(0f, 1f)
                    return padTop + chartH * (1f - norm)
                }

                // Vertical guide at selected point
                val selX = xAt(selectedIdx)
                drawLine(
                    color = balanceColor.copy(alpha = 0.25f),
                    start = Offset(selX, padTop),
                    end = Offset(selX, padTop + chartH),
                    strokeWidth = 1.5.dp.toPx()
                )

                fun drawSeries(values: List<Long>, color: Color, fillArea: Boolean) {
                    if (values.isEmpty()) return
                    val path = Path()
                    val fillPath = Path()
                    values.forEachIndexed { idx, v ->
                        val x = xAt(idx)
                        val y = yAt(v)
                        if (idx == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, padTop + chartH)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }
                    if (fillArea && values.size > 1) {
                        fillPath.lineTo(xAt(values.lastIndex), padTop + chartH)
                        fillPath.close()
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(color.copy(alpha = 0.18f), Color.Transparent),
                                startY = padTop,
                                endY = padTop + chartH
                            )
                        )
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    values.forEachIndexed { idx, v ->
                        val x = xAt(idx)
                        val y = yAt(v)
                        val r = if (idx == selectedIdx) 5.5.dp.toPx() else 3.2.dp.toPx()
                        drawCircle(color = color, radius = r, center = Offset(x, y))
                        if (idx == selectedIdx) {
                            drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = Offset(x, y))
                        }
                    }
                }

                if (showBalance) drawSeries(points.map { it.balanceToman }, balanceColor, fillArea = true)
                if (showIncome) drawSeries(points.map { it.incomeToman }, incomeColor, fillArea = false)
                if (showExpense) drawSeries(points.map { it.expenseToman }, expenseColor, fillArea = false)
            }

            // X-axis labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val step = if (points.size > 7) 2 else 1
                points.forEachIndexed { index, point ->
                    if (index % step == 0 || index == points.lastIndex) {
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (index == selectedIdx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (index == selectedIdx) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
