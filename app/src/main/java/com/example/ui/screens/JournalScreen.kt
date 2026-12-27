package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.JournalEntryEntity
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.PildarCard
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState
import java.io.File
import kotlinx.coroutines.delay

enum class JournalMood(val key: String, val labelFa: String, val colorHex: Long) {
    HAPPY("happy", "شاد", 0xFF2DD4BF),
    CALM("calm", "آرام", 0xFF60A5FA),
    LOVING("loving", "عاشقانه", 0xFFF2A2B4),
    MOTIVATED("motivated", "انگیزه‌دار", 0xFFF5C451),
    TIRED("tired", "خسته", 0xFF94A3B8),
    THOUGHTFUL("thoughtful", "فکر‌درگیر", 0xFF9CA3AF);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromKey(key: String): JournalMood = entries.firstOrNull { it.key == key } ?: HAPPY
    }
}

private enum class JournalColorTag(val key: String, val labelFa: String, val colorHex: Long) {
    ICE("ice", "یخی", 0xFF38BDF8),
    MINT("mint", "نعنایی", 0xFF2DD4BF),
    AMBER("amber", "طلایی", 0xFFF5C451),
    BLUSH("blush", "رز ملایم", 0xFFF2A2B4),
    SLATE("slate", "نقره‌ای", 0xFF94A3B8);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromKey(key: String): JournalColorTag = entries.firstOrNull { it.key == key } ?: ICE
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    state: PildarUiState,
    onBack: () -> Unit,
    onSaveEntry: (
        existingId: Long,
        title: String,
        content: String,
        moodKey: String,
        colorTag: String,
        createdAtMillis: Long,
        voiceFilePath: String?,
        voiceDurationSeconds: Int
    ) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val settings = state.settings
    val usePersianDigits = settings.usePersianDigits
    val isObsidian = LocalPildarColors.current.isObsidianGlass

    var searchQuery by remember { mutableStateOf("") }
    var selectedMoodFilter by remember { mutableStateOf<String?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }

    // Shared audio player state for list playback
    var playingPath by remember { mutableStateOf<String?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPlayback() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        playingPath = null
    }

