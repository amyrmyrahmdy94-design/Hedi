package com.example.data.repository

import com.example.data.backup.BackupManager
import com.example.data.backup.PildarBackupPayload
import com.example.data.backup.TaskBackupItem
import com.example.data.local.BudgetEntity
import com.example.data.local.FinancialGoalEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.PildarDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.StudyClassEntity
import com.example.data.local.SubtaskEntity
import com.example.data.local.TaskEntity
import com.example.data.local.TrackedProductEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserSettings
import com.example.data.model.AppAccentPalette
import com.example.data.model.AppThemeMode
import com.example.data.price.PriceDataService
import com.example.data.price.PriceSyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class TaskWithSubtasks(
    val task: TaskEntity,
    val subtasks: List<SubtaskEntity>
)

class PildarRepository(
    private val database: PildarDatabase,
    private val preferences: PreferencesRepository,
    private val priceDataService: PriceDataService = PriceDataService()
) {
    private val txDao = database.transactionDao()
    private val budgetDao = database.budgetDao()
    private val goalDao = database.financialGoalDao()
    private val recurringDao = database.recurringTransactionDao()
    private val productDao = database.trackedProductDao()
    private val taskDao = database.taskDao()
    private val studyClassDao = database.studyClassDao()
    private val journalDao = database.journalDao()

    val transactionsFlow: Flow<List<TransactionEntity>> = txDao.observeAll()
    val budgetsFlow: Flow<List<BudgetEntity>> = budgetDao.observeAll()
    val goalsFlow: Flow<List<FinancialGoalEntity>> = goalDao.observeAll()
    val recurringFlow: Flow<List<RecurringTransactionEntity>> = recurringDao.observeAll()
    val productsFlow: Flow<List<TrackedProductEntity>> = productDao.observeAll()
    val studyClassesFlow: Flow<List<StudyClassEntity>> = studyClassDao.observeAll()
    val journalEntriesFlow: Flow<List<JournalEntryEntity>> = journalDao.observeAll()
    val tasksFlow: Flow<List<TaskWithSubtasks>> = combine(
        taskDao.observeAllTasks(),
        taskDao.observeAllSubtasks()
    ) { tasks, subtasks ->
        val grouped = subtasks.groupBy { it.taskId }
        tasks.map { task ->
            TaskWithSubtasks(task = task, subtasks = grouped[task.id].orEmpty())
        }
    }
    val settingsFlow: Flow<UserSettings> = preferences.settingsFlow

    suspend fun ensureDefaultProductCatalogSeeded() {
        if (productDao.count() == 0) {
            productDao.insertAll(priceDataService.defaultEstimatedCatalog())
        }
    }

    // Transactions
    suspend fun addTransaction(tx: TransactionEntity): Long = txDao.insert(tx)
    suspend fun updateTransaction(tx: TransactionEntity) = txDao.update(tx)
    suspend fun deleteTransaction(tx: TransactionEntity) = txDao.delete(tx)

    // Budgets
    suspend fun upsertBudget(categoryKey: String?, limitToman: Long) {
        val existing = if (categoryKey == null) {
            budgetDao.getOverallBudget()
        } else {
            budgetDao.getBudgetByCategory(categoryKey)
        }
        val now = System.currentTimeMillis()
        if (existing != null) {
            if (limitToman <= 0L) {
                budgetDao.delete(existing)
            } else {
                budgetDao.update(existing.copy(limitToman = limitToman, updatedAtMillis = now))
            }
        } else if (limitToman > 0L) {
            budgetDao.insert(BudgetEntity(categoryKey = categoryKey, limitToman = limitToman, updatedAtMillis = now))
        }
    }

    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.delete(budget)

    // Financial Goals
    suspend fun addGoal(goal: FinancialGoalEntity): Long = goalDao.insert(goal)
    suspend fun updateGoal(goal: FinancialGoalEntity) = goalDao.update(goal)
    suspend fun deleteGoal(goal: FinancialGoalEntity) = goalDao.delete(goal)

    suspend fun addMoneyToGoal(goalId: Long, amountToman: Long): FinancialGoalEntity? {
        val goal = goalDao.getById(goalId) ?: return null
        val newSaved = (goal.savedAmountToman + amountToman).coerceAtLeast(0L)
        val completed = goal.isCompleted || newSaved >= goal.targetAmountToman
        val updated = goal.copy(savedAmountToman = newSaved, isCompleted = completed)
        goalDao.update(updated)
        return updated
    }

    // Recurring Transactions
    suspend fun addRecurring(item: RecurringTransactionEntity): Long = recurringDao.insert(item)
    suspend fun updateRecurring(item: RecurringTransactionEntity) = recurringDao.update(item)
    suspend fun deleteRecurring(item: RecurringTransactionEntity) = recurringDao.delete(item)

    // Iranian Product Price Explorer
    suspend fun addProduct(product: TrackedProductEntity): Long = productDao.insert(product)
    suspend fun updateProduct(product: TrackedProductEntity) = productDao.update(product)
    suspend fun deleteProduct(product: TrackedProductEntity) = productDao.delete(product)

    suspend fun syncAuthorizedPrices(endpointUrl: String): PriceSyncResult {
        val existing = productDao.getAllOnce()
        val result = priceDataService.syncFromAuthorizedProvider(endpointUrl, existing)
        if (result is PriceSyncResult.Success) {
            result.updatedProducts.forEach { product ->
                if (product.id > 0L) productDao.update(product) else productDao.insert(product)
            }
        }
        return result
    }

    // Settings
    suspend fun setThemeMode(mode: AppThemeMode) = preferences.setThemeMode(mode)
    suspend fun setAccentPalette(palette: AppAccentPalette) = preferences.setAccentPalette(palette)
    suspend fun setIncomeSplitRules(needs: Int, wants: Int, savings: Int) = preferences.setIncomeSplitRules(needs, wants, savings)
    suspend fun setFunnyMessagesEnabled(enabled: Boolean) = preferences.setFunnyMessagesEnabled(enabled)
    suspend fun setShowRial(showRial: Boolean) = preferences.setShowRial(showRial)
    suspend fun setUsePersianDigits(enabled: Boolean) = preferences.setUsePersianDigits(enabled)
    suspend fun setHideBalances(hide: Boolean) = preferences.setHideBalances(hide)
    suspend fun setNotificationsEnabled(enabled: Boolean) = preferences.setNotificationsEnabled(enabled)
    suspend fun setBudgetAlertsEnabled(enabled: Boolean) = preferences.setBudgetAlertsEnabled(enabled)
    suspend fun setGoalRemindersEnabled(enabled: Boolean) = preferences.setGoalRemindersEnabled(enabled)
    suspend fun setRecurringRemindersEnabled(enabled: Boolean) = preferences.setRecurringRemindersEnabled(enabled)
    suspend fun setPriceAlertsEnabled(enabled: Boolean) = preferences.setPriceAlertsEnabled(enabled)
    suspend fun setSelectedCity(city: String) = preferences.setSelectedCity(city)
    suspend fun setAuthorizedPriceProviderUrl(url: String) = preferences.setAuthorizedPriceProviderUrl(url)
    suspend fun setCashOffsetToman(offsetToman: Long) = preferences.setCashOffsetToman(offsetToman)
    suspend fun setInitialBalanceOnboardingDone(done: Boolean) = preferences.setInitialBalanceOnboardingDone(done)
    suspend fun setPomodoroDurations(focusMinutes: Int, shortBreakMinutes: Int, longBreakMinutes: Int) =
        preferences.setPomodoroDurations(focusMinutes, shortBreakMinutes, longBreakMinutes)
    suspend fun recordCompletedPomodoroSession(todayKey: String) =
        preferences.recordCompletedPomodoroSession(todayKey)
    suspend fun setUpdateGithubRepo(repoSlug: String) = preferences.setUpdateGithubRepo(repoSlug)
    suspend fun setLastNotifiedUpdateTag(tag: String) = preferences.setLastNotifiedUpdateTag(tag)
    suspend fun setUserDisplayName(name: String) = preferences.setUserDisplayName(name)

    // Weekly Study Classes
    suspend fun addStudyClass(item: StudyClassEntity): Long = studyClassDao.insert(item)
    suspend fun updateStudyClass(item: StudyClassEntity) = studyClassDao.update(item)
    suspend fun deleteStudyClass(item: StudyClassEntity) = studyClassDao.delete(item)

    // Daily Journal & Voice Notes
    suspend fun addJournalEntry(entry: JournalEntryEntity): Long = journalDao.insert(entry)
    suspend fun updateJournalEntry(entry: JournalEntryEntity) = journalDao.update(entry)
    suspend fun deleteJournalEntry(entry: JournalEntryEntity) = journalDao.delete(entry)

    // Tasks & Checklists
    suspend fun saveTaskWithSubtasks(
        existingTaskId: Long,
        title: String,
        reminderAtMillis: Long?,
        subtaskTitles: List<String>,
        existingSubtasks: List<SubtaskEntity> = emptyList(),
        isCompleted: Boolean = false,
        isExpanded: Boolean = true,
        colorTag: String = "copper"
    ): Long {
        val cleanTitle = title.trim()
        val taskId = if (existingTaskId > 0L) {
            taskDao.updateTask(
                TaskEntity(
                    id = existingTaskId,
                    title = cleanTitle,
                    isCompleted = isCompleted,
                    reminderAtMillis = reminderAtMillis,
                    isExpanded = isExpanded,
                    colorTag = colorTag
                )
            )
            taskDao.deleteSubtasksForTask(existingTaskId)
            existingTaskId
        } else {
            taskDao.insertTask(
                TaskEntity(
                    title = cleanTitle,
                    isCompleted = isCompleted,
                    reminderAtMillis = reminderAtMillis,
                    isExpanded = isExpanded,
                    colorTag = colorTag
                )
            )
        }

        val cleanedSubtasks = subtaskTitles
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { idx, subTitle ->
                val prev = existingSubtasks.firstOrNull { it.title == subTitle }
                SubtaskEntity(
                    taskId = taskId,
                    title = subTitle,
                    isCompleted = prev?.isCompleted ?: false,
                    sortOrder = idx
                )
            }
        if (cleanedSubtasks.isNotEmpty()) {
            taskDao.insertSubtasks(cleanedSubtasks)
        }
        return taskId
    }

    suspend fun toggleTaskCompleted(task: TaskEntity) {
        taskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun toggleTaskExpanded(task: TaskEntity) {
        taskDao.updateTask(task.copy(isExpanded = !task.isExpanded))
    }

    suspend fun addSubtask(taskId: Long, title: String, sortOrder: Int) {
        if (title.isBlank()) return
        taskDao.insertSubtask(SubtaskEntity(taskId = taskId, title = title.trim(), sortOrder = sortOrder))
    }

    suspend fun toggleSubtaskCompleted(subtask: SubtaskEntity) {
        taskDao.updateSubtask(subtask.copy(isCompleted = !subtask.isCompleted))
    }

    suspend fun deleteSubtask(subtask: SubtaskEntity) {
        taskDao.deleteSubtask(subtask)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    // Backup & Restore & Export
    suspend fun createBackupJson(): String {
        val allTasks = taskDao.getAllTasksOnce()
        val allSubtasks = taskDao.getAllSubtasksOnce().groupBy { it.taskId }
        val taskBackup = allTasks.map { t ->
            TaskBackupItem(task = t, subtasks = allSubtasks[t.id].orEmpty())
        }
        val payload = PildarBackupPayload(
            transactions = txDao.getAllOnce(),
            budgets = budgetDao.getAllOnce(),
            goals = goalDao.getAllOnce(),
            recurring = recurringDao.getAllOnce(),
            products = productDao.getAllOnce(),
            tasks = taskBackup,
            studyClasses = studyClassDao.getAllOnce(),
            journalEntries = journalDao.getAllOnce()
        )
        return BackupManager.serializeToJson(payload)
    }

    suspend fun restoreFromBackupJson(jsonString: String): Result<Int> {
        val parsed = BackupManager.deserializeFromJson(jsonString)
        return parsed.map { payload ->
            txDao.clearAll()
            budgetDao.clearAll()
            goalDao.clearAll()
            recurringDao.clearAll()
            productDao.clearAll()
            taskDao.clearAllSubtasks()
            taskDao.clearAllTasks()
            studyClassDao.clearAll()
            journalDao.clearAll()

            txDao.insertAll(payload.transactions)
            budgetDao.insertAll(payload.budgets)
            goalDao.insertAll(payload.goals)
            recurringDao.insertAll(payload.recurring)
            if (payload.products.isNotEmpty()) {
                productDao.insertAll(payload.products)
            } else {
                productDao.insertAll(priceDataService.defaultEstimatedCatalog())
            }
            payload.tasks.forEach { item ->
                val newId = taskDao.insertTask(item.task.copy(id = 0L))
                if (item.subtasks.isNotEmpty()) {
                    taskDao.insertSubtasks(item.subtasks.map { it.copy(id = 0L, taskId = newId) })
                }
            }
            if (payload.studyClasses.isNotEmpty()) {
                studyClassDao.insertAll(payload.studyClasses.map { it.copy(id = 0L) })
            }
            if (payload.journalEntries.isNotEmpty()) {
                journalDao.insertAll(payload.journalEntries.map { it.copy(id = 0L, voiceFilePath = null) })
            }
            payload.transactions.size
        }
    }

    suspend fun exportCsvReport(usePersianDigits: Boolean): String {
        return BackupManager.buildCsvReport(txDao.getAllOnce(), usePersianDigits)
    }

    suspend fun resetAllData() {
        txDao.clearAll()
        budgetDao.clearAll()
        goalDao.clearAll()
        recurringDao.clearAll()
        taskDao.clearAllSubtasks()
        taskDao.clearAllTasks()
        studyClassDao.clearAll()
        journalDao.clearAll()
        productDao.clearAll()
        productDao.insertAll(priceDataService.defaultEstimatedCatalog())
    }
}
