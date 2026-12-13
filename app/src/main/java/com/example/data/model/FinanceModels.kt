package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TransactionType(val titleFa: String) {
    INCOME("درآمد"),
    EXPENSE("هزینه"),
    TRANSFER("انتقال وجه");

    companion object {
        fun fromName(name: String): TransactionType =
            entries.firstOrNull { it.name == name } ?: EXPENSE
    }
}

enum class TransactionCategory(
    val key: String,
    val titleFa: String,
    val type: TransactionType,
    val icon: ImageVector,
    val colorHex: Long
) {
    // Income categories (Section 5)
    SALARY("salary", "حقوق", TransactionType.INCOME, Icons.Rounded.Payments, 0xFF0D9488),
    SALES("sales", "فروش", TransactionType.INCOME, Icons.Rounded.Storefront, 0xFF0F766E),
    GIFT("gift", "هدیه", TransactionType.INCOME, Icons.Rounded.CardGiftcard, 0xFF14B8A6),
    INVESTMENT("investment", "سرمایه‌گذاری", TransactionType.INCOME, Icons.Rounded.TrendingUp, 0xFF0284C7),
    OTHER_INCOME("other_income", "سایر درآمدها", TransactionType.INCOME, Icons.Rounded.AccountBalanceWallet, 0xFF2A9D8F),

    // Expense categories (Section 5)
    FOOD("food", "خوراک", TransactionType.EXPENSE, Icons.Rounded.Restaurant, 0xFFC26A3D),
    CLOTHING("clothing", "پوشاک", TransactionType.EXPENSE, Icons.Rounded.Checkroom, 0xFF9C5221),
    TRANSPORT("transport", "حمل‌ونقل", TransactionType.EXPENSE, Icons.Rounded.DirectionsBus, 0xFF0D9488),
    ENTERTAINMENT("entertainment", "تفریح", TransactionType.EXPENSE, Icons.Rounded.SportsEsports, 0xFFD97706),
    SHOPPING("shopping", "خرید", TransactionType.EXPENSE, Icons.Rounded.ShoppingBag, 0xFFB45309),
    HOUSING("housing", "خانه", TransactionType.EXPENSE, Icons.Rounded.Home, 0xFF7C4A2D),
    HEALTH("health", "درمان", TransactionType.EXPENSE, Icons.Rounded.LocalHospital, 0xFFDC564A),
    EDUCATION("education", "آموزش", TransactionType.EXPENSE, Icons.Rounded.School, 0xFF2563EB),
    BILLS("bills", "قبوض", TransactionType.EXPENSE, Icons.Rounded.ReceiptLong, 0xFF64748B),
    OTHER_EXPENSE("other_expense", "سایر هزینه‌ها", TransactionType.EXPENSE, Icons.Rounded.MoreHoriz, 0xFF8C735B),

    // Transfer category
    TRANSFER_INTERNAL("transfer", "انتقال وجه", TransactionType.TRANSFER, Icons.Rounded.SwapHoriz, 0xFF6B5344);

    val color: Color get() = Color(colorHex)

    companion object {
        val incomeCategories: List<TransactionCategory> = entries.filter { it.type == TransactionType.INCOME }
        val expenseCategories: List<TransactionCategory> = entries.filter { it.type == TransactionType.EXPENSE }

        fun forType(type: TransactionType): List<TransactionCategory> = when (type) {
            TransactionType.INCOME -> incomeCategories
            TransactionType.EXPENSE -> expenseCategories
            TransactionType.TRANSFER -> listOf(TRANSFER_INTERNAL)
        }

        fun fromKey(key: String): TransactionCategory =
            entries.firstOrNull { it.key == key } ?: OTHER_EXPENSE
    }
}

enum class PaymentMethod(val titleFa: String) {
    BANK_CARD("کارت بانکی"),
    CASH("نقدی"),
    SAVINGS("حساب پس‌انداز"),
    DIGITAL_WALLET("کیف پول دیجیتال");

    companion object {
        fun fromName(name: String): PaymentMethod =
            entries.firstOrNull { it.name == name } ?: BANK_CARD
    }
}

enum class ProductCategory(
    val key: String,
    val titleFa: String,
    val icon: ImageVector
) {
    FOOD("food", "خوراکی", Icons.Rounded.Restaurant),
    CLOTHING("clothing", "پوشاک", Icons.Rounded.Checkroom),
    DIGITAL("digital", "دیجیتال", Icons.Rounded.Devices),
    HOME("home", "لوازم خانه", Icons.Rounded.Kitchen),
    TRANSPORT("transport", "حمل‌ونقل", Icons.Rounded.DirectionsBus),
    ENTERTAINMENT("entertainment", "تفریح", Icons.Rounded.SportsEsports),
    OTHER("other", "سایر کالاها", Icons.Rounded.ShoppingBag);

    companion object {
        fun fromKey(key: String): ProductCategory =
            entries.firstOrNull { it.key == key } ?: OTHER
    }
}

enum class PriceReliability(val badgeFa: String, val descriptionFa: String) {
    ESTIMATED_LOCAL(
        "قیمت تقریبی",
        "بازه قیمتی برآوردی (آفلاین)؛ برای دقت بیشتر می‌توانید قیمت واقعی را ویرایش کنید یا به سرویس مجاز متصل شوید."
    ),
    USER_UPDATED(
        "ویرایش‌شده توسط شما",
        "قیمت به‌صورت دستی توسط شما ثبت یا به‌روزرسانی شده است."
    ),
    AUTHORIZED_PROVIDER(
        "سرویس‌دهنده مجاز",
        "دریافت‌شده از آدرس سرویس قیمت‌گذاری مجاز تنظیم‌شده در تنظیمات."
    );

    companion object {
        fun fromName(name: String): PriceReliability =
            entries.firstOrNull { it.name == name } ?: ESTIMATED_LOCAL
    }
}

enum class AppThemeMode(val titleFa: String) {
    LIGHT("روشن"),
    DARK("تیره"),
    SYSTEM("خودکار سیستم");

    companion object {
        fun fromName(name: String): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: LIGHT
    }
}

object IranianCities {
    val all = listOf(
        "تهران",
        "مشهد",
        "اصفهان",
        "شیراز",
        "تبریز",
        "کرج",
        "رشت",
        "اهواز"
    )
}
