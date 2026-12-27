package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.AppUpdateInfo
import com.example.core.AppUpdateManager
import com.example.core.AppUpdateUiState
import com.example.core.NotificationHelper
import com.example.core.PersianFormatters
import com.example.data.model.AppAccentPalette
import com.example.data.model.AppThemeMode
import com.example.data.model.IranianCities
import com.example.ui.components.BlendedCatPawBadge
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.PildarCard
import com.example.viewmodel.PildarUiState
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    state: PildarUiState,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetAccentPalette: (AppAccentPalette) -> Unit = {},
    onSetFunnyMessages: (Boolean) -> Unit,
    onPreviewFunnyMessage: () -> Unit,
    onSetShowRial: (Boolean) -> Unit,
    onSetUsePersianDigits: (Boolean) -> Unit,
    onSetHideBalances: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetBudgetAlerts: (Boolean) -> Unit,
    onSetGoalReminders: (Boolean) -> Unit,
    onSetRecurringReminders: (Boolean) -> Unit,
    onSetPriceAlerts: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onSelectCity: (String) -> Unit,
    onSaveAuthorizedPriceUrl: (String) -> Unit,
    onCreateBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onExportCsvReport: suspend () -> String,
    onResetAllData: () -> Unit,
    onCheckForUpdate: () -> Unit = {},
    onDownloadAndInstallUpdate: (AppUpdateInfo) -> Unit = {},
    onInstallDownloadedApk: (AppUpdateInfo, File) -> Unit = { _, _ -> },
    onOpenUpdateReleasePage: (String) -> Unit = {},
    onSaveUpdateGithubRepo: (String) -> Unit = {},
    onLoadReleaseHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = state.settings

    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showRepoConfigDialog by remember { mutableStateOf(false) }
    var showReleasesDialog by remember { mutableStateOf(false) }
    var providerUrlInput by remember(settings.authorizedPriceProviderUrl) {
        mutableStateOf(settings.authorizedPriceProviderUrl)
    }
    var repoInput by remember(settings.updateGithubRepo) {
        mutableStateOf(settings.updateGithubRepo.ifBlank { BuildConfig.UPDATE_GITHUB_REPO })
    }
    var localFeedback by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNotificationsEnabled(granted)
        localFeedback = if (granted) "دسترسی اعلان‌ها فعال شد" else "دسترسی اعلان در اندروید رد شد"
    }

    // SAF Backup JSON Creator (zero storage permission required)
    val backupJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = onCreateBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    localFeedback = "فایل پشتیبان با موفقیت ذخیره شد"
                } catch (e: Exception) {
                    localFeedback = "خطا در ذخیره فایل پشتیبان"
                }
            }
        }
    }

    // SAF Restore JSON Picker
    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }
                    if (!text.isNullOrBlank()) {
                        onRestoreBackupJson(text)
                    } else {
                        localFeedback = "فایل انتخاب‌شده خالی است"
                    }
                } catch (e: Exception) {
                    localFeedback = "خطا در خواندن فایل پشتیبان"
                }
            }
        }
    }

    // SAF CSV Report Exporter
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val csv = onExportCsvReport()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }
                    localFeedback = "گزارش CSV تراکنش‌ها با موفقیت صادر شد"
                } catch (e: Exception) {
                    localFeedback = "خطا در خروجی گرفتن گزارش"
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HediBrandPageHeader(
                title = "تنظیمات Hedi Bank",
                subtitle = "شخصی‌سازی ظاهر، واحد پول و پشتیبان‌گیری",
                badgeContent = { BlendedCatPawBadge(size = 44.dp, showCatEars = true) }
            )
            if (localFeedback != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = localFeedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Theme Settings & Accent Palette Personalization
        item {
            SettingsSectionCard(title = "ظاهر، تم و پالت رنگی", icon = Icons.Rounded.Palette) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.titleFa) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_${mode.name.lowercase()}")
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "انتخاب پالت رنگی اختصاصی برنامه",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppAccentPalette.entries.forEach { palette ->
                        val selected = settings.accentPalette == palette
                        Column(
                            modifier = Modifier
                                .width(82.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                )
                                .border(
                                    BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) Color(palette.primaryHex) else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSetAccentPalette(palette) }
                                .padding(vertical = 9.dp, horizontal = 4.dp)
                                .testTag("accent_palette_${palette.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(palette.primaryHex), Color(palette.secondaryHex))
                                        )
                                    )
                                    .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = palette.titleFa,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = palette.titleFa,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Funny Messages
        item {
            SettingsSectionCard(title = "پیام‌های طنز فارسی Hedi Bank", icon = Icons.Rounded.Mood) {
                SettingsSwitchRow(
                    title = "نمایش پیام‌های طنز هوشمند",
                    subtitle = "نمایش جملات شوخ و صمیمی متناسب با موجودی، هزینه‌ها و اهداف شما",
                    checked = settings.funnyMessagesEnabled,
                    onCheckedChange = onSetFunnyMessages,
                    testTag = "funny_messages_switch"
                )
                if (settings.funnyMessagesEnabled) {
                    OutlinedButton(
                        onClick = onPreviewFunnyMessage,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("نمایش یک پیام طنز در داشبورد")
                    }
                }
            }
        }

        // Currency & Privacy
        item {
            SettingsSectionCard(title = "واحد پول و حریم خصوصی", icon = Icons.Rounded.PrivacyTip) {
                SettingsSwitchRow(
                    title = "نمایش مبالغ به ریال (به‌جای تومان)",
                    subtitle = "محاسبات داخلی به تومان ذخیره می‌شود و نمایش به ریال (×۱۰) تغییر می‌کند",
                    checked = settings.showRialInsteadOfToman,
                    onCheckedChange = onSetShowRial
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    title = "استفاده از ارقام فارسی (۰ تا ۹)",
                    subtitle = "نمایش تمام اعداد و تاریخ‌های شمسی با ارقام فارسی",
                    checked = settings.usePersianDigits,
                    onCheckedChange = onSetUsePersianDigits
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    title = "حالت مخفی‌سازی موجودی‌ها",
                    subtitle = "جایگزینی مبالغ با نقطه (••••••) برای حفظ حریم خصوصی در جمع",
                    checked = settings.hideBalances,
                    onCheckedChange = onSetHideBalances
                )
            }
        }

        // Notifications & Reminders
        item {
            SettingsSectionCard(title = "اعلان‌ها و یادآورها", icon = Icons.Rounded.Notifications) {
                SettingsSwitchRow(
                    title = "فعال‌سازی اعلان‌های اندروید",
                    subtitle = "با رعایت کامل مجوزهای سیستم‌عامل اندروید",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSetNotificationsEnabled(wantEnable)
                        }
                    }
                )
                if (settings.notificationsEnabled) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsSwitchRow(
                        title = "هشدار سقف بودجه",
                        subtitle = "اعلان هنگام رسیدن به ۸۰٪ یا عبور از سقف بودجه ماهانه",
                        checked = settings.budgetAlertsEnabled,
                        onCheckedChange = onSetBudgetAlerts
                    )
                    SettingsSwitchRow(
                        title = "یادآور اهداف مالی",
                        subtitle = "اعلان نزدیک شدن به تاریخ هدف و جشن تکمیل هدف",
                        checked = settings.goalRemindersEnabled,
                        onCheckedChange = onSetGoalReminders
                    )
                    SettingsSwitchRow(
                        title = "یادآور تراکنش‌های دوره‌ای",
                        subtitle = "اعلان هنگام سررسید قبوض و پرداخت‌های زمان‌بندی‌شده",
                        checked = settings.recurringRemindersEnabled,
                        onCheckedChange = onSetRecurringReminders
                    )
                    SettingsSwitchRow(
                        title = "هشدار تغییر قیمت کالاهای دنبال‌شده",
                        subtitle = "اعلان هنگام تغییر قیمت کالای دنبال‌شده در کاوشگر قیمت",
                        checked = settings.priceAlertsEnabled,
                        onCheckedChange = onSetPriceAlerts
                    )
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ارسال اعلان آزمایشی")
                    }
                }
            }
        }

        // Price Explorer & City Configuration
        item {
            SettingsSectionCard(title = "تنظیمات کاوشگر قیمت کالا", icon = Icons.Rounded.Storefront) {
                Text(
                    text = "شهر پیش‌فرض برای برآورد منطقه‌ای:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IranianCities.all.forEach { city ->
                        FilterChip(
                            selected = settings.selectedCity == city,
                            onClick = { onSelectCity(city) },
                            label = { Text(city) }
                        )
                    }
                }
                OutlinedTextField(
                    value = providerUrlInput,
                    onValueChange = { providerUrlInput = it },
                    label = { Text("آدرس سرویس‌دهنده قیمت مجاز (اختیاری - HTTPS)") },
                    placeholder = { Text("https://your-authorized-backend.example/prices.json") },
                    supportingText = {
                        Text("پیلدار بدون مجوز، وب‌سایت‌ها را اسکرپ نمی‌کند. در صورت داشتن سرور مجاز متصل به ترب یا ایمالز، آدرس JSON آن را اینجا وارد کنید.")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSaveAuthorizedPriceUrl(providerUrlInput) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ذخیره آدرس سرویس‌دهنده")
                }
            }
        }

        // Backup, Restore & Export Reports
        item {
            SettingsSectionCard(title = "پشتیبان‌گیری، بازیابی و خروجی گزارش", icon = Icons.Rounded.Backup) {
                Text(
                    text = "تمام اطلاعات مالی شما به‌صورت آفلاین روی همین گوشی ذخیره می‌شود و بدون اجازه شما به هیچ سروری ارسال نمی‌گردد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { backupJsonLauncher.launch("pildar_backup.json") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_json_button")
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("پشتیبان JSON", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("restore_json_button")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بازیابی JSON", style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedButton(
                    onClick = { exportCsvLauncher.launch("pildar_report.csv") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("خروجی گزارش تراکنش‌ها (CSV اکسل)")
                }
            }
        }

        // Reset & About
        item {
            SettingsSectionCard(title = "مدیریت داده‌ها و درباره Hedi Bank", icon = Icons.Rounded.Info) {
                OutlinedButton(
                    onClick = { showAboutDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("درباره Hedi Bank")
                }
                Button(
                    onClick = { showResetConfirmDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_data_button")
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بازنشانی کامل اطلاعات برنامه")
                }
            }
        }

        // App Version & In-App Self-Updater (Private GitHub Releases)
        item {
            val effectiveRepo = AppUpdateManager.resolveEffectiveRepo(settings.updateGithubRepo)
            val versionLabel = PersianFormatters.formatDigits(BuildConfig.VERSION_NAME, settings.usePersianDigits)
            val buildLabel = PersianFormatters.formatDigits(BuildConfig.VERSION_CODE.toString(), settings.usePersianDigits)
            val uState = state.updateState

            SettingsSectionCard(title = "نسخه و به‌روزرسانی برنامه", icon = Icons.Rounded.SystemUpdate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "نسخه فعلی: $versionLabel (ساخت $buildLabel)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (effectiveRepo.isNotEmpty()) "منبع آپدیت: $effectiveRepo" else "منبع آپدیت هنوز تنظیم نشده",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    when (uState) {
                        is AppUpdateUiState.UpdateAvailable -> {
                            Text(
                                text = "آپدیت جدید!",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is AppUpdateUiState.UpToDate -> {
                            Text(
                                text = "به‌روز است",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        else -> Unit
                    }
                }

                when (uState) {
                    is AppUpdateUiState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("در حال بررسی نسخه جدید...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is AppUpdateUiState.UpdateAvailable -> {
                        if (uState.info.releaseNotes.isNotBlank()) {
                            Text(
                                text = uState.info.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onDownloadAndInstallUpdate(uState.info) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("download_install_update_button")
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("آپدیت به نسخه ${uState.info.versionName}")
                        }
                        if (uState.info.releasePageUrl.isNotBlank()) {
                            TextButton(
                                onClick = { onOpenUpdateReleasePage(uState.info.releasePageUrl) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("باز کردن صفحه دانلود در مرورگر", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    is AppUpdateUiState.Downloading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "در حال دانلود نسخه ${uState.info.versionName} (${PersianFormatters.formatDigits(uState.progressPercent.toString(), settings.usePersianDigits)}٪)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            LinearProgressIndicator(
                                progress = { (uState.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }
                    is AppUpdateUiState.ReadyToInstall -> {
                        Button(
                            onClick = { onInstallDownloadedApk(uState.info, uState.apkFile) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("install_downloaded_update_button")
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نصب نسخه ${uState.info.versionName}")
                        }
                    }
                    is AppUpdateUiState.Error -> {
                        Text(
                            text = uState.messageFa,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    is AppUpdateUiState.NotConfigured -> {
                        Text(
                            text = "برای بررسی خودکار آپدیت، یک‌بار پروژه را از GitHub Actions بیلد کنید یا آدرس ریپو را دستی وارد کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> Unit
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCheckForUpdate,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("check_update_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بررسی آپدیت", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            repoInput = settings.updateGithubRepo.ifBlank { BuildConfig.UPDATE_GITHUB_REPO }
                            showRepoConfigDialog = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("configure_update_repo_button")
                    ) {
                        Text("تنظیم ریپو", style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedButton(
                    onClick = {
                        showReleasesDialog = true
                        onLoadReleaseHistory()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_releases_history_button")
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تاریخچه نسخه‌ها (Releases)", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("بازنشانی کامل اطلاعات پیلدار؟") },
            text = {
                Text("تمام تراکنش‌ها، بودجه‌ها، اهداف مالی و برنامه‌های دوره‌ای پاک می‌شوند و قابل بازگشت نیستند (مگر اینکه قبلاً فایل پشتیبان گرفته باشید). آیا مطمئن هستید؟")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reset_data_button")
                ) {
                    Text("بله، همه را پاک کن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) { Text("انصراف") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("درباره Hedi Bank") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "«Hedi Bank؛ پولاتو جمع کن، قبل از اینکه جمع‌ت کنن!»",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "نسخه ${PersianFormatters.formatDigits(BuildConfig.VERSION_NAME, settings.usePersianDigits)} — اپلیکیشن مدیریت مالی شخصی و دفتر یادداشت و چک‌لیست با تقویم هجری شمسی، واحد تومان، نمودارهای تعاملی، بودجه‌بندی هوشمند، اهداف پس‌انداز و کاوشگر قیمت کالا.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "حریم خصوصی: تمام داده‌های مالی شما در پایگاه‌داده محلی دستگاه نگهداری می‌شود و بدون رضایت شما ارسال نمی‌گردد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showAboutDialog = false }) { Text("عالی") }
            }
        )
    }

    if (showRepoConfigDialog) {
        AlertDialog(
            onDismissRequest = { showRepoConfigDialog = false },
            title = { Text("آدرس ریپوی GitHub آپدیت") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اگر خروجی Release را از GitHub Actions می‌سازید این مقدار خودکار پر می‌شود؛ برای تغییر یا تنظیم دستی، نام ریپو را به شکل username/repo وارد کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        singleLine = true,
                        label = { Text("مثال: username/hedi-bank") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_repo_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRepoConfigDialog = false
                        onSaveUpdateGithubRepo(repoInput)
                    },
                    modifier = Modifier.testTag("save_update_repo_button")
                ) {
                    Text("ذخیره و بررسی")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRepoConfigDialog = false }) { Text("انصراف") }
            }
        )
    }

    if (showReleasesDialog) {
        AlertDialog(
            onDismissRequest = { showReleasesDialog = false },
            title = { Text("تاریخچه نسخه‌ها (Releases)") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.isLoadingReleaseHistory) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("در حال دریافت لیست نسخه‌ها...", style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (!state.releaseHistoryError.isNullOrBlank()) {
                        Text(
                            text = state.releaseHistoryError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (state.releaseHistory.isEmpty()) {
                        Text(
                            text = "هنوز هیچ نسخه منتشرشده‌ای در بخش Releases پیدا نشد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.releaseHistory.size) { index ->
                                val rel = state.releaseHistory[index]
                                val isCurrent = rel.versionName == BuildConfig.VERSION_NAME
                                val isLatest = index == 0
                                val sizeMb = if (rel.apkSizeBytes > 0L) {
                                    "%.1f MB".format(rel.apkSizeBytes / (1024.0 * 1024.0))
                                } else ""
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isLatest) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isLatest) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = rel.tagName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val badgeText = when {
                                            isLatest && isCurrent -> "آخرین • نصب‌شده"
                                            isLatest -> "جدیدترین"
                                            isCurrent -> "نصب‌شده"
                                            else -> "آرشیو"
                                        }
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLatest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val meta = listOf(rel.publishedAt, sizeMb).filter { it.isNotBlank() }.joinToString(" • ")
                                    if (meta.isNotBlank()) {
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (rel.releaseNotes.isNotBlank()) {
                                        Text(
                                            text = rel.releaseNotes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (rel.apkDownloadUrl.isNotBlank()) {
                                            TextButton(
                                                onClick = {
                                                    showReleasesDialog = false
                                                    onDownloadAndInstallUpdate(rel)
                                                }
                                            ) {
                                                Text("دانلود و نصب", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        if (rel.releasePageUrl.isNotBlank()) {
                                            TextButton(onClick = { onOpenUpdateReleasePage(rel.releasePageUrl) }) {
                                                Text("مشاهده در گیت‌هاب", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onLoadReleaseHistory) { Text("بروزرسانی لیست") }
            },
            dismissButton = {
                Button(onClick = { showReleasesDialog = false }) { Text("بستن") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    PildarCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
