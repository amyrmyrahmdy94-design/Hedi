package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import com.example.ui.components.BlendedCatPawBadge
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.HediBrandPageHeader
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.PildarCard
import com.example.ui.theme.LocalPildarColors
import com.example.viewmodel.PildarUiState

private enum class TransactionSortOrder(val labelFa: String) {
    NEWEST("جدیدترین"),
    OLDEST("قدیمی‌ترین"),
    HIGHEST("بیشترین مبلغ"),
    LOWEST("کمترین مبلغ")
}

private enum class DateFilterMode(val labelFa: String) {
    ALL("همه تاریخ‌ها"),
    TODAY("امروز"),
    WEEK("این هفته"),
    MONTH("این ماه"),
    CUSTOM("بازه دلخواه")
}

@Composable
fun TransactionsScreen(
    state: PildarUiState,
    onAddNew: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onAddRecurring: (TransactionType, Long, String, String, String, Int, Long) -> Unit,
    onExecuteRecurring: (RecurringTransactionEntity) -> Unit,
    onDeleteRecurring: (RecurringTransactionEntity) -> Unit,
    onOpenCalendar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }
    var selectedCategory by remember { mutableStateOf<TransactionCategory?>(null) }
    var dateFilter by remember { mutableStateOf(DateFilterMode.ALL) }
    var customStartMillis by remember { mutableStateOf<Long?>(null) }
    var customEndMillis by remember { mutableStateOf<Long?>(null) }
    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }
    var sortOrder by remember { mutableStateOf(TransactionSortOrder.NEWEST) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var inspectedTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var showRecurringDialog by remember { mutableStateOf(false) }

    val filteredTransactions = remember(
        state.transactions, searchQuery, selectedType, selectedCategory,
        dateFilter, customStartMillis, customEndMillis, sortOrder
    ) {
        val now = System.currentTimeMillis()
        val today = PersianCalendar.toJalali(now)
        val range = when (dateFilter) {
            DateFilterMode.ALL -> null
            DateFilterMode.TODAY -> PersianCalendar.startOfDayMillis(now) to PersianCalendar.endOfDayMillis(now)
            DateFilterMode.WEEK -> PersianCalendar.startOfPersianWeekMillis(now) to PersianCalendar.endOfPersianWeekMillis(now)
            DateFilterMode.MONTH -> PersianCalendar.startOfJalaliMonthMillis(today) to PersianCalendar.endOfJalaliMonthMillis(today)
            DateFilterMode.CUSTOM -> {
                val s = customStartMillis ?: PersianCalendar.startOfJalaliMonthMillis(today)
                val e = customEndMillis ?: PersianCalendar.endOfDayMillis(now)
                PersianCalendar.startOfDayMillis(minOf(s, e)) to PersianCalendar.endOfDayMillis(maxOf(s, e))
            }
        }
        val q = searchQuery.trim().lowercase()

        val filtered = state.transactions.filter { tx ->
            val matchType = selectedType == null || tx.type == selectedType?.name
            val matchCategory = selectedCategory == null || tx.categoryKey == selectedCategory?.key
            val matchDate = range == null || tx.timestampMillis in range.first..range.second
            val catTitle = TransactionCategory.fromKey(tx.categoryKey).titleFa
            val matchQuery = q.isEmpty() ||
                tx.title.lowercase().contains(q) ||
                tx.description.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q) ||
                catTitle.contains(q)
            matchType && matchCategory && matchDate && matchQuery
        }

        when (sortOrder) {
            TransactionSortOrder.NEWEST -> filtered.sortedByDescending { it.timestampMillis }
            TransactionSortOrder.OLDEST -> filtered.sortedBy { it.timestampMillis }
            TransactionSortOrder.HIGHEST -> filtered.sortedByDescending { it.amountToman }
            TransactionSortOrder.LOWEST -> filtered.sortedBy { it.amountToman }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("transactions_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Unified Hedi Bank Top Brand Header + Recurring Button + Sort
            item {
                HediBrandPageHeader(
                    title = "تاریخچه تراکنش‌ها",
                    subtitle = "مدیریت و جستجوی هوشمند تراکنش‌ها",
                    badgeContent = { BlendedCatPawBadge(size = 44.dp, showCatEars = true) },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { showRecurringDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("open_recurring_button")
                            ) {
                                Icon(Icons.Rounded.Repeat, contentDescription = "تراکنش‌های دوره‌ای", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("دوره‌ای (${PersianFormatters.formatDigits(state.recurringItems.size.toString(), settings.usePersianDigits)})", style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = onOpenCalendar,
                                modifier = Modifier.testTag("transactions_open_calendar_button")
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = "نمای تقویم شمسی",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { sortMenuExpanded = true },
                                    modifier = Modifier.testTag("sort_transactions_button")
                                ) {
                                    Icon(Icons.Rounded.Sort, contentDescription = "مرتب‌سازی")
                                }
                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false }
                                ) {
                                    TransactionSortOrder.entries.forEach { order ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = order.labelFa,
                                                    fontWeight = if (sortOrder == order) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (sortOrder == order) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                sortOrder = order
                                                sortMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transaction_search_input"),
                    placeholder = { Text("جستجو در عنوان، توضیحات یا دسته‌بندی...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "جستجو") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Type Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("همه") }
                    )
                    TransactionType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = if (selectedType == t) null else t },
                            label = { Text(t.titleFa) }
                        )
                    }
                }
            }

            // Date Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateFilterMode.entries.forEach { mode ->
                        FilterChip(
                            selected = dateFilter == mode,
                            onClick = {
                                dateFilter = mode
                                if (mode == DateFilterMode.CUSTOM && customStartMillis == null) {
                                    pickingStartDate = true
                                }
                            },
                            label = { Text(mode.labelFa) }
                        )
                    }
                }

                if (dateFilter == DateFilterMode.CUSTOM) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val startLbl = customStartMillis?.let {
                            PersianCalendar.toJalali(it).formatShort(settings.usePersianDigits)
                        } ?: "شروع"
                        val endLbl = customEndMillis?.let {
                            PersianCalendar.toJalali(it).formatShort(settings.usePersianDigits)
                        } ?: "پایان"
                        OutlinedButton(onClick = { pickingStartDate = true }, modifier = Modifier.weight(1f)) {
                            Text("از: $startLbl", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { pickingEndDate = true }, modifier = Modifier.weight(1f)) {
                            Text("تا: $endLbl", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                val cats = remember(selectedType) {
                    when (selectedType) {
                        TransactionType.INCOME -> TransactionCategory.incomeCategories
                        TransactionType.EXPENSE -> TransactionCategory.expenseCategories
                        TransactionType.TRANSFER -> listOf(TransactionCategory.TRANSFER_INTERNAL)
                        null -> TransactionCategory.expenseCategories + TransactionCategory.incomeCategories
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه دسته‌ها") }
                    )
                    cats.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.titleFa) }
                        )
                    }
                }
            }

            // Filtered Count & Active Sort Label
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${PersianFormatters.formatDigits(filteredTransactions.size.toString(), settings.usePersianDigits)} تراکنش یافت شد",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "مرتب‌سازی: ${sortOrder.labelFa}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    PildarCard(modifier = Modifier.fillMaxWidth()) {
                        EmptyStateBox(
                            title = "تراکنشی مطابق فیلتر یافت نشد",
                            subtitle = "فیلترها را تغییر دهید یا تراکنش جدیدی اضافه کنید.",
                            actionLabel = "ثبت تراکنش جدید",
                            onActionClick = onAddNew
                        )
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionRowCard(
                        tx = tx,
                        showRial = settings.showRialInsteadOfToman,
                        usePersianDigits = settings.usePersianDigits,
                        hideBalances = settings.hideBalances,
                        onClick = { inspectedTx = tx }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddNew,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_transaction_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "افزودن تراکنش")
        }
    }

    // Transaction Detail Dialog (View, Edit, Delete)
    inspectedTx?.let { tx ->
        TransactionDetailDialog(
            tx = tx,
            showRial = settings.showRialInsteadOfToman,
            usePersianDigits = settings.usePersianDigits,
            hideBalances = settings.hideBalances,
            onDismiss = { inspectedTx = null },
            onEdit = {
                inspectedTx = null
                onEditTransaction(tx)
            },
            onDelete = {
                inspectedTx = null
                onDeleteTransaction(tx)
            }
        )
    }

    if (pickingStartDate) {
        JalaliDatePickerDialog(
            initialDate = PersianCalendar.toJalali(customStartMillis ?: System.currentTimeMillis()),
            title = "تاریخ شروع بازه",
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { pickingStartDate = false },
            onConfirm = {
                customStartMillis = PersianCalendar.toEpochMillis(it, 0, 0)
                pickingStartDate = false
            }
        )
    }

    if (pickingEndDate) {
        JalaliDatePickerDialog(
            initialDate = PersianCalendar.toJalali(customEndMillis ?: System.currentTimeMillis()),
            title = "تاریخ پایان بازه",
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { pickingEndDate = false },
            onConfirm = {
                customEndMillis = PersianCalendar.toEpochMillis(it, 23, 59)
                pickingEndDate = false
            }
        )
    }

    if (showRecurringDialog) {
        RecurringTransactionsDialog(
            items = state.recurringItems,
            showRial = settings.showRialInsteadOfToman,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { showRecurringDialog = false },
            onAdd = onAddRecurring,
            onExecute = onExecuteRecurring,
            onDelete = onDeleteRecurring
        )
    }
}