    fun togglePlayback(path: String) {
        if (playingPath == path) {
            stopPlayback()
            return
        }
        stopPlayback()
        val file = File(path)
        if (!file.exists()) return
        runCatching {
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener { stopPlayback() }
                prepare()
                start()
            }
            mediaPlayer = player
            playingPath = path
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopPlayback() }
    }

    val filteredEntries = remember(state.journalEntries, searchQuery, selectedMoodFilter) {
        val q = searchQuery.trim()
        state.journalEntries.filter { entry ->
            val moodMatch = selectedMoodFilter == null || entry.moodKey == selectedMoodFilter
            val queryMatch = q.isEmpty() ||
                entry.title.contains(q, ignoreCase = true) ||
                entry.content.contains(q, ignoreCase = true)
            moodMatch && queryMatch
        }
    }

    val groupedEntries = remember(filteredEntries, usePersianDigits) {
        filteredEntries.groupBy { entry ->
            PersianCalendar.toJalali(entry.createdAtMillis).formatFull(usePersianDigits)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("journal_screen"),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    stopPlayback()
                    editingEntry = null
                    showEditorSheet = true
                },
                containerColor = if (isObsidian) Color(0xFFDCE6F2) else MaterialTheme.colorScheme.primary,
                contentColor = if (isObsidian) Color(0xFF0A1018) else MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("add_journal_entry_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "ثبت خاطره جدید")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("journal_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "خاطرات روزانه و یادداشت صوتی",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${PersianFormatters.formatDigits(state.journalEntries.size.toString(), usePersianDigits)} خاطره ثبت‌شده",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "دفتر خاطرات",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("جستجو در عنوان یا متن خاطرات...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جستجو")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_search_input")
                )
            }

            // Mood Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JournalMoodFilterChip(
                        label = "همه حال‌وهواها",
                        dotColor = MaterialTheme.colorScheme.primary,
                        selected = selectedMoodFilter == null,
                        onClick = { selectedMoodFilter = null }
                    )
                    JournalMood.entries.forEach { mood ->
                        JournalMoodFilterChip(
                            label = mood.labelFa,
                            dotColor = mood.color,
                            selected = selectedMoodFilter == mood.key,
                            onClick = {
                                selectedMoodFilter = if (selectedMoodFilter == mood.key) null else mood.key
                            }
                        )
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item {
                    PildarCard(modifier = Modifier.fillMaxWidth()) {
                        EmptyStateBox(
                            title = if (state.journalEntries.isEmpty()) "دفتر خاطراتت منتظر اولین یادداشت است" else "خاطره‌ای با این فیلتر پیدا نشد",
                            subtitle = if (state.journalEntries.isEmpty()) {
                                "می‌توانی متن بنویسی، حال‌وهوای روزت را انتخاب کنی و یک یادداشت صوتی کوتاه هم ضمیمه کنی."
                            } else {
                                "عبارت جستجو یا فیلتر حال‌وهوا را تغییر بده."
                            },
                            icon = Icons.Rounded.AutoStories,
                            actionLabel = if (state.journalEntries.isEmpty()) "نوشتن اولین خاطره" else null,
                            onActionClick = if (state.journalEntries.isEmpty()) {
                                {
                                    editingEntry = null
                                    showEditorSheet = true
                                }
                            } else null
                        )
                    }
                }
            } else {
                groupedEntries.forEach { (dateLabel, entries) ->
                    item(key = "header_$dateLabel") {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                        )
                    }
                    items(entries, key = { it.id }) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            isPlaying = playingPath != null && playingPath == entry.voiceFilePath,
                            usePersianDigits = usePersianDigits,
                            onTogglePlay = { path -> togglePlayback(path) },
                            onEdit = {
                                stopPlayback()
                                editingEntry = entry
                                showEditorSheet = true
                            },
                            onDelete = { pendingDeleteEntry = entry }
                        )
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        JournalEditorBottomSheet(
            context = context,
            existingEntry = editingEntry,
            usePersianDigits = usePersianDigits,
            onDismiss = {
                showEditorSheet = false
                editingEntry = null
            },
            onSave = { id, title, content, moodKey, colorTag, createdAtMillis, voicePath, voiceDuration ->
                onSaveEntry(id, title, content, moodKey, colorTag, createdAtMillis, voicePath, voiceDuration)
                showEditorSheet = false
                editingEntry = null
            }
        )
    }

    pendingDeleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDeleteEntry = null },
            title = { Text("حذف خاطره") },
            text = { Text("آیا از حذف «${entry.title}» مطمئن هستید؟ در صورت وجود فایل صوتی هم حذف می‌شود.") },
            confirmButton = {
                Button(
                    onClick = {
                        if (playingPath == entry.voiceFilePath) stopPlayback()
                        onDeleteEntry(entry)
                        pendingDeleteEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteEntry = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun JournalMoodFilterChip(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) {
        dotColor.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val borderColor = if (selected) {
        dotColor.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.25.dp else 1.dp, borderColor),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntryEntity,
    isPlaying: Boolean,
    usePersianDigits: Boolean,
    onTogglePlay: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val mood = JournalMood.fromKey(entry.moodKey)
    val tag = JournalColorTag.fromKey(entry.colorTag)
    val voiceExists = remember(entry.voiceFilePath) {
        !entry.voiceFilePath.isNullOrBlank() && File(entry.voiceFilePath).exists()
    }
    val timeLabel = remember(entry.createdAtMillis, usePersianDigits) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = entry.createdAtMillis }
        val raw = "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
        if (usePersianDigits) PersianFormatters.toPersianDigits(raw) else raw
    }

    PildarCard(
        onClick = onEdit,
        borderColor = tag.color.copy(alpha = 0.48f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_entry_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = mood.color.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, mood.color.copy(alpha = 0.48f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(mood.color)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = mood.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "ویرایش خاطره",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "حذف خاطره",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (entry.content.isNotBlank()) {
                Text(
                    text = entry.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (voiceExists && entry.voiceFilePath != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = tag.color.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, tag.color.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onTogglePlay(entry.voiceFilePath) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(tag.color.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "توقف پخش" else "پخش یادداشت صوتی",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isPlaying) "در حال پخش یادداشت صوتی..." else "یادداشت صوتی",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formatDuration(entry.voiceDurationSeconds, usePersianDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = tag.color,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else if (!entry.voiceFilePath.isNullOrBlank()) {
                Text(
                    text = "فایل صوتی این یادداشت روی این دستگاه موجود نیست (فقط متن بازیابی شده است).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalEditorBottomSheet(
    context: Context,
    existingEntry: JournalEntryEntity?,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        title: String,
        content: String,
        moodKey: String,
        colorTag: String,
        createdAtMillis: Long,
        voiceFilePath: String?,
        voiceDurationSeconds: Int
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existingEntry) { mutableStateOf(existingEntry?.title.orEmpty()) }
    var content by remember(existingEntry) { mutableStateOf(existingEntry?.content.orEmpty()) }
    var moodKey by remember(existingEntry) { mutableStateOf(existingEntry?.moodKey ?: JournalMood.HAPPY.key) }
    var colorTag by remember(existingEntry) { mutableStateOf(existingEntry?.colorTag ?: JournalColorTag.ICE.key) }
    var voiceFilePath by remember(existingEntry) { mutableStateOf(existingEntry?.voiceFilePath) }
    var voiceDurationSeconds by remember(existingEntry) { mutableIntStateOf(existingEntry?.voiceDurationSeconds ?: 0) }
    val createdAtMillis by remember(existingEntry) {
        mutableLongStateOf(existingEntry?.createdAtMillis ?: System.currentTimeMillis())
    }

    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingTargetPath by remember { mutableStateOf<String?>(null) }
    var micError by remember { mutableStateOf<String?>(null) }

    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPreviewPlaying by remember { mutableStateOf(false) }

    fun stopPreview() {
        runCatching {
            previewPlayer?.stop()
            previewPlayer?.release()
        }
        previewPlayer = null
        isPreviewPlaying = false
    }

    fun startRecording() {
        stopPreview()
        micError = null
        runCatching {
            val dir = File(context.filesDir, "voice_notes").apply { if (!exists()) mkdirs() }
            val file = File(dir, "note_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            recordingTargetPath = file.absolutePath
            recordingSeconds = 0
            isRecording = true
        }.onFailure {
            micError = "امکان شروع ضبط صدا روی این دستگاه وجود ندارد."
            runCatching { recorder?.release() }
            recorder = null
            isRecording = false
        }
    }

    fun stopRecording(keepFile: Boolean) {
        val currentRecorder = recorder
        recorder = null
        isRecording = false
        val path = recordingTargetPath
        recordingTargetPath = null
        if (currentRecorder != null) {
            val stoppedOk = runCatching {
                currentRecorder.stop()
                true
            }.getOrDefault(false)
            runCatching { currentRecorder.release() }
            if (keepFile && stoppedOk && !path.isNullOrBlank() && File(path).exists()) {
                voiceFilePath = path
                voiceDurationSeconds = recordingSeconds.coerceAtLeast(1)
            } else if (!path.isNullOrBlank()) {
                runCatching { File(path).delete() }
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecording()
        } else {
            micError = "برای ضبط یادداشت صوتی، مجوز میکروفون لازم است."
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1_000L)
            recordingSeconds++
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopRecording(keepFile = false)
            stopPreview()
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            stopRecording(keepFile = false)
            stopPreview()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingEntry != null) "ویرایش خاطره" else "ثبت خاطره جدید",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان (مثلاً: عصر خوب کنار خانواده)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_title_input")
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("متن خاطره یا اتفاق مهم امروز...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_content_input")
            )

            Text(
                text = "حال‌وهوای امروز",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JournalMood.entries.forEach { mood ->
                    JournalMoodFilterChip(
                        label = mood.labelFa,
                        dotColor = mood.color,
                        selected = moodKey == mood.key,
                        onClick = { moodKey = mood.key }
                    )
                }
            }

            Text(
                text = "برچسب رنگی کارت",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JournalColorTag.entries.forEach { tag ->
                    val selected = colorTag == tag.key
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) tag.color.copy(alpha = 0.24f) else Color.Transparent,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, tag.color.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { colorTag = tag.key }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(tag.color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tag.labelFa, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Optional Voice Note Section
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "یادداشت صوتی (اختیاری)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (isRecording) {
                            Text(
                                text = "در حال ضبط ${formatDuration(recordingSeconds, usePersianDigits)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(visible = micError != null) {
                        Text(
                            text = micError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isRecording) {
                            Button(
                                onClick = { stopRecording(keepFile = true) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("stop_voice_record_button")
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("توقف و ذخیره صدا")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        startRecording()
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("start_voice_record_button")
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (voiceFilePath.isNullOrBlank()) "ضبط صدا" else "ضبط مجدد")
                            }
                        }

                        if (!isRecording && !voiceFilePath.isNullOrBlank() && File(voiceFilePath!!).exists()) {
                            OutlinedButton(
                                onClick = {
                                    if (isPreviewPlaying) {
                                        stopPreview()
                                    } else {
                                        runCatching {
                                            previewPlayer = MediaPlayer().apply {
                                                setDataSource(voiceFilePath!!)
                                                setOnCompletionListener { stopPreview() }
                                                prepare()
                                                start()
                                            }
                                            isPreviewPlaying = true
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isPreviewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPreviewPlaying) "توقف" else "پخش",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(formatDuration(voiceDurationSeconds, usePersianDigits))
                            }
                            IconButton(
                                onClick = {
                                    stopPreview()
                                    voiceFilePath = null
                                    voiceDurationSeconds = 0
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "حذف صدا",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (isRecording) stopRecording(keepFile = true)
                    stopPreview()
                    onSave(
                        existingEntry?.id ?: 0L,
                        title,
                        content,
                        moodKey,
                        colorTag,
                        createdAtMillis,
                        voiceFilePath,
                        voiceDurationSeconds
                    )
                },
                enabled = title.isNotBlank() || content.isNotBlank() || !voiceFilePath.isNullOrBlank() || isRecording,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_journal_entry_button")
            ) {
                Text(if (existingEntry != null) "ذخیره تغییرات" else "ثبت در دفتر خاطرات")
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun formatDuration(totalSeconds: Int, usePersianDigits: Boolean): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    val raw = "%02d:%02d".format(mins, secs)
    return if (usePersianDigits) PersianFormatters.toPersianDigits(raw) else raw
}
