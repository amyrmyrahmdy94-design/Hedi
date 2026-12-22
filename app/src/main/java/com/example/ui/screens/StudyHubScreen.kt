package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.StudyClassEntity
import com.example.data.model.TaskColorTag
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.IridescentButterflyBadge
import com.example.ui.components.PildarCard
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState
import kotlinx.coroutines.delay

private enum class PomodoroPhase(val labelFa: String) {
    FOCUS("تمرکز"),
    SHORT_BREAK("استراحت کوتاه"),
    LONG_BREAK("استراحت بلند")
}

private data class PomodoroPreset(
    val label: String,
    val focusMin: Int,
    val shortBreakMin: Int,
    val longBreakMin: Int
)

private val pomodoroPresets = listOf(
    PomodoroPreset("۱۵ / ۵", 15, 5, 10),
    PomodoroPreset("۲۵ / ۵", 25, 5, 15),
    PomodoroPreset("۴۵ / ۱۰", 45, 10, 20),
    PomodoroPreset("۵۰ / ۱۰", 50, 10, 25)
)

@Composable
fun StudyHubScreen(
    state: PildarUiState,
    onBack: () -> Unit,
    onSaveStudyClass: (
        existingId: Long,
        title: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        location: String,
        instructor: String,
        colorTag: String
    ) -> Unit,
    onDeleteStudyClass: (StudyClassEntity) -> Unit,
    onSetPomodoroDurations: (focusMin: Int, shortBreakMin: Int, longBreakMin: Int) -> Unit,
    onRecordCompletedSession: (courseTitle: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val usePersianDigits = settings.usePersianDigits
    val isDark = LocalPildarColors.current.isDark
    val haptic = LocalHapticFeedback.current
    val todayDayIndex = remember { PersianCalendar.persianDayOfWeekIndex(System.currentTimeMillis()) }
    val todayKey = remember { PersianCalendar.today().formatShort(persianDigits = false) }
    val completedSessionsToday = if (settings.pomodoroSessionDateKey == todayKey) {
        settings.pomodoroCompletedSessionsToday
    } else 0

    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = پومودورو, 1 = برنامه هفتگی
    var selectedDayIndex by rememberSaveable { mutableIntStateOf(todayDayIndex) }

    // Pomodoro persistent timer state (uses deadline millis so recompositions never drift)
    var currentPhaseName by rememberSaveable { mutableStateOf(PomodoroPhase.FOCUS.name) }
    val currentPhase = PomodoroPhase.entries.firstOrNull { it.name == currentPhaseName } ?: PomodoroPhase.FOCUS
    var isRunning by rememberSaveable { mutableStateOf(false) }
    var linkedCourseTitle by rememberSaveable { mutableStateOf<String?>(null) }

    fun durationFor(phase: PomodoroPhase): Long = when (phase) {
        PomodoroPhase.FOCUS -> settings.pomodoroFocusMinutes * 60_000L
        PomodoroPhase.SHORT_BREAK -> settings.pomodoroShortBreakMinutes * 60_000L
        PomodoroPhase.LONG_BREAK -> settings.pomodoroLongBreakMinutes * 60_000L
    }

    var remainingMillis by rememberSaveable { mutableLongStateOf(settings.pomodoroFocusMinutes * 60_000L) }
    var targetEndMillis by rememberSaveable { mutableLongStateOf(0L) }

    // Keep idle timer synced if user adjusts presets
    LaunchedEffect(
        settings.pomodoroFocusMinutes,
        settings.pomodoroShortBreakMinutes,
        settings.pomodoroLongBreakMinutes,
        currentPhaseName
    ) {
        if (!isRunning) {
            val expected = durationFor(currentPhase)
            if (remainingMillis <= 0L || remainingMillis > expected) {
                remainingMillis = expected
            }
        }
    }

    // Accurate ticker loop
    LaunchedEffect(isRunning, targetEndMillis, currentPhaseName) {
        if (!isRunning) return@LaunchedEffect
        while (isRunning) {
            val left = (targetEndMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingMillis = left
            if (left <= 0L) {
                isRunning = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if (currentPhase == PomodoroPhase.FOCUS) {
                    onRecordCompletedSession(linkedCourseTitle)
                    val nextPhase = if ((completedSessionsToday + 1) % 4 == 0) {
                        PomodoroPhase.LONG_BREAK
                    } else {
                        PomodoroPhase.SHORT_BREAK
                    }
                    currentPhaseName = nextPhase.name
                    remainingMillis = durationFor(nextPhase)
                } else {
                    currentPhaseName = PomodoroPhase.FOCUS.name
                    remainingMillis = durationFor(PomodoroPhase.FOCUS)
                }
                break
            }
            delay(250L)
        }
    }

    var showClassDialog by remember { mutableStateOf(false) }
    var editingClass by remember { mutableStateOf<StudyClassEntity?>(null) }

    fun switchPhase(next: PomodoroPhase) {
        isRunning = false
        targetEndMillis = 0L
        currentPhaseName = next.name
        remainingMillis = durationFor(next)
    }

    fun toggleStartPause() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (isRunning) {
            remainingMillis = (targetEndMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            isRunning = false
            targetEndMillis = 0L
        } else {
            val seed = if (remainingMillis <= 1000L) durationFor(currentPhase) else remainingMillis
            remainingMillis = seed
            targetEndMillis = System.currentTimeMillis() + seed
            isRunning = true
        }
    }

    fun resetTimer() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        isRunning = false
        targetEndMillis = 0L
        remainingMillis = durationFor(currentPhase)
    }

    val classesForSelectedDay = remember(state.studyClasses, selectedDayIndex) {
        state.studyClasses
            .filter { it.dayOfWeek == selectedDayIndex }
            .sortedBy { it.startTime }
    }
    val todaysClasses = remember(state.studyClasses, todayDayIndex) {
        state.studyClasses
            .filter { it.dayOfWeek == todayDayIndex }
            .sortedBy { it.startTime }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("study_hub_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HediBrandPageHeader(
                    title = "پومودورو و برنامه درسی",
                    subtitle = "تمرکز هوشمند و مدیریت هفتگی کلاس‌ها",
                    onBack = onBack,
                    backTestTag = "study_hub_back_button",
                    badgeContent = { IridescentButterflyBadge(size = 46.dp) },
                    trailingContent = {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "جلسات امروز",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${PersianFormatters.formatDigits(completedSessionsToday.toString(), usePersianDigits)} جلسه",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                )
            }

            // Sleek 2-tab Pill Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudyTabPill(
                            label = "تایمر تمرکز",
                            icon = Icons.Rounded.Timer,
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("study_tab_pomodoro")
                        )
                        StudyTabPill(
                            label = "برنامه هفتگی",
                            icon = Icons.Rounded.CalendarMonth,
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("study_tab_schedule")
                        )
                    }
                }
            }

            if (activeTab == 0) {
                item {
                    PomodoroTimerCard(
                        phase = currentPhase,
                        totalDurationMillis = durationFor(currentPhase),
                        remainingMillis = remainingMillis,
                        isRunning = isRunning,
                        linkedCourseTitle = linkedCourseTitle,
                        completedSessionsToday = completedSessionsToday,
                        usePersianDigits = usePersianDigits,
                        isDark = isDark,
                        onSelectPhase = { switchPhase(it) },
                        onToggleStartPause = { toggleStartPause() },
                        onReset = { resetTimer() },
                        onSkip = {
                            val next = when (currentPhase) {
                                PomodoroPhase.FOCUS -> PomodoroPhase.SHORT_BREAK
                                PomodoroPhase.SHORT_BREAK -> PomodoroPhase.FOCUS
                                PomodoroPhase.LONG_BREAK -> PomodoroPhase.FOCUS
                            }
                            switchPhase(next)
                        }
                    )
                }

                // Preset durations
                item {
                    PildarCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "زمان‌بندی پیشنهادی (تمرکز / استراحت)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pomodoroPresets.forEach { preset ->
                                    val selected = settings.pomodoroFocusMinutes == preset.focusMin &&
                                        settings.pomodoroShortBreakMinutes == preset.shortBreakMin
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            isRunning = false
                                            targetEndMillis = 0L
                                            onSetPomodoroDurations(preset.focusMin, preset.shortBreakMin, preset.longBreakMin)
                                            val newDuration = when (currentPhase) {
                                                PomodoroPhase.FOCUS -> preset.focusMin * 60_000L
                                                PomodoroPhase.SHORT_BREAK -> preset.shortBreakMin * 60_000L
                                                PomodoroPhase.LONG_BREAK -> preset.longBreakMin * 60_000L
                                            }
                                            remainingMillis = newDuration
                                        },
                                        label = {
                                            Text(
                                                text = if (usePersianDigits) preset.label
                                                else "${preset.focusMin} / ${preset.shortBreakMin}",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier.testTag("pomodoro_preset_${preset.focusMin}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Course Linker Chips
                item {
                    PildarCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اتصال تمرکز به درس",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { activeTab = 1 }) {
                                    Text("مدیریت برنامه", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            val uniqueCourses = remember(state.studyClasses) {
                                state.studyClasses.map { it.title }.distinct()
                            }
                            if (uniqueCourses.isEmpty()) {
                                Text(
                                    text = "هنوز درسی در برنامه هفتگی ثبت نکرده‌اید؛ می‌توانید همین حالا تایمر را آزادانه اجرا کنید یا از تب «برنامه هفتگی» درس اضافه کنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = linkedCourseTitle == null,
                                        onClick = { linkedCourseTitle = null },
                                        label = { Text("تمرکز آزاد", style = MaterialTheme.typography.labelSmall) }
                                    )
                                    uniqueCourses.forEach { course ->
                                        FilterChip(
                                            selected = linkedCourseTitle == course,
                                            onClick = {
                                                linkedCourseTitle = if (linkedCourseTitle == course) null else course
                                            },
                                            label = { Text(course, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Today's Quick Schedule Preview
                if (todaysClasses.isNotEmpty()) {
                    item {
                        Text(
                            text = "کلاس‌های امروز (${PersianCalendar.fullWeekdayLabels[todayDayIndex]})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(todaysClasses, key = { "today_${it.id}" }) { sc ->
                        StudyClassCard(
                            item = sc,
                            usePersianDigits = usePersianDigits,
                            onFocus = {
                                linkedCourseTitle = sc.title
                                switchPhase(PomodoroPhase.FOCUS)
                            },
                            onEdit = {
                                editingClass = sc
                                showClassDialog = true
                            },
                            onDelete = { onDeleteStudyClass(sc) }
                        )
                    }
                }
            } else {
                // Weekly Study Schedule Tab
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PersianCalendar.fullWeekdayLabels[selectedDayIndex],
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${PersianFormatters.formatDigits(classesForSelectedDay.size.toString(), usePersianDigits)} کلاس",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PersianCalendar.shortWeekdayLabels.forEachIndexed { idx, shortLabel ->
                                    val selected = selectedDayIndex == idx
                                    val isToday = idx == todayDayIndex
                                    val dayCount = state.studyClasses.count { it.dayOfWeek == idx }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            selected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                        border = if (isToday && !selected) {
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                        } else null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { selectedDayIndex = idx }
                                            .testTag("study_day_$idx")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = shortLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            dayCount == 0 -> Color.Transparent
                                                            selected -> MaterialTheme.colorScheme.onPrimary
                                                            else -> MaterialTheme.colorScheme.secondary
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (classesForSelectedDay.isEmpty()) {
                    item {
                        EmptyStateBox(
                            icon = Icons.Rounded.MenuBook,
                            title = "برنامه‌ای برای ${PersianCalendar.fullWeekdayLabels[selectedDayIndex]} ثبت نشده",
                            subtitle = "با دکمه «+» پایین صفحه، درس‌ها و ساعت کلاس‌هایتان را اضافه کنید."
                        )
                    }
                } else {
                    items(classesForSelectedDay, key = { it.id }) { sc ->
                        StudyClassCard(
                            item = sc,
                            usePersianDigits = usePersianDigits,
                            onFocus = {
                                linkedCourseTitle = sc.title
                                switchPhase(PomodoroPhase.FOCUS)
                                activeTab = 0
                            },
                            onEdit = {
                                editingClass = sc
                                showClassDialog = true
                            },
                            onDelete = { onDeleteStudyClass(sc) }
                        )
                    }
                }
            }
        }

        if (activeTab == 1) {
            FloatingActionButton(
                onClick = {
                    editingClass = null
                    showClassDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 24.dp)
                    .testTag("add_study_class_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزودن کلاس جدید")
            }
        }
    }

    if (showClassDialog) {
        StudyClassEditorDialog(
            initialDayIndex = editingClass?.dayOfWeek ?: selectedDayIndex,
            editingClass = editingClass,
            onDismiss = {
                showClassDialog = false
                editingClass = null
            },
            onSave = { id, title, day, start, end, location, instructor, colorTag ->
                onSaveStudyClass(id, title, day, start, end, location, instructor, colorTag)
                selectedDayIndex = day
                showClassDialog = false
                editingClass = null
            }
        )
    }
}

@Composable
private fun StudyTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = tween(220),
        label = "studyTabBg"
    )
    val content by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "studyTabContent"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) else null,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = content, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PomodoroTimerCard(
    phase: PomodoroPhase,
    totalDurationMillis: Long,
    remainingMillis: Long,
    isRunning: Boolean,
    linkedCourseTitle: String?,
    completedSessionsToday: Int,
    usePersianDigits: Boolean,
    isDark: Boolean,
    onSelectPhase: (PomodoroPhase) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onSkip: () -> Unit
) {
    val accentColor by animateColorAsState(
        targetValue = when (phase) {
            PomodoroPhase.FOCUS -> MaterialTheme.colorScheme.primary
            PomodoroPhase.SHORT_BREAK -> MaterialTheme.colorScheme.secondary
            PomodoroPhase.LONG_BREAK -> MaterialTheme.colorScheme.tertiary
        },
        animationSpec = tween(320),
        label = "pomodoroAccent"
    )

    val safeTotal = totalDurationMillis.coerceAtLeast(1L)
    val rawProgress = (remainingMillis.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "pomodoroRing"
    )

    val totalSeconds = (remainingMillis + 999L) / 1000L
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    val clockRaw = "%02d:%02d".format(mins, secs)
    val clockDisplay = if (usePersianDigits) PersianFormatters.toPersianDigits(clockRaw) else clockRaw

    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.5f else 0.7f)

    PildarCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accentColor.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Phase selector chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PomodoroPhase.entries.forEach { item ->
                    val selected = phase == item
                    val icon = when (item) {
                        PomodoroPhase.FOCUS -> Icons.Rounded.Timer
                        PomodoroPhase.SHORT_BREAK -> Icons.Rounded.LocalCafe
                        PomodoroPhase.LONG_BREAK -> Icons.Rounded.SelfImprovement
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) accentColor.copy(alpha = 0.16f) else Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectPhase(item) }
                            .testTag("pomodoro_phase_${item.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = item.labelFa,
                                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Circular Animated Countdown Dial
            Box(
                modifier = Modifier.size(224.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    val inset = strokeWidth / 2f + 10.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (isRunning) 0.18f else 0.08f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension / 2f
                    )

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                accentColor,
                                accentColor.copy(alpha = 0.72f),
                                accentColor
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BlendedCatPawVectorIcon(
                        size = 18.dp,
                        tint = accentColor.copy(alpha = 0.65f)
                    )
                    Text(
                        text = clockDisplay,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 44.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("pomodoro_clock_text")
                    )
                    AnimatedContent(
                        targetState = linkedCourseTitle ?: phase.labelFa,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "pomodoroCourseLabel"
                    ) { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                    Text(
                        text = "امروز: ${PersianFormatters.formatDigits(completedSessionsToday.toString(), usePersianDigits)} جلسه کامل",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Action Controls (>= 48.dp touch targets)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .testTag("pomodoro_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "بازنشانی تایمر",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onToggleStartPause,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("pomodoro_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isRunning) "توقف" else "شروع",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRunning) "توقف" else "شروع تمرکز",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .testTag("pomodoro_skip_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "مرحله بعد",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StudyClassCard(
    item: StudyClassEntity,
    usePersianDigits: Boolean,
    onFocus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tag = TaskColorTag.fromKey(item.colorTag)
    val timeRange = "${PersianFormatters.formatDigits(item.startTime, usePersianDigits)} تا ${PersianFormatters.formatDigits(item.endTime, usePersianDigits)}"

    PildarCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = tag.color.copy(alpha = 0.42f)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(92.dp)
                    .background(tag.color)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = tag.color.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "ساعت کلاس",
                                tint = tag.color,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = timeRange,
                                style = MaterialTheme.typography.labelSmall,
                                color = tag.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (item.location.isNotBlank() || item.instructor.isNotBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.location.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "مکان",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = item.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (item.instructor.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "استاد",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = item.instructor,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onFocus,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        border = BorderStroke(1.dp, tag.color.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "شروع تمرکز",
                            tint = tag.color,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تمرکز روی این درس",
                            style = MaterialTheme.typography.labelSmall,
                            color = tag.color
                        )
                    }
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "ویرایش کلاس",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "حذف کلاس",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyClassEditorDialog(
    initialDayIndex: Int,
    editingClass: StudyClassEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        title: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        location: String,
        instructor: String,
        colorTag: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(editingClass?.title ?: "") }
    var dayOfWeek by remember { mutableIntStateOf(editingClass?.dayOfWeek ?: initialDayIndex) }
    var startTime by remember { mutableStateOf(editingClass?.startTime ?: "08:00") }
    var endTime by remember { mutableStateOf(editingClass?.endTime ?: "09:30") }
    var location by remember { mutableStateOf(editingClass?.location ?: "") }
    var instructor by remember { mutableStateOf(editingClass?.instructor ?: "") }
    var selectedTagKey by remember { mutableStateOf(editingClass?.colorTag ?: TaskColorTag.STUDY.key) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingClass == null) "افزودن کلاس به برنامه هفتگی" else "ویرایش کلاس درسی",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("نام درس") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("study_class_title_input")
                )

                Text("روز هفته", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PersianCalendar.fullWeekdayLabels.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = dayOfWeek == idx,
                            onClick = { dayOfWeek = idx },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("شروع (08:00)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("پایان (09:30)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("کلاس / مکان (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = instructor,
                    onValueChange = { instructor = it },
                    label = { Text("نام استاد (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("رنگ برچسب درس", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TaskColorTag.entries.forEach { tag ->
                        val selected = selectedTagKey == tag.key
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(tag.color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { selectedTagKey = tag.key }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            editingClass?.id ?: 0L,
                            title,
                            dayOfWeek,
                            startTime,
                            endTime,
                            location,
                            instructor,
                            selectedTagKey
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_study_class_button")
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
