package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.PersianFormatters
import com.example.core.ProCalculatorEngine
import com.example.data.model.TransactionType
import com.example.ui.components.PildarCard
import com.example.ui.theme.LocalPildarColors

private enum class FinancialToolTab(val labelFa: String) {
    LOAN("اقساط وام"),
    DISCOUNT_VAT("تخفیف و مالیات"),
    SAVINGS("سود سپرده"),
    BILL_SPLIT("تقسیم دُنگ")
}

@Composable
fun FinancialCalculatorToolsPanel(
    showRial: Boolean,
    usePersianDigits: Boolean,
    onCreateTransactionFromAmount: (TransactionType, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTool by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FinancialToolTab.entries.forEachIndexed { idx, tab ->
                FilterChip(
                    selected = selectedTool == idx,
                    onClick = { selectedTool = idx },
                    label = { Text(tab.labelFa, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        when (FinancialToolTab.entries[selectedTool]) {
            FinancialToolTab.LOAN -> LoanCalculatorCard(showRial, usePersianDigits, onCreateTransactionFromAmount)
            FinancialToolTab.DISCOUNT_VAT -> DiscountTaxCalculatorCard(showRial, usePersianDigits, onCreateTransactionFromAmount)
            FinancialToolTab.SAVINGS -> CompoundSavingsCalculatorCard(showRial, usePersianDigits, onCreateTransactionFromAmount)
            FinancialToolTab.BILL_SPLIT -> BillSplitCalculatorCard(showRial, usePersianDigits, onCreateTransactionFromAmount)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun LoanCalculatorCard(
    showRial: Boolean,
    usePersianDigits: Boolean,
    onCreateTransaction: (TransactionType, Long) -> Unit
) {
    val pildarColors = LocalPildarColors.current
    var principalText by remember { mutableStateOf("50000000") }
    var rateText by remember { mutableStateOf("23") }
    var monthsText by remember { mutableStateOf("24") }

    val principal = PersianFormatters.parseTomanAmount(principalText) ?: 0L
    val rate = PersianFormatters.toEnglishDigits(rateText).toDoubleOrNull() ?: 0.0
    val months = (PersianFormatters.toEnglishDigits(monthsText).toIntOrNull() ?: 1).coerceIn(1, 360)
    val result = remember(principal, rate, months) {
        ProCalculatorEngine.calculateLoan(principal, rate, months)
    }

    PildarCard(modifier = Modifier.fillMaxWidth().testTag("fin_tool_loan")) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("محاسبه‌گر اقساط وام بانکی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            NumericField(principalText, { principalText = filterDigits(it) }, "مبلغ وام (تومان)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DecimalField(rateText, { rateText = filterDecimal(it) }, "نرخ سود سالانه (%)", Modifier.weight(1f))
                NumericField(monthsText, { monthsText = filterDigits(it) }, "تعداد اقساط (ماه)", Modifier.weight(1f))
            }

            ResultMetricRow(
                label = "قسط ماهانه",
                value = PersianFormatters.formatCurrency(result.monthlyPaymentToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.primary
            )
            ResultMetricRow(
                label = "کل سود پرداختی",
                value = PersianFormatters.formatCurrency(result.totalInterestToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = pildarColors.expense
            )
            ResultMetricRow(
                label = "مجموع بازپرداخت",
                value = PersianFormatters.formatCurrency(result.totalPaymentToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.onSurface
            )

            LinearProgressIndicator(
                progress = { (1f - result.interestRatio).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = pildarColors.income,
                trackColor = pildarColors.expense.copy(alpha = 0.45f),
                strokeCap = StrokeCap.Round
            )

            Button(
                onClick = { onCreateTransaction(TransactionType.EXPENSE, result.monthlyPaymentToman) },
                enabled = result.monthlyPaymentToman > 0L,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ثبت مبلغ قسط ماهانه به عنوان هزینه")
            }
        }
    }
}

@Composable
private fun DiscountTaxCalculatorCard(
    showRial: Boolean,
    usePersianDigits: Boolean,
    onCreateTransaction: (TransactionType, Long) -> Unit
) {
    val pildarColors = LocalPildarColors.current
    var priceText by remember { mutableStateOf("2500000") }
    var discountText by remember { mutableStateOf("15") }
    var vatText by remember { mutableStateOf("10") }

    val price = PersianFormatters.parseTomanAmount(priceText) ?: 0L
    val discount = PersianFormatters.toEnglishDigits(discountText).toDoubleOrNull() ?: 0.0
    val vat = PersianFormatters.toEnglishDigits(vatText).toDoubleOrNull() ?: 0.0
    val result = remember(price, discount, vat) {
        ProCalculatorEngine.calculateDiscountAndTax(price, discount, vat)
    }

    PildarCard(modifier = Modifier.fillMaxWidth().testTag("fin_tool_discount")) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("محاسبه‌گر تخفیف و مالیات ارزش افزوده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            NumericField(priceText, { priceText = filterDigits(it) }, "قیمت اولیه کالا یا خدمات (تومان)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DecimalField(discountText, { discountText = filterDecimal(it) }, "تخفیف (%)", Modifier.weight(1f))
                DecimalField(vatText, { vatText = filterDecimal(it) }, "مالیات (%)", Modifier.weight(1f))
            }

            ResultMetricRow(
                label = "مبلغ تخفیف (سود شما)",
                value = PersianFormatters.formatCurrency(result.discountAmountToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = pildarColors.income
            )
            ResultMetricRow(
                label = "مبلغ مالیات",
                value = PersianFormatters.formatCurrency(result.taxAmountToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = pildarColors.warning
            )
            ResultMetricRow(
                label = "مبلغ نهایی قابل پرداخت",
                value = PersianFormatters.formatCurrency(result.finalPayableToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = { onCreateTransaction(TransactionType.EXPENSE, result.finalPayableToman) },
                enabled = result.finalPayableToman > 0L,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ثبت مبلغ نهایی به عنوان هزینه")
            }
        }
    }
}

@Composable
private fun CompoundSavingsCalculatorCard(
    showRial: Boolean,
    usePersianDigits: Boolean,
    onCreateTransaction: (TransactionType, Long) -> Unit
) {
    val pildarColors = LocalPildarColors.current
    var initialText by remember { mutableStateOf("20000000") }
    var monthlyText by remember { mutableStateOf("2000000") }
    var rateText by remember { mutableStateOf("22") }
    var monthsText by remember { mutableStateOf("12") }

    val initial = PersianFormatters.parseTomanAmount(initialText) ?: 0L
    val monthly = PersianFormatters.parseTomanAmount(monthlyText) ?: 0L
    val rate = PersianFormatters.toEnglishDigits(rateText).toDoubleOrNull() ?: 0.0
    val months = (PersianFormatters.toEnglishDigits(monthsText).toIntOrNull() ?: 1).coerceIn(1, 240)
    val result = remember(initial, monthly, rate, months) {
        ProCalculatorEngine.calculateCompoundSavings(initial, monthly, rate, months)
    }

    PildarCard(modifier = Modifier.fillMaxWidth().testTag("fin_tool_savings")) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("محاسبه‌گر سود سپرده و پس‌انداز مرکب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            NumericField(initialText, { initialText = filterDigits(it) }, "سرمایه اولیه (تومان)")
            NumericField(monthlyText, { monthlyText = filterDigits(it) }, "واریز ماهانه اضافه (تومان)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DecimalField(rateText, { rateText = filterDecimal(it) }, "نرخ سود سالانه (%)", Modifier.weight(1f))
                NumericField(monthsText, { monthsText = filterDigits(it) }, "مدت (ماه)", Modifier.weight(1f))
            }

            ResultMetricRow(
                label = "کل مبلغ واریزی شما",
                value = PersianFormatters.formatCurrency(result.totalDepositedToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.onSurface
            )
            ResultMetricRow(
                label = "کل سود کسب‌شده",
                value = PersianFormatters.formatCurrency(result.totalProfitToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = pildarColors.income
            )
            ResultMetricRow(
                label = "میانگین سود ماهانه",
                value = PersianFormatters.formatCurrency(result.estimatedMonthlyProfitToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.secondary
            )
            ResultMetricRow(
                label = "موجودی نهایی در پایان دوره",
                value = PersianFormatters.formatCurrency(result.finalBalanceToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = { onCreateTransaction(TransactionType.INCOME, result.estimatedMonthlyProfitToman) },
                enabled = result.estimatedMonthlyProfitToman > 0L,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ثبت سود ماهانه به عنوان درآمد")
            }
        }
    }
}

@Composable
private fun BillSplitCalculatorCard(
    showRial: Boolean,
    usePersianDigits: Boolean,
    onCreateTransaction: (TransactionType, Long) -> Unit
) {
    var totalText by remember { mutableStateOf("1800000") }
    var peopleText by remember { mutableStateOf("4") }
    var tipText by remember { mutableStateOf("0") }

    val total = PersianFormatters.parseTomanAmount(totalText) ?: 0L
    val people = (PersianFormatters.toEnglishDigits(peopleText).toIntOrNull() ?: 1).coerceIn(1, 100)
    val tip = PersianFormatters.toEnglishDigits(tipText).toDoubleOrNull() ?: 0.0
    val result = remember(total, people, tip) {
        ProCalculatorEngine.calculateBillSplit(total, people, tip)
    }

    PildarCard(modifier = Modifier.fillMaxWidth().testTag("fin_tool_split")) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("محاسبه‌گر تقسیم دُنگ و صورت‌حساب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            NumericField(totalText, { totalText = filterDigits(it) }, "مبلغ کل فاکتور (تومان)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                NumericField(peopleText, { peopleText = filterDigits(it) }, "تعداد نفرات", Modifier.weight(1f))
                DecimalField(tipText, { tipText = filterDecimal(it) }, "حق سرویس / انعام (%)", Modifier.weight(1f))
            }

            ResultMetricRow(
                label = "مبلغ کل با سرویس",
                value = PersianFormatters.formatCurrency(result.totalWithTipToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.onSurface
            )
            ResultMetricRow(
                label = "سهم دقیق هر نفر",
                value = PersianFormatters.formatCurrency(result.perPersonToman, showRial, usePersianDigits = usePersianDigits),
                valueColor = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = { onCreateTransaction(TransactionType.EXPENSE, result.perPersonToman) },
                enabled = result.perPersonToman > 0L,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ثبت سهم من به عنوان هزینه")
            }
        }
    }
}

@Composable
private fun NumericField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun DecimalField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

private fun filterDigits(raw: String): String =
    PersianFormatters.toEnglishDigits(raw).filter { it.isDigit() }

private fun filterDecimal(raw: String): String {
    val eng = PersianFormatters.toEnglishDigits(raw)
    var seenDot = false
    return buildString {
        for (c in eng) {
            if (c.isDigit()) append(c)
            else if (c == '.' && !seenDot) {
                seenDot = true
                append(c)
            }
        }
    }
}
