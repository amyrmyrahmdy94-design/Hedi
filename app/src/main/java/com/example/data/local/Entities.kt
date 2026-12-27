package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.PaymentMethod
import com.example.data.model.PriceReliability

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // INCOME, EXPENSE, TRANSFER
    val amountToman: Long,
    val title: String,
    val description: String = "",
    val categoryKey: String,
    val timestampMillis: Long,
    val timeText: String = "",
    val paymentMethod: String = PaymentMethod.BANK_CARD.name,
    val notes: String = "",
    val relatedGoalId: Long? = null
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryKey: String?, // null = overall monthly budget
    val limitToman: Long,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "financial_goals")
data class FinancialGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val targetAmountToman: Long,
    val savedAmountToman: Long = 0L,
    val targetDateMillis: Long,
    val description: String = "",
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val amountToman: Long,
    val title: String,
    val categoryKey: String,
    val paymentMethod: String = PaymentMethod.BANK_CARD.name,
    val intervalDays: Int = 30,
    val nextDueMillis: Long,
    val isActive: Boolean = true
)

@Entity(tableName = "tracked_products")
data class TrackedProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryKey: String,
    val minPriceToman: Long,
    val maxPriceToman: Long,
    val sourceLabel: String,
    val reliability: String = PriceReliability.ESTIMATED_LOCAL.name,
    val lastUpdatedMillis: Long,
    val isFollowed: Boolean = false,
    val inShoppingCart: Boolean = false,
    val cartQuantity: Int = 1,
    val lastNotifiedMinPrice: Long = 0L,
    val isUserCustom: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val reminderAtMillis: Long? = null,
    val isExpanded: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val colorTag: String = "copper"
)

@Entity(
    tableName = "task_subtasks",
    foreignKeys = [
        androidx.room.ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = androidx.room.ForeignKey.CASCADE
        )
    ],
    indices = [androidx.room.Index(value = ["taskId"])]
)
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val taskId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "study_classes")
data class StudyClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val dayOfWeek: Int, // 0 = شنبه, 1 = یک‌شنبه, ..., 6 = جمعه
    val startTime: String, // e.g. "08:00"
    val endTime: String,   // e.g. "09:30"
    val location: String = "",
    val instructor: String = "",
    val colorTag: String = "study",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String = "",
    val moodKey: String = "happy",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val voiceFilePath: String? = null,
    val voiceDurationSeconds: Int = 0,
    val colorTag: String = "blush"
)


