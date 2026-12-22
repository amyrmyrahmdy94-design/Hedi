package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.JalaliDate
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.SubtaskEntity
import com.example.data.local.TaskEntity
import com.example.data.model.TaskColorTag
import com.example.data.repository.TaskWithSubtasks
import com.example.ui.components.BeautifulButterflyIcon
import com.example.ui.components.BlendedCatPawVectorIcon
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.IridescentButterflyBadge
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.PildarCard
import com.example.ui.components.SoftButterflyWatermark
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState
import java.util.Calendar

@Composable
fun TasksScreen(
    state: PildarUiState,
    onBack: () -> Unit,
    onSaveTask: (
        existingTaskId: Long,
        title: String,
        reminderAtMillis: Long?,
        subtaskTitles: List<String>,
        existingSubtasks: List<SubtaskEntity>,
        isCompleted: Boolean,
        isExpanded: Boolean,
        colorTag: String
    ) -> Unit,
    onToggleTaskCompleted: (TaskEntity) -> Unit,
    onToggleTaskExpanded: (TaskEntity) -> Unit,
    onAddSubtask: (taskId: Long, title: String, currentCount: Int) -> Unit,
    onToggleSubtaskCompleted: (SubtaskEntity) -> Unit,
    onDeleteSubtask: (SubtaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    var searchQuery by remember { mutableStateOf("") }
    var selectedColorFilter by remember { mutableStateOf<TaskColorTag?>(null) }

    val filteredTasks = remember(state.tasks, searchQuery, selectedColorFilter) {
        val q = searchQuery.trim().lowercase()
        state.tasks.filter { item ->
            val matchesColor = selectedColorFilter == null || item.task.colorTag == selectedColorFilter?.key
            val matchesSearch = q.isEmpty() ||
                item.task.title.lowercase().contains(q) ||
                item.subtasks.any { it.title.lowercase().contains(q) }
            matchesColor && matchesSearch
        }
    }
    val activeTasks = remember(filteredTasks) { filteredTasks.filter { !it.task.isCompleted } }
    val completedTasks = remember(filteredTasks) { filteredTasks.filter { it.task.isCompleted } }

    var completedExpanded by remember { mutableStateOf(true) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<TaskWithSubtasks?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("tasks_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Unified Hedi Bank top page header featuring Iridescent Butterfly Badge
            item {
                HediBrandPageHeader(
                    title = "یادداشت‌ها و کارها",
                    subtitle = "موضوع و زیرموردهای دلخواه خودتان را بنویسید",
                    onBack = onBack,
                    backTestTag = "tasks_back_button",
                    badgeContent = { IridescentButterflyBadge(size = 46.dp) },
                    trailingContent = if (activeTasks.isNotEmpty()) {
                        {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BeautifulButterflyIcon(size = 15.dp)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${
                                            PersianFormatters.formatDigits(activeTasks.size.toString(), settings.usePersianDigits)
                                        } فعال",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else null
                )
            }

            // Live Search Bar & Color-Coded Category Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("جستجو در عنوان یا زیرموردهای یادداشت...", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "جستجو",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جستجو", modifier = Modifier.size(18.dp))
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasks_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        FilterChip(
                            selected = selectedColorFilter == null,
                            onClick = { selectedColorFilter = null },
                            label = { Text("همه", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("task_filter_all")
                        )
                        TaskColorTag.entries.forEach { tag ->
                            val selected = selectedColorFilter == tag
                            FilterChip(
                                selected = selected,
                                onClick = { selectedColorFilter = if (selected) null else tag },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(tag.color)
                                    )
                                },
                                label = { Text(tag.labelFa, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("task_filter_${tag.key}")
                            )
                        }
                    }
                }
            }

            // Lush Butterfly & Sunset Copper Summary Banner (matches Home Hero aesthetic!)
            if (activeTasks.isNotEmpty() || completedTasks.isNotEmpty()) {
                item {
                    val isDark = LocalPildarColors.current.isDark
                    val total = activeTasks.size + completedTasks.size
                    val progress = if (total > 0) completedTasks.size.toFloat() / total.toFloat() else 0f
                    val pctText = PersianFormatters.formatPercent(progress, settings.usePersianDigits)
                    val bannerBrush = if (isDark) {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF7B3517), Color(0xFF4F221A), Color(0xFF331D2E))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFE0763D), Color(0xFFC55732), Color(0xFF8C4166))
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.2.dp,
                            if (isDark) FeaturedCopperBorderDark else Color.White.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(bannerBrush)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SoftButterflyWatermark(
                                size = 58.dp,
                                tint = Color(0xFFFFE5CF).copy(alpha = 0.16f),
                                rotationDeg = -20f,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 10.dp, top = 6.dp)
                            )
                            SoftButterflyWatermark(
                                size = 30.dp,
                                tint = Color(0xFFF6C6E7).copy(alpha = 0.18f),
                                rotationDeg = 22f,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 64.dp, bottom = 10.dp)
                            )
                            BlendedCatPawVectorIcon(
                                size = 18.dp,
                                tint = Color(0xFFFFD8B8).copy(alpha = 0.22f),
                                rotationDeg = 16f,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 12.dp, bottom = 8.dp)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        BeautifulButterflyIcon(size = 22.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "پیشرفت چک‌لیست و یادداشت‌ها",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.Black.copy(alpha = 0.28f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                                    ) {
                                        Text(
                                            text = pctText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFE8D6),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = Color(0xFFFFD18A),
                                    trackColor = Color.White.copy(alpha = 0.20f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${PersianFormatters.formatDigits(activeTasks.size.toString(), settings.usePersianDigits)} کار در جریان • ${PersianFormatters.formatDigits(completedTasks.size.toString(), settings.usePersianDigits)} انجام‌شده",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFE6D4)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFFFA05A),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                editingItem = null
                                                showEditorSheet = true
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF281208), modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "یادداشت جدید",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF281208)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeTasks.isEmpty() && completedTasks.isEmpty()) {
                item {
                    PildarCard(
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            SoftButterflyWatermark(
                                size = 46.dp,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                rotationDeg = -22f,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                            )
                            SoftButterflyWatermark(
                                size = 34.dp,
                                tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                                rotationDeg = 20f,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                IridescentButterflyBadge(size = 70.dp)
                                Text(
                                    text = "دفتر یادداشت و چک‌لیست Hedi Bank آماده است",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "روی دکمه + بزنید و موضوع دلخواهتان را همراه با زیرموردها و یادآور تاریخ و ساعت بنویسید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        editingItem = null
                                        showEditorSheet = true
                                    }
                                ) {
                                    Text("افزودن اولین یادداشت")
                                }
                            }
                        }
                    }
                }
            } else {
                // Active Tasks
                items(activeTasks, key = { it.task.id }) { item ->
                    TaskChecklistCard(
                        item = item,
                        usePersianDigits = settings.usePersianDigits,
                        onToggleTask = { onToggleTaskCompleted(item.task) },
                        onToggleExpand = { onToggleTaskExpanded(item.task) },
                        onToggleSubtask = onToggleSubtaskCompleted,
                        onDeleteSubtask = onDeleteSubtask,
                        onQuickAddSubtask = { title ->
                            onAddSubtask(item.task.id, title, item.subtasks.size)
                        },
                        onEdit = {
                            editingItem = item
                            showEditorSheet = true
                        },
                        onDelete = { onDeleteTask(item.task) }
                    )
                }

                // Completed Collapsible Section (matching "Completed N" in screenshot)
                if (completedTasks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { completedExpanded = !completedExpanded }
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag("completed_tasks_header"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (completedExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (completedExpanded) "بستن انجام‌شده‌ها" else "باز کردن انجام‌شده‌ها",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "انجام‌شده (${
                                    if (settings.usePersianDigits) PersianFormatters.toPersianDigits(completedTasks.size.toString())
                                    else completedTasks.size.toString()
                                })",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (completedExpanded) {
                        items(completedTasks, key = { it.task.id }) { item ->
                            TaskChecklistCard(
                                item = item,
                                usePersianDigits = settings.usePersianDigits,
                                onToggleTask = { onToggleTaskCompleted(item.task) },
                                onToggleExpand = { onToggleTaskExpanded(item.task) },
                                onToggleSubtask = onToggleSubtaskCompleted,
                                onDeleteSubtask = onDeleteSubtask,
                                onQuickAddSubtask = { title ->
                                    onAddSubtask(item.task.id, title, item.subtasks.size)
                                },
                                onEdit = {
                                    editingItem = item
                                    showEditorSheet = true
                                },
                                onDelete = { onDeleteTask(item.task) }
                            )
                        }
                    }
                }
            }
        }

        // Circular FAB matching the bold warm + button
        FloatingActionButton(
            onClick = {
                editingItem = null
                showEditorSheet = true
            },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_task_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "افزودن کار جدید", modifier = Modifier.size(28.dp))
        }
    }

    if (showEditorSheet) {
        AddEditTaskBottomSheet(
            editingItem = editingItem,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = {
                showEditorSheet = false
                editingItem = null
            },
            onSave = { id, title, reminderMillis, subtaskTitles, existingSubtasks, isDone, isExp, colorTag ->
                onSaveTask(id, title, reminderMillis, subtaskTitles, existingSubtasks, isDone, isExp, colorTag)
                showEditorSheet = false
                editingItem = null
            }
        )
    }
}

