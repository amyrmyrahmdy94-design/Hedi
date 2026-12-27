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
    // Income categories (Pastel palette)
    SALARY("salary", "حقوق", TransactionType.INCOME, Icons.Rounded.Payments, 0xFF98E2C6),
    SALES("sales", "فروش", TransactionType.INCOME, Icons.Rounded.Storefront, 0xFFA3E4D7),
    GIFT("gift", "هدیه", TransactionType.INCOME, Icons.Rounded.CardGiftcard, 0xFFF8C3D8),
    INVESTMENT("investment", "سرمایه‌گذاری", TransactionType.INCOME, Icons.Rounded.TrendingUp, 0xFFA7D8F5),
    OTHER_INCOME("other_income", "سایر درآمدها", TransactionType.INCOME, Icons.Rounded.AccountBalanceWallet, 0xFFCBE8B8),

    // Expense categories (Pastel macaron palette)
    FOOD("food", "خوراک", TransactionType.EXPENSE, Icons.Rounded.Restaurant, 0xFFFFC6A5),
    CLOTHING("clothing", "پوشاک", TransactionType.EXPENSE, Icons.Rounded.Checkroom, 0xFFE2B6E8),
    TRANSPORT("transport", "حمل‌ونقل", TransactionType.EXPENSE, Icons.Rounded.DirectionsBus, 0xFFB4CCF5),
    ENTERTAINMENT("entertainment", "تفریح", TransactionType.EXPENSE, Icons.Rounded.SportsEsports, 0xFFFDE6A8),
    SHOPPING("shopping", "خرید", TransactionType.EXPENSE, Icons.Rounded.ShoppingBag, 0xFFFFB7C5),
    HOUSING("housing", "خانه", TransactionType.EXPENSE, Icons.Rounded.Home, 0xFFE6CCB2),
    HEALTH("health", "درمان", TransactionType.EXPENSE, Icons.Rounded.LocalHospital, 0xFFFFADAD),
    EDUCATION("education", "آموزش", TransactionType.EXPENSE, Icons.Rounded.School, 0xFFCDB4DB),
    BILLS("bills", "قبوض", TransactionType.EXPENSE, Icons.Rounded.ReceiptLong, 0xFFB8D4E3),
    OTHER_EXPENSE("other_expense", "سایر هزینه‌ها", TransactionType.EXPENSE, Icons.Rounded.MoreHoriz, 0xFFDCC6CE),

    // Transfer category
    TRANSFER_INTERNAL("transfer", "انتقال وجه", TransactionType.TRANSFER, Icons.Rounded.SwapHoriz, 0xFFB7E4E0);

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

enum class AppAccentPalette(
    val titleFa: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long
) {
    OBSIDIAN_GLASS("شیشه‌ای", 0xFF38BDF8, 0xFF2DD4BF, 0xFFDCE6F2),
    COPPER("مسی کلاسیک", 0xFFE58454, 0xFF2DD4BF, 0xFFEDB44C),
    PASTEL("پاستیلی رویایی", 0xFFF2A2B4, 0xFF8CD9C3, 0xFFC5A8E8),
    ROYAL_PLUM("یاقوتی بنفش", 0xFFBA7BF2, 0xFFF472B6, 0xFFF5B85C),
    EMERALD("زمردی", 0xFF2BB67E, 0xFFE59B4D, 0xFF56C2D6),
    OCEAN("اقیانوسی", 0xFF3898E8, 0xFFF0805E, 0xFF39C6B8);

    companion object {
        fun fromName(name: String): AppAccentPalette =
            entries.firstOrNull { it.name == name } ?: COPPER
    }
}

enum class TaskColorTag(
    val key: String,
    val labelFa: String,
    val colorHex: Long
) {
    COPPER("copper", "عمومی", 0xFFE58454),
    STUDY("study", "درس و مطالعه", 0xFF2DD4BF),
    FINANCE("finance", "مالی و خرید", 0xFFEDB44C),
    PERSONAL("personal", "شخصی", 0xFFC084FC),
    URGENT("urgent", "فوری و مهم", 0xFFF07B63);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromKey(key: String): TaskColorTag =
            entries.firstOrNull { it.key == key } ?: COPPER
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
