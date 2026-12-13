package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.PersianFormatters
import com.example.data.model.PaymentMethod
import com.example.ui.theme.FeaturedCopperBorderDark
import com.example.ui.theme.FeaturedCopperBorderLight
import com.example.ui.theme.LocalPildarColors

/**
 * First-launch onboarding dialog inviting the user to enter their current starting balance
 * right when they open Hedi Bank for the first time.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InitialBalanceOnboardingDialog(
    showRial: Boolean,
    usePersianDigits: Boolean,
    onConfirm: (amountToman: Long, paymentMethod: PaymentMethod) -> Unit,
    onSkip: () -> Unit
) {
    val isDark = LocalPildarColors.current.isDark
    var rawAmount by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BANK_CARD) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedInput = remember(rawAmount) { PersianFormatters.parseTomanAmount(rawAmount) }
    val computedToman = remember(parsedInput, showRial) {
        parsedInput?.let { if (showRial) it / 10L else it }
    }
    val unitLabel = if (showRial) "ریال" else "تومان"

    val quickAmountsToman = remember {
        listOf(
            500_000L to "500 هزار",
            2_000_000L to "2 میلیون",
            5_000_000L to "5 میلیون",
            10_000_000L to "10 میلیون"
        )
    }

    val cardBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF281A14), Color(0xFF1A120E), Color(0xFF15100D))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFBF6), Color(0xFFFDF3E8), Color(0xFFF7E9DA))
        )
    }
    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                FeaturedCopperBorderDark.copy(alpha = 0.9f),
                Color(0x882DD4BF),
                Color(0x88A06CC8)
            )
        } else {
            listOf(
                FeaturedCopperBorderLight,
                Color(0xBB0D8A7B),
                Color(0xAA8E5AA8)
            )
        }
    )

    Dialog(
        onDismissRequest = onSkip,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("initial_balance_onboarding_dialog"),
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, borderBrush),
            shadowElevation = 18.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBrush)
            ) {
                // Soft decorative butterfly watermark in top corner
                SoftButterflyWatermark(
                    size = 96.dp,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.14f else 0.18f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top brand crest + Animated Cat Piggy Bank with Butterfly dropping a Coin
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = if (isDark) {
                                        listOf(Color(0xFF422114), Color(0xFF2B1B2A), Color(0xFF16322E))
                                    } else {
                                        listOf(Color(0xFFFFE4CD), Color(0xFFF3DCF5), Color(0xFFD4F4EE))
                                    }
                                )
                            )
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CatPiggyBankWithButterflyCoin(width = 104.dp, height = 98.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isDark) Color(0x55140E0B) else Color(0xCCFFFFFF),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BlendedCatPawVectorIcon(
                                        size = 15.dp,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "خوش آمدید به Hedi Bank",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Title & friendly Persian instruction
                    Text(
                        text = "الان چقدر پول در اختیار دارید؟",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "موجودی اولیه خود را وارد کنید تا داشبورد و نمودارهای دخل‌وخرج از همین لحظه دقیق محاسبه شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // Starting balance text field
                    OutlinedTextField(
                        value = rawAmount,
                        onValueChange = { input ->
                            val clean = PersianFormatters.toEnglishDigits(input).filter { it.isDigit() }
                            if (clean.length <= 14) {
                                rawAmount = clean
                                validationError = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_balance_input"),
                        label = { Text("مبلغ موجودی فعلی ($unitLabel)") },
                        placeholder = {
                            Text(
                                PersianFormatters.formatDigits(
                                    if (showRial) "مثلاً 50000000" else "مثلاً 5000000",
                                    usePersianDigits
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            Text(
                                text = unitLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                        },
                        singleLine = true,
                        isError = validationError != null,
                        supportingText = {
                            when {
                                validationError != null -> Text(
                                    text = validationError!!,
                                    color = MaterialTheme.colorScheme.error
                                )
                                computedToman != null && computedToman > 0L -> Text(
                                    text = "مبلغ ثبتی: ${
                                        PersianFormatters.formatCurrency(
                                            computedToman,
                                            showRial = showRial,
                                            usePersianDigits = usePersianDigits
                                        )
                                    }",
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    // Quick suggestion chips
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickAmountsToman.forEach { (amountToman, label) ->
                            val valueForInput = if (showRial) amountToman * 10L else amountToman
                            val selectedChip = parsedInput == valueForInput
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selectedChip) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selectedChip) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        rawAmount = valueForInput.toString()
                                        validationError = null
                                    }
                            ) {
                                Text(
                                    text = PersianFormatters.formatDigits(label, usePersianDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selectedChip) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedChip) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Where is this money held? (Bank Card / Cash / Savings)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "محل نگهداری این مبلغ:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val methodOptions = listOf(
                                Triple(PaymentMethod.BANK_CARD, "کارت بانکی", Icons.Rounded.CreditCard),
                                Triple(PaymentMethod.CASH, "پول نقد", Icons.Rounded.Payments),
                                Triple(PaymentMethod.SAVINGS, "پس‌انداز", Icons.Rounded.Savings)
                            )
                            methodOptions.forEach { (method, label, icon) ->
                                val active = selectedMethod == method
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                    },
                                    border = BorderStroke(
                                        width = if (active) 1.3.dp else 1.dp,
                                        color = if (active) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedMethod = method }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (active) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Primary CTA + Skip button
                    Button(
                        onClick = {
                            val amount = computedToman
                            if (amount == null || amount <= 0L) {
                                validationError = "لطفاً مبلغی بیشتر از صفر وارد کنید یا گزینه رد شدن را بزنید"
                            } else {
                                onConfirm(amount, selectedMethod)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("onboarding_confirm_balance"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ثبت موجودی و شروع",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("onboarding_skip_balance")
                    ) {
                        Text(
                            text = "فعلاً بدون ثبت موجودی وارد شو",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