@Composable
private fun TransactionDetailDialog(
    tx: TransactionEntity,
    showRial: Boolean,
    usePersianDigits: Boolean,
    hideBalances: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val category = TransactionCategory.fromKey(tx.categoryKey)
    val type = TransactionType.fromName(tx.type)
    val payment = PaymentMethod.fromName(tx.paymentMethod)
    val pildarColors = LocalPildarColors.current
    var confirmDelete by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = tx.title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = PersianFormatters.formatCurrency(
                        tx.amountToman,
                        showRial = showRial,
                        hideAmount = hideBalances,
                        usePersianDigits = usePersianDigits
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = when (type) {
                        TransactionType.INCOME -> pildarColors.income
                        TransactionType.EXPENSE -> pildarColors.expense
                        TransactionType.TRANSFER -> MaterialTheme.colorScheme.primary
                    }
                )
                DetailLine("نوع تراکنش", type.titleFa)
                DetailLine("دسته‌بندی", category.titleFa)
                DetailLine("تاریخ شمسی", PersianCalendar.formatFullWithWeekday(tx.timestampMillis, usePersianDigits))
                if (tx.timeText.isNotBlank()) {
                    DetailLine("ساعت", if (usePersianDigits) PersianFormatters.toPersianDigits(tx.timeText) else tx.timeText)
                }
                DetailLine("روش پرداخت", payment.titleFa)
                if (tx.description.isNotBlank()) DetailLine("توضیحات", tx.description)
                if (tx.notes.isNotBlank()) DetailLine("یادداشت", tx.notes)

                if (confirmDelete) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = "آیا از حذف این تراکنش مطمئن هستید؟ موجودی و نمودارها بلافاصله اصلاح می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (confirmDelete) {
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_tx_button")
                ) {
                    Text("تأیید حذف")
                }
            } else {
                Button(onClick = onEdit, modifier = Modifier.testTag("edit_tx_button")) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ویرایش")
                }
            }
        },
        dismissButton = {
            Row {
                if (!confirmDelete) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        modifier = Modifier.testTag("delete_tx_button")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حذف", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("بستن")
                }
            }
        }
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$label:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun RecurringTransactionsDialog(
    items: List<RecurringTransactionEntity>,
    showRial: Boolean,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onAdd: (TransactionType, Long, String, String, String, Int, Long) -> Unit,
    onExecute: (RecurringTransactionEntity) -> Unit,
    onDelete: (RecurringTransactionEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var intervalDays by remember { mutableStateOf("30") }
    var selectedCategory by remember { mutableStateOf(TransactionCategory.BILLS) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تراکنش‌های دوره‌ای و یادآورها", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = {
                            type = TransactionType.EXPENSE
                            selectedCategory = TransactionCategory.BILLS
                        },
                        label = { Text("هزینه دوره‌ای") }
                    )
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = {
                            type = TransactionType.INCOME
                            selectedCategory = TransactionCategory.SALARY
                        },
                        label = { Text("درآمد دوره‌ای") }
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان (مثلاً اجاره یا حقوق)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("مبلغ (تومان)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = intervalDays,
                        onValueChange = { intervalDays = it },
                        label = { Text("هر چند روز") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        val amt = PersianFormatters.parseTomanAmount(amountText) ?: 0L
                        val days = PersianFormatters.toEnglishDigits(intervalDays).toIntOrNull() ?: 30
                        if (title.isNotBlank() && amt > 0L) {
                            onAdd(
                                type,
                                amt,
                                title,
                                selectedCategory.key,
                                PaymentMethod.BANK_CARD.name,
                                days,
                                PersianCalendar.addDays(System.currentTimeMillis(), days)
                            )
                            title = ""
                            amountText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("افزودن به برنامه دوره‌ای")
                }

                if (items.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items.forEach { rec ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.title, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            "${PersianFormatters.formatCurrency(rec.amountToman, showRial, usePersianDigits = usePersianDigits)} • سررسید: ${PersianCalendar.toJalali(rec.nextDueMillis).formatShort(usePersianDigits)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onExecute(rec) }) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "ثبت اکنون", tint = MaterialTheme.colorScheme.secondary)
                                    }
                                    IconButton(onClick = { onDelete(rec) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن") }
        }
    )
}
