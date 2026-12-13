package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.FinancialCalculator
import com.example.data.local.PildarDatabase
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PildarRobolectricTest {

    private lateinit var db: PildarDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, PildarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name string is Hedi Bank`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Hedi Bank", context.getString(R.string.app_name))
    }

    @Test
    fun `room database persists add, edit, and delete transaction recalculating balance`() = runTest {
        val dao = db.transactionDao()
        val now = System.currentTimeMillis()

        // 1. Add income -> increases balance
        val incId = dao.insert(
            TransactionEntity(
                type = TransactionType.INCOME.name,
                amountToman = 15_000_000L,
                title = "حقوق",
                categoryKey = TransactionCategory.SALARY.key,
                timestampMillis = now
            )
        )
        // 2. Add expense -> decreases balance
        val expId = dao.insert(
            TransactionEntity(
                type = TransactionType.EXPENSE.name,
                amountToman = 2_500_000L,
                title = "خرید سوپرمارکت",
                categoryKey = TransactionCategory.FOOD.key,
                timestampMillis = now
            )
        )

        var list = dao.observeAll().first()
        assertEquals(12_500_000L, FinancialCalculator.calculateOverallSummary(list).currentBalance)

        // 3. Edit expense -> recalculates accurately
        val exp = list.first { it.id == expId }
        dao.update(exp.copy(amountToman = 4_000_000L))
        list = dao.observeAll().first()
        assertEquals(11_000_000L, FinancialCalculator.calculateOverallSummary(list).currentBalance)

        // 4. Delete expense -> restores balance
        dao.delete(list.first { it.id == expId })
        list = dao.observeAll().first()
        assertEquals(1, list.size)
        assertEquals(incId, list.first().id)
        assertEquals(15_000_000L, FinancialCalculator.calculateOverallSummary(list).currentBalance)
    }

    @Test
    fun `backup json serialization and deserialization preserve all financial records`() {
        val now = System.currentTimeMillis()
        val payload = com.example.data.backup.PildarBackupPayload(
            transactions = listOf(
                TransactionEntity(1, TransactionType.INCOME.name, 8_000_000L, "پروژه", "طراحی", TransactionCategory.SALES.key, now)
            ),
            budgets = listOf(com.example.data.local.BudgetEntity(1, null, 5_000_000L)),
            goals = listOf(com.example.data.local.FinancialGoalEntity(1, "سفر", 10_000_000L, 2_000_000L, now)),
            recurring = emptyList(),
            products = emptyList()
        )
        val json = com.example.data.backup.BackupManager.serializeToJson(payload)
        val restored = com.example.data.backup.BackupManager.deserializeFromJson(json).getOrThrow()
        assertEquals(1, restored.transactions.size)
        assertEquals(8_000_000L, restored.transactions.first().amountToman)
        assertEquals(1, restored.budgets.size)
        assertEquals(1, restored.goals.size)

        val csv = com.example.data.backup.BackupManager.buildCsvReport(restored.transactions, usePersianDigits = true)
        org.junit.Assert.assertTrue(csv.contains("پروژه"))
    }

    @Test
    fun `room persists custom topic tasks with subtasks and cascades delete`() = runTest {
        val taskDao = db.taskDao()
        val taskId = taskDao.insertTask(
            com.example.data.local.TaskEntity(
                title = "برنامه مطالعه زیست",
                reminderAtMillis = System.currentTimeMillis() + 3_600_000L
            )
        )
        taskDao.insertSubtasks(
            listOf(
                com.example.data.local.SubtaskEntity(taskId = taskId, title = "فصل اول تمام", isCompleted = true, sortOrder = 0),
                com.example.data.local.SubtaskEntity(taskId = taskId, title = "بار پنجم مطالعه زیست روز دوازدهم", isCompleted = false, sortOrder = 1)
            )
        )

        val savedTasks = taskDao.observeAllTasks().first()
        val savedSubs = taskDao.observeAllSubtasks().first()
        assertEquals(1, savedTasks.size)
        assertEquals("برنامه مطالعه زیست", savedTasks.first().title)
        assertEquals(2, savedSubs.size)
        assertEquals(1, savedSubs.count { it.isCompleted })

        // Deleting parent task cascades to subtasks
        taskDao.deleteTask(savedTasks.first())
        assertEquals(0, taskDao.observeAllTasks().first().size)
        assertEquals(0, taskDao.observeAllSubtasks().first().size)
    }
}
