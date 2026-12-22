package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.FinancialGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import com.example.ui.components.JalaliDatePickerDialog
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    initialType: TransactionType,
    initialAmountToman: Long? = null,
    initialTimestampMillis: Long? = null,
    editingTransaction: TransactionEntity?,
    goals: List<FinancialGoalEntity>,
    usePersianDigits: Boolean,
    showRial: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        type: TransactionType,
        amountToman: Long,
        title: String,
        description: String,
        categoryKey: String,
        timestampMillis: Long,
        timeText: String,
        paymentMethod: String,
        notes: String,
        relatedGoalId: Long?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember {
        mutableStateOf(editingTransaction?.let { TransactionType.fromName(it.type) } ?: initialType)
    }
    var amountInput by remember {
        mutableStateOf(
            editingTransaction?.amountToman?.toString()
                ?: initialAmountToman?.takeIf { it > 0L }?.toString()
                ?: ""
        )
    }
    var titleInput by remember { mutableStateOf(editingTransaction?.title ?: "") }
    var descriptionInput by remember { mutableStateOf(editingTransaction?.description ?: "") }
    var notesInput by remember { mutableStateOf(editingTransaction?.notes ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            editingTransaction?.let { TransactionCategory.fromKey(it.categoryKey) }
                ?: TransactionCategory.forType(selectedType).first()
        )
    }
    var selectedJalaliDate by remember {
        mutableStateOf(
            PersianCalendar.toJalali(
                editingTransaction?.timestampMillis ?: initialTimestampMillis ?: System.currentTimeMillis()
            )
        )
    }
    var timeInput by remember {
        mutableStateOf(
            editingTransaction?.timeText ?: run {
                val cal = Calendar.getInstance()
                "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
            }
        )
    }
    var selectedPayment by remember {
        mutableStateOf(
            editingTransaction?.let { PaymentMethod.fromName(it.paymentMethod) } ?: PaymentMethod.BANK_CARD
        )
    }
    var selectedGoalId by remember { mutableStateOf(editingTransaction?.relatedGoalId) }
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
                text = if (editingTransaction != null) "ویرایش تراکنش" else "ثبت تراکنش جدید",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Type Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionType.entries.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = {
                            selectedType = t
                            selectedCategory = TransactionCategory.forType(t).first()
                            if (t != TransactionType.TRANSFER) selectedGoalId = null
                        },
                        label = { Text(t.titleFa) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Amount Input (Toman)
            val parsedAmount = PersianFormatters.parseTomanAmount(amountInput)
            OutlinedTextField(
                value = amountInput,
                onValueChange = { raw ->
                    amountInput = PersianFormatters.toEnglishDigits(raw).filter { it.isDigit() }
                    validationError = null
                },
                label = { Text("مبلغ (به تومان)") },
                placeholder = { Text("مثلاً 250000") },
                supportingText = {
                    if (parsedAmount != null && parsedAmount > 0L) {
                        Text(
                            text = PersianFormatters.formatCurrency(
                                parsedAmount,
                                showRial = showRial,
                                usePersianDigits = usePersianDigits
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            // Quick amount preset chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(100_000L, 500_000L, 1_000_000L, 5_000_000L).forEach { preset ->
                    FilterChip(
                        selected = parsedAmount == preset,
                        onClick = { amountInput = preset.toString() },
                        label = {
                            Text(
                                PersianFormatters.formatCompactCurrency(preset, showRial = false, usePersianDigits = usePersianDigits) + " تومان",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }

            // Title
            OutlinedTextField(
                value = titleInput,
                onValueChange = {
                    titleInput = it
                    validationError = null
                },
                label = { Text("عنوان تراکنش") },
                placeholder = {
                    Text(
                        when (selectedType) {
                            TransactionType.INCOME -> "مثلاً حقوق ماهانه یا فروش پروژه"
                            TransactionType.EXPENSE -> "مثلاً خرید سوپرمارکت یا کافه"
                            TransactionType.TRANSFER -> "مثلاً انتقال به پس‌انداز"
                        }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input")
            )

            // Categories
            Text(
                text = "دسته‌بندی",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionCategory.forType(selectedType).forEach { cat ->
                    val isSel = selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) cat.color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = if (isSel) 1.5.dp else 1.dp,
                            color = if (isSel) cat.color else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.clickable { selectedCategory = cat }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(cat.icon, contentDescription = null, tint = cat.color, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = cat.titleFa,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Optional Goal Allocation when type is TRANSFER
            if (selectedType == TransactionType.TRANSFER && goals.any { !it.isCompleted }) {
                Text(
                    text = "واریز به هدف مالی (اختیاری)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedGoalId == null,
                        onClick = { selectedGoalId = null },
                        label = { Text("انتقال عادی بین حساب‌ها") }
                    )
                    goals.filter { !it.isCompleted }.forEach { goal ->
                        FilterChip(
                            selected = selectedGoalId == goal.id,
                            onClick = { selectedGoalId = goal.id },
                            label = { Text(goal.title) }
                        )
                    }
                }
            }

            // Persian Date & Optional Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp)
                        .testTag("tx_date_picker_button")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(selectedJalaliDate.formatFull(usePersianDigits), style = MaterialTheme.typography.labelMedium)
                }

                OutlinedTextField(
                    value = timeInput,
                    onValueChange = { timeInput = it },
                    label = { Text("ساعت (اختیاری)") },
                    leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Payment Method
            Text(
                text = "روش پرداخت",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMethod.entries.forEach { method ->
                    FilterChip(
                        selected = selectedPayment == method,
                        onClick = { selectedPayment = method },
                        label = { Text(method.titleFa) }
                    )
                }
            }

            // Description & Notes
            OutlinedTextField(
                value = descriptionInput,
                onValueChange = { descriptionInput = it },
                label = { Text("توضیحات (اختیاری)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notesInput,
                onValueChange = { notesInput = it },
                label = { Text("یادداشت شخصی (اختیاری)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val amount = PersianFormatters.parseTomanAmount(amountInput)
                    if (amount == null || amount <= 0L) {
                        validationError = "لطفاً مبلغ معتبر به تومان وارد کنید."
                        return@Button
                    }
                    val cleanTitle = titleInput.trim().ifBlank { selectedCategory.titleFa }
                    val timeParts = PersianFormatters.toEnglishDigits(timeInput).split(":")
                    val hour = timeParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 12
                    val minute = timeParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    val ts = PersianCalendar.toEpochMillis(selectedJalaliDate, hour, minute)

                    onSave(
                        editingTransaction?.id ?: 0L,
                        selectedType,
                        amount,
                        cleanTitle,
                        descriptionInput,
                        selectedCategory.key,
                        ts,
                        timeInput,
                        selectedPayment.name,
                        notesInput,
                        selectedGoalId
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button")
            ) {
                Text(
                    text = if (editingTransaction != null) "ذخیره تغییرات" else "ثبت تراکنش",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = selectedJalaliDate,
            title = "انتخاب تاریخ تراکنش (شمسی)",
            usePersianDigits = usePersianDigits,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                selectedJalaliDate = it
                showDatePicker = false
            }
        )
    }
}
