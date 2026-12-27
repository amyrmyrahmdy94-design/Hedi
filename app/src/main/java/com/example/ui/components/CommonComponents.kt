package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.BudgetAlertLevel
import com.example.core.BudgetStatus
import com.example.core.JalaliDate
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.model.TransactionCategory
import com.example.ui.theme.LocalPildarColors

@Composable
fun PildarCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable () -> Unit
) {
    val pildarColors = LocalPildarColors.current
    val isDark = pildarColors.isDark
    val isObsidian = pildarColors.isObsidianGlass
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val borderBrush = remember(isDark, isObsidian, primary, tertiary, borderColor) {
        if (isObsidian) {
            obsidianBevelledRimBrush(accentColor = primary)
        } else {
            val rimHighlight = primary.copy(alpha = if (isDark) 0.42f else 0.44f)
            Brush.linearGradient(
                colors = listOf(
                    rimHighlight,
                    borderColor.copy(alpha = if (isDark) 0.78f else 0.88f),
                    tertiary.copy(alpha = if (isDark) 0.34f else 0.38f)
                )
            )
        }
    }
    val sheenBrush = remember(isDark, primary, secondary, tertiary) {
        val sheenTop = if (isDark) primary.copy(alpha = 0.08f) else Color(0xA6FFFFFF)
        val sheenMid = if (isDark) Color.Transparent else primary.copy(alpha = 0.03f)
        val sheenBottom = if (isDark) tertiary.copy(alpha = 0.05f) else secondary.copy(alpha = 0.06f)
        Brush.verticalGradient(colors = listOf(sheenTop, sheenMid, sheenBottom))
    }

    val shape = RoundedCornerShape(if (isObsidian) 22.dp else 24.dp)
    Card(
        modifier = if (onClick != null) modifier.clip(shape).clickable(onClick = onClick) else modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (isObsidian) Color.Transparent else containerColor
        ),
        border = BorderStroke(if (isObsidian) 1.dp else if (isDark) 1.1.dp else 1.2.dp, borderBrush),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isObsidian) 0.dp else if (isDark) 3.dp else 2.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isObsidian) {
                        Modifier.obsidianGlassOverlay(
                            cornerRadius = 22.dp,
                            accentColor = primary,
                            showInnerWave = true
                        )
                    } else {
                        Modifier.background(sheenBrush)
                    }
                )
        ) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun CategoryIconBadge(
    category: TransactionCategory,
    sizeDp: Int = 44
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(category.color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = category.titleFa,
            tint = category.color,
            modifier = Modifier.size((sizeDp * 0.52f).dp)
        )
    }
}

@Composable
fun FunnyMessageBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + slideInVertically { -it / 3 },
        exit = fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("funny_message_banner"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mood,
                        contentDescription = "پیام طنز پیلدار",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hedi Bank می‌گه:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "بستن پیام",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetProgressItem(
    status: BudgetStatus,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    onClick: (() -> Unit)? = null
) {
    val pildarColors = LocalPildarColors.current
    val progressColor = when (status.alertLevel) {
        BudgetAlertLevel.SAFE -> pildarColors.income
        BudgetAlertLevel.WARNING -> pildarColors.warning
        BudgetAlertLevel.EXCEEDED -> pildarColors.expense
    }
    val statusBadgeText = when (status.alertLevel) {
        BudgetAlertLevel.SAFE -> "تحت کنترل"
        BudgetAlertLevel.WARNING -> "نزدیک سقف!"
        BudgetAlertLevel.EXCEEDED -> "عبور از بودجه!"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (status.alertLevel != BudgetAlertLevel.SAFE) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = statusBadgeText,
                        tint = progressColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = status.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = progressColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "$statusBadgeText (${PersianFormatters.formatPercent(status.progress, usePersianDigits)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = progressColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { status.progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "مصرف‌شده: ${
                    PersianFormatters.formatCurrency(
                        status.spentToman,
                        showRial = showRial,
                        hideAmount = hideBalances,
                        usePersianDigits = usePersianDigits
                    )
                }",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val remText = if (status.remainingToman >= 0L) {
                "مانده: ${
                    PersianFormatters.formatCurrency(
                        status.remainingToman,
                        showRial = showRial,
                        hideAmount = hideBalances,
                        usePersianDigits = usePersianDigits
                    )
                }"
            } else {
                "مازاد: ${
                    PersianFormatters.formatCurrency(
                        -status.remainingToman,
                        showRial = showRial,
                        hideAmount = hideBalances,
                        usePersianDigits = usePersianDigits
                    )
                }"
            }
            Text(
                text = remText,
                style = MaterialTheme.typography.bodySmall,
                color = progressColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EmptyStateBox(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onActionClick) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun JalaliDatePickerDialog(
    initialDate: JalaliDate,
    title: String = "انتخاب تاریخ شمسی",
    usePersianDigits: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (JalaliDate) -> Unit
) {
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    var day by remember { mutableIntStateOf(initialDate.day) }

    val maxDays = PersianCalendar.jalaliMonthLength(year, month)
    if (day > maxDays) day = maxDays

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Year stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { year = (year - 1).coerceAtLeast(1380) }) {
                        Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "سال قبل")
                    }
                    Text(
                        text = if (usePersianDigits) PersianFormatters.toPersianDigits("سال $year") else "سال $year",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { year = (year + 1).coerceAtMost(1425) }) {
                        Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "سال بعد")
                    }
                }

                // Month stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (month == 1) {
                            month = 12
                            year = (year - 1).coerceAtLeast(1380)
                        } else month--
                    }) {
                        Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "ماه قبل")
                    }
                    Text(
                        text = PersianCalendar.monthName(month),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        if (month == 12) {
                            month = 1
                            year = (year + 1).coerceAtMost(1425)
                        } else month++
                    }) {
                        Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "ماه بعد")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Day grid (7 columns)
                val rows = (maxDays + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (c in 1..7) {
                                val d = r * 7 + c
                                if (d <= maxDays) {
                                    val isSelected = d == day
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else Color.Transparent
                                            )
                                            .clickable { day = d },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (usePersianDigits) PersianFormatters.toPersianDigits(d.toString()) else d.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(34.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "تاریخ انتخاب‌شده: ${JalaliDate(year, month, day).formatFull(usePersianDigits)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(JalaliDate(year, month, day)) },
                modifier = Modifier.testTag("jalali_date_confirm")
            ) {
                Text("تأیید")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}