@Composable
private fun TaskChecklistCard(
    item: TaskWithSubtasks,
    usePersianDigits: Boolean,
    onToggleTask: () -> Unit,
    onToggleExpand: () -> Unit,
    onToggleSubtask: (SubtaskEntity) -> Unit,
    onDeleteSubtask: (SubtaskEntity) -> Unit,
    onQuickAddSubtask: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val task = item.task
    val subtasks = item.subtasks
    val pildarColors = LocalPildarColors.current
    val isDone = task.isCompleted
    val doneSubs = subtasks.count { it.isCompleted }

    var showInlineSubtaskInput by remember { mutableStateOf(false) }
    var inlineSubtaskText by remember { mutableStateOf("") }

    val tag = remember(task.colorTag) { TaskColorTag.fromKey(task.colorTag) }
    val cardColor = if (isDone) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    PildarCard(
        onClick = onEdit,
        containerColor = cardColor,
        borderColor = if (isDone) MaterialTheme.colorScheme.outlineVariant else tag.color.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("task_card_${task.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Color-coded accent edge bar on start (visual right in RTL)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(5.dp)
                    .height(48.dp)
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isDone) MaterialTheme.colorScheme.outlineVariant else tag.color)
            )
            // Subtle butterfly watermark on each note card (matching cat paws on Home)
            SoftButterflyWatermark(
                size = 28.dp,
                tint = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)
                else tag.color.copy(alpha = 0.16f),
                rotationDeg = if (task.id % 2L == 0L) -18f else 18f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 6.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 14.dp, top = 13.dp, bottom = 13.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                RoundedTaskCheckbox(
                    checked = isDone,
                    onToggle = onToggleTask,
                    contentDescription = if (isDone) "لغو انجام کار" else "تکمیل کار",
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .testTag("task_checkbox_${task.id}")
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(tag.color.copy(alpha = if (isDone) 0.10f else 0.18f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tag.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else tag.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isDone) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                    )

                    if (task.reminderAtMillis != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val reminderInfo = formatTaskReminderLabel(
                            reminderMillis = task.reminderAtMillis,
                            isCompleted = isDone,
                            usePersianDigits = usePersianDigits
                        )
                        val reminderTint = when {
                            isDone -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            reminderInfo.isExpired -> pildarColors.expense
                            else -> pildarColors.warning
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = "یادآور",
                                tint = reminderTint,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = reminderInfo.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (reminderInfo.isExpired && !isDone) pildarColors.expense
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Subtask count + expand/collapse button (matching "1 / 2 v" in screenshot)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subtasks.isNotEmpty()) {
                        val ratioText = "$doneSubs / ${subtasks.size}"
                        Text(
                            text = if (usePersianDigits) PersianFormatters.toPersianDigits(ratioText) else ratioText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                                .clickable(onClick = onToggleExpand),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (task.isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "نمایش زیرموردها",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "ویرایش کار",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // Expandable Subtasks Checklist
            AnimatedVisibility(
                visible = subtasks.isNotEmpty() && task.isExpanded && !isDone,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    subtasks.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSubtask(sub) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoundedTaskCheckbox(
                                checked = sub.isCompleted,
                                onToggle = { onToggleSubtask(sub) },
                                contentDescription = sub.title,
                                sizeDp = 21
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (sub.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                else MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { onDeleteSubtask(sub) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "حذف زیرمورد",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // Quick add subtask inline
                    if (showInlineSubtaskInput) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = inlineSubtaskText,
                                onValueChange = { inlineSubtaskText = it },
                                placeholder = { Text("عنوان زیرمورد جدید...", style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    if (inlineSubtaskText.isNotBlank()) {
                                        onQuickAddSubtask(inlineSubtaskText)
                                        inlineSubtaskText = ""
                                        showInlineSubtaskInput = false
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "ذخیره زیرمورد", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { showInlineSubtaskInput = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "انصراف")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showInlineSubtaskInput = true },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("افزودن زیرمورد", style = MaterialTheme.typography.labelMedium)
                            }
                            Row {
                                IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Delete shortcut on completed cards
            if (isDone) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDelete,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f), modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حذف", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun RoundedTaskCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    sizeDp: Int = 24,
    modifier: Modifier = Modifier
) {
    val bg = if (checked) MaterialTheme.colorScheme.secondary else Color.Transparent
    val borderColor = if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(BorderStroke(1.8.dp, borderColor), RoundedCornerShape(7.dp))
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size((sizeDp * 0.7f).dp)
            )
        }
    }
}

private data class ReminderDisplayInfo(
    val label: String,
    val isExpired: Boolean
)

private fun formatTaskReminderLabel(
    reminderMillis: Long,
    isCompleted: Boolean,
    usePersianDigits: Boolean
): ReminderDisplayInfo {
    val now = System.currentTimeMillis()
    val todayStart = PersianCalendar.startOfDayMillis(now)
    val todayEnd = PersianCalendar.endOfDayMillis(now)
    val tomorrowStart = PersianCalendar.addDays(todayStart, 1)
    val tomorrowEnd = PersianCalendar.endOfDayMillis(tomorrowStart)

    val cal = Calendar.getInstance().apply { timeInMillis = reminderMillis }
    val timePart = "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))

    val datePart = when (reminderMillis) {
        in todayStart..todayEnd -> "امروز"
        in tomorrowStart..tomorrowEnd -> "فردا"
        else -> PersianCalendar.toJalali(reminderMillis).formatMonthDay(usePersianDigits)
    }

    val isExpired = !isCompleted && reminderMillis < now
    val raw = buildString {
        append(datePart)
        append("، ساعت ")
        append(timePart)
        if (isExpired) append(" • منقضی شده")
    }
    return ReminderDisplayInfo(
        label = if (usePersianDigits) PersianFormatters.toPersianDigits(raw) else raw,
        isExpired = isExpired
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditTaskBottomSheet(
    editingItem: TaskWithSubtasks?,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        existingTaskId: Long,
        title: String,
        reminderAtMillis: Long?,
        subtaskTitles: List<String>,
        existingSubtasks: List<SubtaskEntity>,
        isCompleted: Boolean,
        isExpanded: Boolean,
        colorTag: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var titleInput by remember { mutableStateOf(editingItem?.task?.title ?: "") }
    var selectedTag by remember { mutableStateOf(TaskColorTag.fromKey(editingItem?.task?.colorTag ?: "copper")) }
    val subtaskDrafts = remember {
        mutableStateListOf<String>().apply {
            editingItem?.subtasks?.forEach { add(it.title) }
        }
    }
    var newSubtaskInput by remember { mutableStateOf("") }

    var reminderEnabled by remember { mutableStateOf(editingItem?.task?.reminderAtMillis != null) }
    var reminderDate by remember {
        mutableStateOf(
            PersianCalendar.toJalali(editingItem?.task?.reminderAtMillis ?: System.currentTimeMillis())
        )
    }
    var reminderTimeInput by remember {
        mutableStateOf(
            editingItem?.task?.reminderAtMillis?.let { ms ->
                val c = Calendar.getInstance().apply { timeInMillis = ms }
                "%02d:%02d".format(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
            } ?: "14:00"
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingItem != null) "ویرایش کار و چک‌لیست" else "ایجاد کار یا چک‌لیست جدید",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Custom Topic / Title written freely by the user
            OutlinedTextField(
                value = titleInput,
                onValueChange = {
                    titleInput = it
                    validationError = null
                },
                label = { Text("موضوع / عنوان دلخواه شما") },
                placeholder = { Text("هر موضوعی دوست دارید بنویسید (مطالعه، خرید، کارهای مالی...)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            // Color-Coded Category Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "دسته‌بندی رنگی",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    TaskColorTag.entries.forEach { tag ->
                        val active = selectedTag == tag
                        FilterChip(
                            selected = active,
                            onClick = { selectedTag = tag },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(tag.color)
                                )
                            },
                            label = { Text(tag.labelFa, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            // Subtasks Checklist Builder
            Text(
                text = "زیرموردها / چک‌لیست (اختیاری)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            subtaskDrafts.forEachIndexed { idx, subTitle ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "• $subTitle",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { subtaskDrafts.removeAt(idx) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "حذف زیرمورد", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newSubtaskInput,
                    onValueChange = { newSubtaskInput = it },
                    placeholder = { Text("افزودن زیرمورد جدید...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("task_subtask_input")
                )
                Button(
                    onClick = {
                        if (newSubtaskInput.isNotBlank()) {
                            subtaskDrafts.add(newSubtaskInput.trim())
                            newSubtaskInput = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("add_subtask_draft_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "افزودن")
                }
            }

            // Reminder Toggle + Date/Time
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Alarm, contentDescription = "زنگ یادآوری", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("زنگ یادآور تاریخ و ساعت", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "با رسیدن زمان، گوشی با صدا و لرزش زنگ می‌زند",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                    }

                    if (reminderEnabled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val today = PersianCalendar.today()
                            val tomorrow = PersianCalendar.toJalali(PersianCalendar.addDays(System.currentTimeMillis(), 1))
                            FilterChip(
                                selected = reminderDate == today,
                                onClick = { reminderDate = today },
                                label = { Text("امروز") }
                            )
                            FilterChip(
                                selected = reminderDate == tomorrow,
                                onClick = { reminderDate = tomorrow },
                                label = { Text("فردا") }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(54.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(reminderDate.formatFull(usePersianDigits), style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedTextField(
                                value = reminderTimeInput,
                                onValueChange = { reminderTimeInput = it },
                                label = { Text("ساعت") },
                                leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanTitle = titleInput.trim()
                    if (cleanTitle.isEmpty()) {
                        validationError = "لطفاً موضوع یا عنوان کار را وارد کنید."
                        return@Button
                    }
                    // Include any typed-but-not-yet-added subtask text so user never loses it
                    val finalSubtasks = buildList {
                        addAll(subtaskDrafts)
                        if (newSubtaskInput.isNotBlank()) add(newSubtaskInput.trim())
                    }
                    val reminderMillis = if (reminderEnabled) {
                        val parts = PersianFormatters.toEnglishDigits(reminderTimeInput).split(":")
                        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 14
                        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
                        PersianCalendar.toEpochMillis(reminderDate, h, m)
                    } else null

                    onSave(
                        editingItem?.task?.id ?: 0L,
                        cleanTitle,
                        reminderMillis,
                        finalSubtasks,
                        editingItem?.subtasks.orEmpty(),
                        editingItem?.task?.isCompleted ?: false,
                        editingItem?.task?.isExpanded ?: true,
                        selectedTag.key
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_task_button")
            ) {
                Text(
                    text = if (editingItem != null) "ذخیره تغییرات" else "ثبت کار",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = reminderDate,
            title = "انتخاب تاریخ یادآور (شمسی)",
            usePersianDigits = usePersianDigits,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked: JalaliDate ->
                reminderDate = picked
                showDatePicker = false
            }
        )
    }
}
