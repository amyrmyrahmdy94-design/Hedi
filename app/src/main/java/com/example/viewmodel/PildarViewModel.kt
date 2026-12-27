package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppUpdateInfo
import com.example.core.AppUpdateManager
import com.example.core.AppUpdateUiState
import com.example.core.BalanceSummary
import com.example.core.BudgetAlertLevel
import com.example.core.BudgetStatus
import com.example.core.CashflowDonutOverview
import com.example.core.CategoryBreakdownItem
import com.example.core.FinancialCalculator
import com.example.core.FunnyEvent
import com.example.core.FunnyMessages
import com.example.core.GoalAnalytics
import com.example.core.NotificationHelper
import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.core.TaskReminderScheduler
import java.io.File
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
import com.example.data.model.PaymentMethod
import com.example.data.model.PriceReliability
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import com.example.data.price.PriceSyncResult
import com.example.data.repository.PildarRepository
import com.example.data.repository.TaskWithSubtasks
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PildarUiState(
    val settings: UserSettings = UserSettings(),
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val goals: List<FinancialGoalEntity> = emptyList(),
    val recurringItems: List<RecurringTransactionEntity> = emptyList(),
    val products: List<TrackedProductEntity> = emptyList(),
    val tasks: List<TaskWithSubtasks> = emptyList(),
    val studyClasses: List<StudyClassEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val overallSummary: BalanceSummary = BalanceSummary(0L, 0L, 0L, 0L),
    val dailySummary: BalanceSummary = BalanceSummary(0L, 0L, 0L, 0L),
    val weeklySummary: BalanceSummary = BalanceSummary(0L, 0L, 0L, 0L),
    val monthlySummary: BalanceSummary = BalanceSummary(0L, 0L, 0L, 0L),
    val monthlyCategoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val cashflowDonut: CashflowDonutOverview = FinancialCalculator.calculateCashflowDonut(emptyList(), emptyList(), emptyList()),
    val budgetStatuses: List<BudgetStatus> = emptyList(),
    val goalAnalytics: List<GoalAnalytics> = emptyList(),
    val dueRecurringCount: Int = 0,
    val funnyMessage: String? = null,
    val statusSnackbar: String? = null,
    val isSyncingPrices: Boolean = false,
    val isSettingsLoaded: Boolean = false,
    val celebrationTriggerId: Long = 0L,
    val celebrationMessage: String? = null,
    val updateState: AppUpdateUiState = AppUpdateUiState.Idle,
    val releaseHistory: List<AppUpdateInfo> = emptyList(),
    val isLoadingReleaseHistory: Boolean = false,
    val releaseHistoryError: String? = null
)

class PildarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PildarRepository = PildarRepository(
        database = PildarDatabase.getInstance(application),
        preferences = PreferencesRepository(application)
    )

    private val funnyMessageFlow = MutableStateFlow<String?>(null)
    private val statusSnackbarFlow = MutableStateFlow<String?>(null)
    private val isSyncingPricesFlow = MutableStateFlow(false)
    private val celebrationFlow = MutableStateFlow<Pair<Long, String?>>(0L to null)
    private val updateStateFlow = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    private val releaseHistoryStateFlow =
        MutableStateFlow(Triple<List<AppUpdateInfo>, Boolean, String?>(emptyList(), false, null))

    private data class CoreDataBundle(
        val settings: UserSettings,
        val transactions: List<TransactionEntity>,
        val budgets: List<BudgetEntity>,
        val goals: List<FinancialGoalEntity>,
        val recurring: List<RecurringTransactionEntity>
    )

    private data class ExtraStateBundle(
        val products: List<TrackedProductEntity>,
        val tasks: List<TaskWithSubtasks>,
        val studyClasses: List<StudyClassEntity>,
        val funnyMessage: String?,
        val snackbar: String?,
        val isSyncing: Boolean
    )

    private val coreBundleFlow = combine(
        repository.settingsFlow,
        repository.transactionsFlow,
        repository.budgetsFlow,
        repository.goalsFlow,
        repository.recurringFlow
    ) { settings, transactions, budgets, goals, recurring ->
        CoreDataBundle(settings, transactions, budgets, goals, recurring)
    }

    private val extraDataFlow = combine(
        repository.productsFlow,
        repository.tasksFlow,
        repository.studyClassesFlow
    ) { products, tasks, studyClasses ->
        Triple(products, tasks, studyClasses)
    }

    private val extraBundleFlow = combine(
        extraDataFlow,
        funnyMessageFlow,
        statusSnackbarFlow,
        isSyncingPricesFlow
    ) { (products, tasks, studyClasses), funny, snackbar, syncing ->
        ExtraStateBundle(products, tasks, studyClasses, funny, snackbar, syncing)
    }

    val uiState: StateFlow<PildarUiState> = combine(coreBundleFlow, extraBundleFlow) { core, extra ->
        val now = System.currentTimeMillis()
        val today = PersianCalendar.toJalali(now)

        val overall = FinancialCalculator.calculateOverallSummary(core.transactions)
        val daily = FinancialCalculator.calculateSummaryInRange(
            core.transactions,
            PersianCalendar.startOfDayMillis(now),
            PersianCalendar.endOfDayMillis(now)
        )
        val weekly = FinancialCalculator.calculateSummaryInRange(
            core.transactions,
            PersianCalendar.startOfPersianWeekMillis(now),
            PersianCalendar.endOfPersianWeekMillis(now)
        )
        val monthStart = PersianCalendar.startOfJalaliMonthMillis(today)
        val monthEnd = PersianCalendar.endOfJalaliMonthMillis(today)
        val monthly = FinancialCalculator.calculateSummaryInRange(core.transactions, monthStart, monthEnd)
        val monthlyBreakdown = FinancialCalculator.calculateExpenseBreakdown(core.transactions, monthStart, monthEnd)
        val cashflowDonut = FinancialCalculator.calculateCashflowDonut(
            transactions = core.transactions,
            budgets = core.budgets,
            goals = core.goals,
            cashOffsetToman = core.settings.cashOffsetToman
        )
        val budgetStatuses = FinancialCalculator.evaluateBudgets(core.budgets, core.transactions, now)
        val avgMonthlySavings = monthly.netChange.coerceAtLeast(0L)
        val goalsWithAnalytics = core.goals.map { FinancialCalculator.analyzeGoal(it, now, avgMonthlySavings) }
        val dueRecurringCount = core.recurring.count { it.isActive && it.nextDueMillis <= now }

        PildarUiState(
            settings = core.settings,
            transactions = core.transactions,
            budgets = core.budgets,
            goals = core.goals,
            recurringItems = core.recurring,
            products = extra.products,
            tasks = extra.tasks,
            studyClasses = extra.studyClasses,
            overallSummary = overall,
            dailySummary = daily,
            weeklySummary = weekly,
            monthlySummary = monthly,
            monthlyCategoryBreakdown = monthlyBreakdown,
            cashflowDonut = cashflowDonut,
            budgetStatuses = budgetStatuses,
            goalAnalytics = goalsWithAnalytics,
            dueRecurringCount = dueRecurringCount,
            funnyMessage = if (core.settings.funnyMessagesEnabled) extra.funnyMessage else null,
            statusSnackbar = extra.snackbar,
            isSyncingPrices = extra.isSyncing,
            isSettingsLoaded = true
        )
    }.flowOn(Dispatchers.Default)
        .combine(celebrationFlow) { baseState, (triggerId, message) ->
            baseState.copy(
                celebrationTriggerId = triggerId,
                celebrationMessage = message
            )
        }
        .combine(updateStateFlow) { baseState, updateState ->
            baseState.copy(updateState = updateState)
        }
        .combine(releaseHistoryStateFlow) { baseState, (items, loading, error) ->
            baseState.copy(
                releaseHistory = items,
                isLoadingReleaseHistory = loading,
                releaseHistoryError = error
            )
        }
        .combine(repository.journalEntriesFlow) { baseState, entries ->
            baseState.copy(journalEntries = entries)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = PildarUiState()
        )

    fun clearCelebration() {
        celebrationFlow.value = 0L to null
    }

    private fun triggerCelebration(message: String) {
        celebrationFlow.value = System.currentTimeMillis() to message
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDefaultProductCatalogSeeded()
            checkInitialReminders()
        }
    }

    private suspend fun checkInitialReminders() {
        val settings = repository.settingsFlow.first()
        val now = System.currentTimeMillis()
        val app = getApplication<Application>()

        if (settings.notificationsEnabled && settings.recurringRemindersEnabled) {
            val due = repository.recurringFlow.first().filter { it.isActive && it.nextDueMillis <= now }
            if (due.isNotEmpty()) {
                NotificationHelper.sendNotification(
                    app,
                    1001,
                    "یادآور تراکنش دوره‌ای Hedi Bank",
                    "شما ${PersianFormatters.formatDigits(due.size.toString(), settings.usePersianDigits)} تراکنش دوره‌ای سررسید شده دارید."
                )
            }
        }
        if (settings.notificationsEnabled && settings.goalRemindersEnabled) {
            val threeDays = 3L * 86_400_000L
            val upcomingGoals = repository.goalsFlow.first().filter {
                !it.isCompleted && it.reminderEnabled && (it.targetDateMillis - now) in 0L..threeDays
            }
            upcomingGoals.firstOrNull()?.let { goal ->
                NotificationHelper.sendNotification(
                    app,
                    1002,
                    "یادآور هدف مالی: ${goal.title}",
                    "تا سررسید هدف «${goal.title}» کمتر از ${PersianFormatters.formatDigits("3", settings.usePersianDigits)} روز باقی مانده است!"
                )
            }
        }
        if (settings.notificationsEnabled) {
            val dueTasks = repository.tasksFlow.first().filter {
                !it.task.isCompleted && it.task.reminderAtMillis != null && it.task.reminderAtMillis <= now
            }
            dueTasks.firstOrNull()?.let { item ->
                NotificationHelper.sendNotification(
                    app,
                    1003,
                    "یادآور یادداشت Hedi Bank",
                    item.task.title
                )
            }
        }
        // Silently check for app updates in background if a GitHub repo is configured
        val effectiveRepo = AppUpdateManager.resolveEffectiveRepo(settings.updateGithubRepo)
        if (effectiveRepo.isNotEmpty()) {
            val result = AppUpdateManager.checkLatestRelease(effectiveRepo)
            if (result is AppUpdateUiState.UpdateAvailable) {
                updateStateFlow.value = result
                if (settings.notificationsEnabled && result.info.tagName != settings.lastNotifiedUpdateTag) {
                    NotificationHelper.sendNotification(
                        app,
                        9501,
                        "آپدیت جدید Hedi Bank (${result.info.tagName})",
                        "نسخه جدید برنامه آماده است. از بخش تنظیمات بزن آپدیت تا نصب شود."
                    )
                    repository.setLastNotifiedUpdateTag(result.info.tagName)
                }
            }
        }
    }

    fun dismissFunnyMessage() {
        funnyMessageFlow.value = null
    }

    fun consumeSnackbar() {
        statusSnackbarFlow.value = null
    }

    fun triggerRandomFunnyPreview() {
        val state = uiState.value
        funnyMessageFlow.value = FunnyMessages.pickForBalance(state.overallSummary.currentBalance)
    }

    // --- First-Launch Starting Balance Onboarding ---

    fun completeInitialBalanceOnboarding(
        amountToman: Long,
        paymentMethod: PaymentMethod = PaymentMethod.BANK_CARD
    ) {
        viewModelScope.launch {
            val cleanAmount = amountToman.coerceAtLeast(0L)
            if (cleanAmount > 0L) {
                val now = System.currentTimeMillis()
                val cal = Calendar.getInstance().apply { timeInMillis = now }
                val timeText = "%02d:%02d".format(
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE)
                )
                repository.addTransaction(
                    TransactionEntity(
                        type = TransactionType.INCOME.name,
                        amountToman = cleanAmount,
                        title = "موجودی اولیه",
                        description = "مبلغ اولیه ثبت‌شده هنگام شروع کار با Hedi Bank",
                        categoryKey = TransactionCategory.OTHER_INCOME.key,
                        timestampMillis = now,
                        timeText = timeText,
                        paymentMethod = paymentMethod.name,
                        notes = ""
                    )
                )
            }
            repository.setInitialBalanceOnboardingDone(true)
            val currentSettings = repository.settingsFlow.first()
            if (cleanAmount > 0L && currentSettings.funnyMessagesEnabled) {
                funnyMessageFlow.value = FunnyMessages.pick(FunnyEvent.INCOME_ADDED)
            }
            statusSnackbarFlow.value = if (cleanAmount > 0L) {
                "موجودی اولیه با موفقیت در حساب Hedi Bank ثبت شد"
            } else {
                "خوش آمدید! هر زمان خواستید می‌توانید موجودی یا تراکنش ثبت کنید"
            }
        }
    }

    fun skipInitialBalanceOnboarding() {
        viewModelScope.launch {
            repository.setInitialBalanceOnboardingDone(true)
        }
    }

    // --- Transactions ---

    fun saveTransaction(
        existingId: Long = 0L,
        type: TransactionType,
        amountToman: Long,
        title: String,
        description: String,
        categoryKey: String,
        timestampMillis: Long,
        timeText: String,
        paymentMethod: String,
        notes: String,
        relatedGoalId: Long? = null
    ) {
        if (amountToman <= 0L || title.isBlank()) return
        viewModelScope.launch {
            val entity = TransactionEntity(
                id = existingId,
                type = type.name,
                amountToman = amountToman,
                title = title.trim(),
                description = description.trim(),
                categoryKey = categoryKey,
                timestampMillis = timestampMillis,
                timeText = timeText.trim(),
                paymentMethod = paymentMethod,
                notes = notes.trim(),
                relatedGoalId = relatedGoalId
            )

            val isEdit = existingId > 0L
            if (isEdit) {
                repository.updateTransaction(entity)
            } else {
                repository.addTransaction(entity)
            }

            // If a new transfer is linked to a goal, allocate that amount to the goal's saved progress
            var goalCompletedNow = false
            if (!isEdit && type == TransactionType.TRANSFER && relatedGoalId != null) {
                val wasCompleted = repository.goalsFlow.first().firstOrNull { it.id == relatedGoalId }?.isCompleted == true
                val updatedGoal = repository.addMoneyToGoal(relatedGoalId, amountToman)
                if (!wasCompleted && updatedGoal?.isCompleted == true) {
                    goalCompletedNow = true
                    triggerCelebration("آفرین! هدف «${updatedGoal.title}» کامل شد")
                }
            }

            val currentSettings = repository.settingsFlow.first()
            val allTransactions = repository.transactionsFlow.first()
            val allBudgets = repository.budgetsFlow.first()
            val newBalance = FinancialCalculator.calculateOverallSummary(allTransactions).currentBalance
            val budgetStatuses = FinancialCalculator.evaluateBudgets(allBudgets, allTransactions, System.currentTimeMillis())

            val triggeredBudget = if (type == TransactionType.EXPENSE) {
                budgetStatuses.firstOrNull {
                    (it.categoryKey == null || it.categoryKey == categoryKey) &&
                        it.alertLevel != BudgetAlertLevel.SAFE
                }
            } else null

            if (triggeredBudget != null && currentSettings.notificationsEnabled && currentSettings.budgetAlertsEnabled) {
                val alertTitle = if (triggeredBudget.alertLevel == BudgetAlertLevel.EXCEEDED) {
                    "هشدار عبور از بودجه: ${triggeredBudget.label}"
                } else {
                    "نزدیک شدن به سقف بودجه: ${triggeredBudget.label}"
                }
                val pct = PersianFormatters.formatPercent(triggeredBudget.progress, currentSettings.usePersianDigits)
                NotificationHelper.sendNotification(
                    getApplication(),
                    2000 + triggeredBudget.budgetId.toInt(),
                    alertTitle,
                    "تا الان $pct از سقف ${triggeredBudget.label} مصرف شده است."
                )
            }

            if (currentSettings.funnyMessagesEnabled) {
                funnyMessageFlow.value = when {
                    goalCompletedNow -> FunnyMessages.pick(FunnyEvent.GOAL_COMPLETED)
                    triggeredBudget != null -> FunnyMessages.pick(FunnyEvent.BUDGET_WARNING)
                    type == TransactionType.EXPENSE && amountToman >= 5_000_000L -> FunnyMessages.pick(FunnyEvent.HIGH_EXPENSE)
                    type == TransactionType.EXPENSE && newBalance <= 500_000L -> FunnyMessages.pick(FunnyEvent.LOW_BALANCE)
                    type == TransactionType.INCOME && newBalance >= 25_000_000L -> FunnyMessages.pick(FunnyEvent.HIGH_BALANCE)
                    type == TransactionType.INCOME -> FunnyMessages.pick(FunnyEvent.INCOME_ADDED)
                    type == TransactionType.TRANSFER && relatedGoalId != null -> FunnyMessages.pick(FunnyEvent.SAVING_MONEY)
                    type == TransactionType.TRANSFER -> FunnyMessages.pick(FunnyEvent.TRANSFER_DONE)
                    else -> FunnyMessages.pick(FunnyEvent.EXPENSE_ADDED)
                }
            }

            statusSnackbarFlow.value = if (isEdit) "تراکنش با موفقیت ویرایش شد" else "تراکنش با موفقیت ثبت شد"
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            statusSnackbarFlow.value = "تراکنش حذف و مانده حساب به‌روزرسانی شد"
        }
    }

    // --- Budgets ---

    fun saveBudget(categoryKey: String?, limitToman: Long) {
        viewModelScope.launch {
            repository.upsertBudget(categoryKey, limitToman)
            statusSnackbarFlow.value = if (limitToman > 0L) "سقف بودجه ذخیره شد" else "بودجه حذف شد"
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
            statusSnackbarFlow.value = "محدودیت بودجه حذف شد"
        }
    }

    // --- Financial Goals ---

    fun saveGoal(
        existingId: Long = 0L,
        title: String,
        targetAmountToman: Long,
        savedAmountToman: Long,
        targetDateMillis: Long,
        description: String,
        reminderEnabled: Boolean,
        isCompleted: Boolean = false
    ) {
        if (title.isBlank() || targetAmountToman <= 0L) return
        viewModelScope.launch {
            val wasCompleted = if (existingId > 0L) {
                repository.goalsFlow.first().firstOrNull { it.id == existingId }?.isCompleted == true
            } else {
                false
            }
            val completed = isCompleted || savedAmountToman >= targetAmountToman
            val entity = FinancialGoalEntity(
                id = existingId,
                title = title.trim(),
                targetAmountToman = targetAmountToman,
                savedAmountToman = savedAmountToman.coerceAtLeast(0L),
                targetDateMillis = targetDateMillis,
                description = description.trim(),
                isCompleted = completed,
                reminderEnabled = reminderEnabled
            )
            if (existingId > 0L) {
                repository.updateGoal(entity)
            } else {
                repository.addGoal(entity)
            }
            if (completed && !wasCompleted) {
                triggerCelebration("تبریک! هدف «${entity.title}» کامل شد")
            }
            val settings = repository.settingsFlow.first()
            if (settings.funnyMessagesEnabled) {
                funnyMessageFlow.value = if (completed) {
                    FunnyMessages.pick(FunnyEvent.GOAL_COMPLETED)
                } else {
                    FunnyMessages.pick(FunnyEvent.SAVING_MONEY)
                }
            }
            statusSnackbarFlow.value = if (existingId > 0L) "هدف مالی ویرایش شد" else "هدف مالی جدید ایجاد شد"
        }
    }

    fun addMoneyToGoal(goal: FinancialGoalEntity, amountToman: Long) {
        if (amountToman <= 0L) return
        viewModelScope.launch {
            val updated = repository.addMoneyToGoal(goal.id, amountToman) ?: return@launch
            val settings = repository.settingsFlow.first()
            val justCompleted = updated.isCompleted && !goal.isCompleted
            if (justCompleted) {
                triggerCelebration("تبریک! هدف «${goal.title}» به ۱۰۰٪ رسید")
            }
            if (settings.funnyMessagesEnabled) {
                funnyMessageFlow.value = if (justCompleted) {
                    FunnyMessages.pick(FunnyEvent.GOAL_COMPLETED)
                } else {
                    FunnyMessages.pick(FunnyEvent.SAVING_MONEY)
                }
            }
            if (justCompleted && settings.notificationsEnabled && settings.goalRemindersEnabled) {
                NotificationHelper.sendNotification(
                    getApplication(),
                    3000 + goal.id.toInt(),
                    "هدف مالی تکمیل شد!",
                    "تبریک! هدف «${goal.title}» با موفقیت به ۱۰۰٪ رسید."
                )
            }
            statusSnackbarFlow.value = "مبلغ به پس‌انداز هدف اضافه شد"
        }
    }

    fun toggleGoalCompleted(goal: FinancialGoalEntity) {
        viewModelScope.launch {
            val markDone = !goal.isCompleted
            val updated = goal.copy(
                isCompleted = markDone,
                savedAmountToman = if (markDone) maxOf(goal.savedAmountToman, goal.targetAmountToman) else goal.savedAmountToman
            )
            repository.updateGoal(updated)
            val settings = repository.settingsFlow.first()
            if (markDone) {
                triggerCelebration("هورا! هدف «${goal.title}» تیک خورد")
                if (settings.funnyMessagesEnabled) {
                    funnyMessageFlow.value = FunnyMessages.pick(FunnyEvent.GOAL_COMPLETED)
                }
            }
            statusSnackbarFlow.value = if (markDone) "هدف مالی به عنوان تکمیل‌شده ثبت شد" else "هدف مالی دوباره فعال شد"
        }
    }

    fun deleteGoal(goal: FinancialGoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            statusSnackbarFlow.value = "هدف مالی حذف شد"
        }
    }

    // --- Recurring Transactions ---

    fun addRecurringTransaction(
        type: TransactionType,
        amountToman: Long,
        title: String,
        categoryKey: String,
        paymentMethod: String,
        intervalDays: Int,
        nextDueMillis: Long
    ) {
        if (title.isBlank() || amountToman <= 0L) return
        viewModelScope.launch {
            repository.addRecurring(
                RecurringTransactionEntity(
                    type = type.name,
                    amountToman = amountToman,
                    title = title.trim(),
                    categoryKey = categoryKey,
                    paymentMethod = paymentMethod,
                    intervalDays = intervalDays.coerceAtLeast(1),
                    nextDueMillis = nextDueMillis
                )
            )
            statusSnackbarFlow.value = "تراکنش دوره‌ای برنامه‌ریزی شد"
        }
    }

    fun executeRecurringNow(item: RecurringTransactionEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.addTransaction(
                TransactionEntity(
                    type = item.type,
                    amountToman = item.amountToman,
                    title = item.title,
                    description = "ثبت‌شده از برنامه دوره‌ای",
                    categoryKey = item.categoryKey,
                    timestampMillis = now,
                    paymentMethod = item.paymentMethod
                )
            )
            val nextDue = PersianCalendar.addDays(maxOf(now, item.nextDueMillis), item.intervalDays)
            repository.updateRecurring(item.copy(nextDueMillis = nextDue))
            statusSnackbarFlow.value = "تراکنش دوره‌ای ثبت و سررسید بعدی به‌روزرسانی شد"
        }
    }

    fun deleteRecurring(item: RecurringTransactionEntity) {
        viewModelScope.launch {
            repository.deleteRecurring(item)
            statusSnackbarFlow.value = "تراکنش دوره‌ای حذف شد"
        }
    }

    // --- Iranian Product Price Explorer ---

    fun toggleProductFollow(product: TrackedProductEntity) {
        viewModelScope.launch {
            val nextFollow = !product.isFollowed
            repository.updateProduct(
                product.copy(
                    isFollowed = nextFollow,
                    lastNotifiedMinPrice = if (nextFollow) product.minPriceToman else product.lastNotifiedMinPrice
                )
            )
            statusSnackbarFlow.value = if (nextFollow) {
                "کالا به لیست پیگیری هشدار قیمت اضافه شد"
            } else {
                "پیگیری قیمت این کالا متوقف شد"
            }
        }
    }

    fun toggleProductInCart(product: TrackedProductEntity) {
        viewModelScope.launch {
            val nextInCart = !product.inShoppingCart
            repository.updateProduct(
                product.copy(
                    inShoppingCart = nextInCart,
                    cartQuantity = if (nextInCart) product.cartQuantity.coerceAtLeast(1) else 1
                )
            )
        }
    }

    fun updateProductCartQuantity(product: TrackedProductEntity, delta: Int) {
        viewModelScope.launch {
            val nextQty = product.cartQuantity + delta
            if (nextQty <= 0) {
                repository.updateProduct(product.copy(inShoppingCart = false, cartQuantity = 1))
            } else {
                repository.updateProduct(product.copy(inShoppingCart = true, cartQuantity = nextQty))
            }
        }
    }

    fun clearShoppingCart() {
        viewModelScope.launch {
            val inCart = uiState.value.products.filter { it.inShoppingCart }
            inCart.forEach {
                repository.updateProduct(it.copy(inShoppingCart = false, cartQuantity = 1))
            }
            statusSnackbarFlow.value = "لیست خرید پاک شد"
        }
    }

    fun updateProductPriceManually(
        product: TrackedProductEntity,
        minPriceToman: Long,
        maxPriceToman: Long,
        sourceLabel: String
    ) {
        if (minPriceToman <= 0L) return
        val normalizedMax = maxOf(minPriceToman, maxPriceToman)
        viewModelScope.launch {
            val oldMin = product.minPriceToman
            val updated = product.copy(
                minPriceToman = minPriceToman,
                maxPriceToman = normalizedMax,
                sourceLabel = sourceLabel.ifBlank { "ثبت دستی کاربر" },
                reliability = PriceReliability.USER_UPDATED.name,
                lastUpdatedMillis = System.currentTimeMillis(),
                isUserCustom = true
            )
            repository.updateProduct(updated)

            val settings = repository.settingsFlow.first()
            if (product.isFollowed && oldMin != minPriceToman && settings.notificationsEnabled && settings.priceAlertsEnabled) {
                NotificationHelper.sendNotification(
                    getApplication(),
                    4000 + product.id.toInt(),
                    "تغییر قیمت کالای دنبال‌شده: ${product.name}",
                    "بازه جدید: ${PersianFormatters.formatPriceRange(minPriceToman, normalizedMax, settings.showRialInsteadOfToman, settings.usePersianDigits)}"
                )
            }
            statusSnackbarFlow.value = "قیمت کالا با موفقیت به‌روزرسانی شد"
        }
    }

    fun addCustomProduct(
        name: String,
        categoryKey: String,
        minPriceToman: Long,
        maxPriceToman: Long,
        sourceLabel: String
    ) {
        if (name.isBlank() || minPriceToman <= 0L) return
        viewModelScope.launch {
            repository.addProduct(
                TrackedProductEntity(
                    name = name.trim(),
                    categoryKey = categoryKey,
                    minPriceToman = minPriceToman,
                    maxPriceToman = maxOf(minPriceToman, maxPriceToman),
                    sourceLabel = sourceLabel.ifBlank { "ثبت دستی کاربر" },
                    reliability = PriceReliability.USER_UPDATED.name,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    isUserCustom = true
                )
            )
            statusSnackbarFlow.value = "کالای جدید به کاوشگر قیمت اضافه شد"
        }
    }

    fun deleteProduct(product: TrackedProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            statusSnackbarFlow.value = "کالا حذف شد"
        }
    }

    fun syncPricesFromAuthorizedProvider() {
        viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            isSyncingPricesFlow.value = true
            val result = repository.syncAuthorizedPrices(settings.authorizedPriceProviderUrl)
            isSyncingPricesFlow.value = false
            when (result) {
                is PriceSyncResult.Success -> {
                    val changedTxt = PersianFormatters.formatDigits(result.changedCount.toString(), settings.usePersianDigits)
                    statusSnackbarFlow.value = "به‌روزرسانی انجام شد ($changedTxt تغییر)"
                    if (result.changedCount > 0 && settings.notificationsEnabled && settings.priceAlertsEnabled) {
                        NotificationHelper.sendNotification(
                            getApplication(),
                            4500,
                            "به‌روزرسانی قیمت کالاها",
                            "قیمت $changedTxt کالا از سرویس‌دهنده مجاز به‌روزرسانی شد."
                        )
                    }
                }
                is PriceSyncResult.NotConfigured -> statusSnackbarFlow.value = result.messageFa
                is PriceSyncResult.Error -> statusSnackbarFlow.value = result.messageFa
            }
        }
    }

    // --- Tasks & Subtasks Checklists ---

    fun saveTask(
        existingTaskId: Long = 0L,
        title: String,
        reminderAtMillis: Long?,
        subtaskTitles: List<String>,
        existingSubtasks: List<SubtaskEntity> = emptyList(),
        isCompleted: Boolean = false,
        isExpanded: Boolean = true,
        colorTag: String = "copper"
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val savedId = repository.saveTaskWithSubtasks(
                existingTaskId = existingTaskId,
                title = title,
                reminderAtMillis = reminderAtMillis,
                subtaskTitles = subtaskTitles,
                existingSubtasks = existingSubtasks,
                isCompleted = isCompleted,
                isExpanded = isExpanded,
                colorTag = colorTag
            )
            if (!isCompleted && reminderAtMillis != null && reminderAtMillis > System.currentTimeMillis()) {
                TaskReminderScheduler.schedule(
                    context = getApplication(),
                    taskId = savedId,
                    title = title.trim(),
                    triggerAtMillis = reminderAtMillis
                )
            } else {
                TaskReminderScheduler.cancel(getApplication(), savedId)
            }
            val hasFutureAlarm = !isCompleted && reminderAtMillis != null && reminderAtMillis > System.currentTimeMillis()
            statusSnackbarFlow.value = when {
                existingTaskId > 0L && hasFutureAlarm -> "یادداشت ویرایش و زنگ یادآوری تنظیم شد"
                existingTaskId > 0L -> "کار ویرایش شد"
                hasFutureAlarm -> "یادداشت ثبت و زنگ یادآوری گوشی تنظیم شد"
                else -> "کار جدید اضافه شد"
            }
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task)
            val nowCompleted = !task.isCompleted
            if (nowCompleted) {
                TaskReminderScheduler.cancel(getApplication(), task.id)
                triggerCelebration("دمت گرم! کار «${task.title}» انجام شد")
            } else if (task.reminderAtMillis != null && task.reminderAtMillis > System.currentTimeMillis()) {
                TaskReminderScheduler.schedule(
                    context = getApplication(),
                    taskId = task.id,
                    title = task.title,
                    triggerAtMillis = task.reminderAtMillis
                )
            }
        }
    }

    fun toggleTaskExpanded(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskExpanded(task)
        }
    }

    fun addSubtask(taskId: Long, title: String, currentCount: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addSubtask(taskId, title, currentCount)
        }
    }

    fun toggleSubtaskCompleted(subtask: SubtaskEntity) {
        viewModelScope.launch {
            repository.toggleSubtaskCompleted(subtask)
        }
    }

    fun deleteSubtask(subtask: SubtaskEntity) {
        viewModelScope.launch {
            repository.deleteSubtask(subtask)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            TaskReminderScheduler.cancel(getApplication(), task.id)
            repository.deleteTask(task)
            statusSnackbarFlow.value = "کار و یادآور آن حذف شد"
        }
    }

    // --- Settings ---

    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setAccentPalette(palette: AppAccentPalette) = viewModelScope.launch { repository.setAccentPalette(palette) }
    fun setIncomeSplitRules(needs: Int, wants: Int, savings: Int) = viewModelScope.launch {
        repository.setIncomeSplitRules(needs, wants, savings)
    }
    fun applySmartIncomeSplitToBudget(spendingLimitToman: Long, needsPct: Int, wantsPct: Int, savingsPct: Int) {
        viewModelScope.launch {
            repository.setIncomeSplitRules(needsPct, wantsPct, savingsPct)
            if (spendingLimitToman > 0L) {
                repository.upsertBudget(null, spendingLimitToman)
                statusSnackbarFlow.value = "سقف بودجه ماهانه بر اساس تقسیم هوشمند ثبت شد"
            } else {
                statusSnackbarFlow.value = "نسبت‌های تقسیم هوشمند ذخیره شد"
            }
        }
    }

    // --- Weekly Study Schedule & Pomodoro Focus ---

    fun saveStudyClass(
        existingId: Long = 0L,
        title: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        location: String,
        instructor: String,
        colorTag: String = "study"
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val entity = StudyClassEntity(
                id = existingId,
                title = title.trim(),
                dayOfWeek = dayOfWeek.coerceIn(0, 6),
                startTime = startTime.trim().ifBlank { "08:00" },
                endTime = endTime.trim().ifBlank { "09:30" },
                location = location.trim(),
                instructor = instructor.trim(),
                colorTag = colorTag
            )
            if (existingId > 0L) {
                repository.updateStudyClass(entity)
                statusSnackbarFlow.value = "کلاس درسی ویرایش شد"
            } else {
                repository.addStudyClass(entity)
                statusSnackbarFlow.value = "کلاس جدید به برنامه هفتگی اضافه شد"
            }
        }
    }

    fun deleteStudyClass(item: StudyClassEntity) {
        viewModelScope.launch {
            repository.deleteStudyClass(item)
            statusSnackbarFlow.value = "کلاس از برنامه هفتگی حذف شد"
        }
    }

    fun setPomodoroDurations(focusMinutes: Int, shortBreakMinutes: Int, longBreakMinutes: Int) {
        viewModelScope.launch {
            repository.setPomodoroDurations(focusMinutes, shortBreakMinutes, longBreakMinutes)
        }
    }

    fun recordCompletedPomodoroSession(courseTitle: String? = null) {
        viewModelScope.launch {
            val todayKey = PersianCalendar.today().formatShort(persianDigits = false)
            repository.recordCompletedPomodoroSession(todayKey)
            val settings = repository.settingsFlow.first()
            if (settings.notificationsEnabled) {
                val desc = if (!courseTitle.isNullOrBlank()) {
                    "یک جلسه تمرکز روی «$courseTitle» کامل شد! وقت یک استراحت کوتاه است."
                } else {
                    "یک جلسه تمرکز پومودورو کامل شد! وقت یک استراحت کوتاه است."
                }
                NotificationHelper.sendNotification(
                    getApplication(),
                    5001,
                    "آفرین! جلسه تمرکز تمام شد",
                    desc
                )
            }
            statusSnackbarFlow.value = "جلسه تمرکز با موفقیت ثبت شد"
        }
    }

    fun setFunnyMessagesEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setFunnyMessagesEnabled(enabled)
        if (!enabled) funnyMessageFlow.value = null
    }
    fun setShowRial(showRial: Boolean) = viewModelScope.launch { repository.setShowRial(showRial) }
    fun setUsePersianDigits(enabled: Boolean) = viewModelScope.launch { repository.setUsePersianDigits(enabled) }
    fun setHideBalances(hide: Boolean) = viewModelScope.launch { repository.setHideBalances(hide) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    fun setBudgetAlertsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setBudgetAlertsEnabled(enabled) }
    fun setGoalRemindersEnabled(enabled: Boolean) = viewModelScope.launch { repository.setGoalRemindersEnabled(enabled) }
    fun setRecurringRemindersEnabled(enabled: Boolean) = viewModelScope.launch { repository.setRecurringRemindersEnabled(enabled) }
    fun setPriceAlertsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setPriceAlertsEnabled(enabled) }
    fun setSelectedCity(city: String) = viewModelScope.launch { repository.setSelectedCity(city) }
    fun setUserDisplayName(name: String) = viewModelScope.launch {
        repository.setUserDisplayName(name)
        statusSnackbarFlow.value = if (name.isBlank()) "نام نمایشی پاک شد" else "سلام ${name.trim()}! خوش آمدی"
    }
    fun setAuthorizedPriceProviderUrl(url: String) = viewModelScope.launch {
        repository.setAuthorizedPriceProviderUrl(url)
        statusSnackbarFlow.value = "تنظیمات سرویس‌دهنده قیمت ذخیره شد"
    }

    // --- Daily Journal & Optional Voice Notes ---

    fun saveJournalEntry(
        existingId: Long = 0L,
        title: String,
        content: String,
        moodKey: String,
        colorTag: String,
        createdAtMillis: Long,
        voiceFilePath: String?,
        voiceDurationSeconds: Int
    ) {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isEmpty() && cleanContent.isEmpty() && voiceFilePath.isNullOrBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val entity = JournalEntryEntity(
                id = existingId,
                title = cleanTitle.ifEmpty { "یادداشت روزانه" },
                content = cleanContent,
                moodKey = moodKey,
                createdAtMillis = createdAtMillis,
                voiceFilePath = voiceFilePath,
                voiceDurationSeconds = voiceDurationSeconds.coerceAtLeast(0),
                colorTag = colorTag
            )
            if (existingId > 0L) {
                repository.updateJournalEntry(entity)
                statusSnackbarFlow.value = "خاطره با موفقیت ویرایش شد"
            } else {
                repository.addJournalEntry(entity)
                statusSnackbarFlow.value = "خاطره جدید در دفتر ثبت شد"
            }
        }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            entry.voiceFilePath?.let { path ->
                runCatching {
                    val file = File(path)
                    if (file.exists() && file.parentFile?.name == "voice_notes") {
                        file.delete()
                    }
                }
            }
            repository.deleteJournalEntry(entry)
            statusSnackbarFlow.value = "خاطره حذف شد"
        }
    }

    fun setCashOnHandToman(desiredCashToman: Long) = viewModelScope.launch {
        val clean = desiredCashToman.coerceAtLeast(0L)
        val cashNet = FinancialCalculator.calculateNetCashTransactions(repository.transactionsFlow.first())
        repository.setCashOffsetToman(clean - cashNet)
        statusSnackbarFlow.value = "مقدار پول نقد با موفقیت به‌روزرسانی شد"
    }

    fun sendTestNotification() {
        val sent = NotificationHelper.sendNotification(
            getApplication(),
            9001,
            "اعلان آزمایشی Hedi Bank",
            "Hedi Bank آماده است! یادآورهای بودجه و اهداف مالی شما فعال هستند."
        )
        statusSnackbarFlow.value = if (sent) {
            "اعلان آزمایشی ارسال شد"
        } else {
            "دسترسی اعلان در اندروید صادر نشده است"
        }
    }

    // --- Backup / Restore / Export / Reset ---

    suspend fun createBackupJson(): String = repository.createBackupJson()

    suspend fun exportCsvReport(): String {
        val settings = repository.settingsFlow.first()
        return repository.exportCsvReport(settings.usePersianDigits)
    }

    fun restoreFromBackupJson(jsonString: String) {
        viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            val result = repository.restoreFromBackupJson(jsonString)
            statusSnackbarFlow.value = result.fold(
                onSuccess = { count ->
                    "بازیابی با موفقیت انجام شد (${PersianFormatters.formatDigits(count.toString(), settings.usePersianDigits)} تراکنش)"
                },
                onFailure = { err ->
                    err.message ?: "خطا در بازیابی فایل پشتیبان"
                }
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            funnyMessageFlow.value = null
            statusSnackbarFlow.value = "تمام اطلاعات مالی برنامه با موفقیت بازنشانی شد"
        }
    }

    // --- In-App Private GitHub Release Updater ---

    fun setUpdateGithubRepo(rawInput: String) {
        viewModelScope.launch {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) {
                repository.setUpdateGithubRepo("")
                updateStateFlow.value = AppUpdateUiState.Idle
                statusSnackbarFlow.value = "آدرس ریپو بازنشانی شد"
                return@launch
            }
            val normalized = AppUpdateManager.normalizeRepoSlug(trimmed)
            if (normalized.isEmpty()) {
                statusSnackbarFlow.value = "فرمت صحیح نیست؛ مثال: username/hedi-bank"
                return@launch
            }
            repository.setUpdateGithubRepo(normalized)
            statusSnackbarFlow.value = "ریپوی آپدیت ذخیره شد: $normalized"
            checkForAppUpdate(manual = true, overrideRepo = normalized)
        }
    }

    fun checkForAppUpdate(manual: Boolean = true, overrideRepo: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val settings = repository.settingsFlow.first()
            val effectiveRepo = overrideRepo
                ?: AppUpdateManager.resolveEffectiveRepo(settings.updateGithubRepo)
            if (effectiveRepo.isEmpty()) {
                updateStateFlow.value = AppUpdateUiState.NotConfigured
                if (manual) {
                    statusSnackbarFlow.value = "ابتدا آدرس ریپو GitHub را در تنظیمات آپدیت وارد کنید"
                }
                return@launch
            }
            updateStateFlow.value = AppUpdateUiState.Checking
            val result = AppUpdateManager.checkLatestRelease(effectiveRepo)
            updateStateFlow.value = result
            if (manual) {
                when (result) {
                    is AppUpdateUiState.UpdateAvailable -> {
                        statusSnackbarFlow.value = "نسخه جدید ${result.info.tagName} آماده دانلود است"
                    }
                    is AppUpdateUiState.UpToDate -> {
                        statusSnackbarFlow.value = "برنامه به‌روز است (نسخه ${result.currentVersion})"
                    }
                    is AppUpdateUiState.Error -> {
                        statusSnackbarFlow.value = result.messageFa
                    }
                    else -> Unit
                }
            }
        }
    }

    fun loadReleaseHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            val settings = repository.settingsFlow.first()
            val effectiveRepo = AppUpdateManager.resolveEffectiveRepo(settings.updateGithubRepo)
            if (effectiveRepo.isEmpty()) {
                releaseHistoryStateFlow.value = Triple(
                    emptyList(),
                    false,
                    "ابتدا آدرس ریپو GitHub را تنظیم کنید."
                )
                return@launch
            }
            releaseHistoryStateFlow.value = Triple(releaseHistoryStateFlow.value.first, true, null)
            val result = AppUpdateManager.fetchReleaseHistory(effectiveRepo)
            result.fold(
                onSuccess = { items ->
                    releaseHistoryStateFlow.value = Triple(items, false, null)
                },
                onFailure = { err ->
                    releaseHistoryStateFlow.value = Triple(
                        releaseHistoryStateFlow.value.first,
                        false,
                        err.message ?: "خطا در دریافت تاریخچه نسخه‌ها"
                    )
                }
            )
        }
    }

    fun downloadAndInstallUpdate(info: AppUpdateInfo) {
        viewModelScope.launch {
            updateStateFlow.value = AppUpdateUiState.Downloading(info, 1)
            val result = AppUpdateManager.downloadUpdateApk(
                context = getApplication(),
                info = info,
                onProgress = { pct ->
                    updateStateFlow.value = AppUpdateUiState.Downloading(info, pct)
                }
            )
            result.fold(
                onSuccess = { apkFile ->
                    updateStateFlow.value = AppUpdateUiState.ReadyToInstall(info, apkFile)
                    installDownloadedApk(info, apkFile)
                },
                onFailure = { err ->
                    updateStateFlow.value = AppUpdateUiState.Error(
                        err.message ?: "خطا در دانلود فایل آپدیت"
                    )
                    statusSnackbarFlow.value = err.message ?: "خطا در دانلود فایل آپدیت"
                }
            )
        }
    }

    fun installDownloadedApk(info: AppUpdateInfo, apkFile: File) {
        val launched = runCatching {
            AppUpdateManager.launchApkInstaller(getApplication(), apkFile)
        }.getOrElse {
            statusSnackbarFlow.value = "امکان باز کردن نصب‌کننده نبود؛ از لینک دانلود استفاده کنید"
            false
        }
        updateStateFlow.value = AppUpdateUiState.ReadyToInstall(info, apkFile)
        if (!launched) {
            statusSnackbarFlow.value = "اجازه نصب از این برنامه را در تنظیمات اندروید فعال کنید و دوباره «نصب» را بزنید"
        }
    }

    fun openUpdateReleasePage(url: String) {
        AppUpdateManager.openReleasePage(getApplication(), url)
    }
}
