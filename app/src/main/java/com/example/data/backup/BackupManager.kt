package com.example.data.backup

import com.example.core.PersianCalendar
import com.example.core.PersianFormatters
import com.example.data.local.BudgetEntity
import com.example.data.local.FinancialGoalEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.StudyClassEntity
import com.example.data.local.SubtaskEntity
import com.example.data.local.TaskEntity
import com.example.data.local.TrackedProductEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.PriceReliability
import com.example.data.model.TransactionCategory
import com.example.data.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class TaskBackupItem(
    val task: TaskEntity,
    val subtasks: List<SubtaskEntity>
)

data class PildarBackupPayload(
    val version: Int = 4,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val transactions: List<TransactionEntity>,
    val budgets: List<BudgetEntity>,
    val goals: List<FinancialGoalEntity>,
    val recurring: List<RecurringTransactionEntity>,
    val products: List<TrackedProductEntity>,
    val tasks: List<TaskBackupItem> = emptyList(),
    val studyClasses: List<StudyClassEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList()
)

object BackupManager {

    fun serializeToJson(payload: PildarBackupPayload): String {
        val root = JSONObject()
        root.put("app", "PILDAR")
        root.put("version", payload.version)
        root.put("exportedAtMillis", payload.exportedAtMillis)

        root.put("transactions", JSONArray().apply {
            payload.transactions.forEach { tx ->
                put(JSONObject().apply {
                    put("type", tx.type)
                    put("amountToman", tx.amountToman)
                    put("title", tx.title)
                    put("description", tx.description)
                    put("categoryKey", tx.categoryKey)
                    put("timestampMillis", tx.timestampMillis)
                    put("timeText", tx.timeText)
                    put("paymentMethod", tx.paymentMethod)
                    put("notes", tx.notes)
                    if (tx.relatedGoalId != null) put("relatedGoalId", tx.relatedGoalId)
                })
            }
        })

        root.put("budgets", JSONArray().apply {
            payload.budgets.forEach { b ->
                put(JSONObject().apply {
                    if (b.categoryKey != null) put("categoryKey", b.categoryKey)
                    put("limitToman", b.limitToman)
                    put("updatedAtMillis", b.updatedAtMillis)
                })
            }
        })

        root.put("goals", JSONArray().apply {
            payload.goals.forEach { g ->
                put(JSONObject().apply {
                    put("title", g.title)
                    put("targetAmountToman", g.targetAmountToman)
                    put("savedAmountToman", g.savedAmountToman)
                    put("targetDateMillis", g.targetDateMillis)
                    put("description", g.description)
                    put("isCompleted", g.isCompleted)
                    put("reminderEnabled", g.reminderEnabled)
                    put("createdAtMillis", g.createdAtMillis)
                })
            }
        })

        root.put("recurring", JSONArray().apply {
            payload.recurring.forEach { r ->
                put(JSONObject().apply {
                    put("type", r.type)
                    put("amountToman", r.amountToman)
                    put("title", r.title)
                    put("categoryKey", r.categoryKey)
                    put("paymentMethod", r.paymentMethod)
                    put("intervalDays", r.intervalDays)
                    put("nextDueMillis", r.nextDueMillis)
                    put("isActive", r.isActive)
                })
            }
        })

        root.put("products", JSONArray().apply {
            payload.products.forEach { p ->
                put(JSONObject().apply {
                    put("name", p.name)
                    put("categoryKey", p.categoryKey)
                    put("minPriceToman", p.minPriceToman)
                    put("maxPriceToman", p.maxPriceToman)
                    put("sourceLabel", p.sourceLabel)
                    put("reliability", p.reliability)
                    put("lastUpdatedMillis", p.lastUpdatedMillis)
                    put("isFollowed", p.isFollowed)
                    put("inShoppingCart", p.inShoppingCart)
                    put("cartQuantity", p.cartQuantity)
                    put("lastNotifiedMinPrice", p.lastNotifiedMinPrice)
                    put("isUserCustom", p.isUserCustom)
                })
            }
        })

        root.put("tasks", JSONArray().apply {
            payload.tasks.forEach { item ->
                put(JSONObject().apply {
                    put("title", item.task.title)
                    put("isCompleted", item.task.isCompleted)
                    if (item.task.reminderAtMillis != null) put("reminderAtMillis", item.task.reminderAtMillis)
                    put("isExpanded", item.task.isExpanded)
                    put("createdAtMillis", item.task.createdAtMillis)
                    put("colorTag", item.task.colorTag)
                    put("subtasks", JSONArray().apply {
                        item.subtasks.forEach { st ->
                            put(JSONObject().apply {
                                put("title", st.title)
                                put("isCompleted", st.isCompleted)
                                put("sortOrder", st.sortOrder)
                            })
                        }
                    })
                })
            }
        })

        root.put("studyClasses", JSONArray().apply {
            payload.studyClasses.forEach { sc ->
                put(JSONObject().apply {
                    put("title", sc.title)
                    put("dayOfWeek", sc.dayOfWeek)
                    put("startTime", sc.startTime)
                    put("endTime", sc.endTime)
                    put("location", sc.location)
                    put("instructor", sc.instructor)
                    put("colorTag", sc.colorTag)
                    put("createdAtMillis", sc.createdAtMillis)
                })
            }
        })

        root.put("journalEntries", JSONArray().apply {
            payload.journalEntries.forEach { je ->
                put(JSONObject().apply {
                    put("title", je.title)
                    put("content", je.content)
                    put("moodKey", je.moodKey)
                    put("createdAtMillis", je.createdAtMillis)
                    put("voiceDurationSeconds", je.voiceDurationSeconds)
                    put("colorTag", je.colorTag)
                })
            }
        })

        return root.toString(2)
    }

    fun deserializeFromJson(jsonString: String): Result<PildarBackupPayload> {
        return runCatching {
            val root = JSONObject(jsonString)
            require(root.optString("app") == "PILDAR") { "فایل انتخاب‌شده پشتیبان معتبر پیلدار نیست." }

            val txList = mutableListOf<TransactionEntity>()
            val txArr = root.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until txArr.length()) {
                val o = txArr.getJSONObject(i)
                txList.add(
                    TransactionEntity(
                        type = TransactionType.fromName(o.optString("type")).name,
                        amountToman = o.optLong("amountToman", 0L).coerceAtLeast(0L),
                        title = o.optString("title", "تراکنش"),
                        description = o.optString("description", ""),
                        categoryKey = o.optString("categoryKey", TransactionCategory.OTHER_EXPENSE.key),
                        timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                        timeText = o.optString("timeText", ""),
                        paymentMethod = PaymentMethod.fromName(o.optString("paymentMethod")).name,
                        notes = o.optString("notes", ""),
                        relatedGoalId = if (o.has("relatedGoalId") && !o.isNull("relatedGoalId")) o.optLong("relatedGoalId") else null
                    )
                )
            }

            val budgetList = mutableListOf<BudgetEntity>()
            val bArr = root.optJSONArray("budgets") ?: JSONArray()
            for (i in 0 until bArr.length()) {
                val o = bArr.getJSONObject(i)
                budgetList.add(
                    BudgetEntity(
                        categoryKey = if (o.has("categoryKey") && !o.isNull("categoryKey")) o.optString("categoryKey") else null,
                        limitToman = o.optLong("limitToman", 0L).coerceAtLeast(0L),
                        updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                    )
                )
            }

            val goalList = mutableListOf<FinancialGoalEntity>()
            val gArr = root.optJSONArray("goals") ?: JSONArray()
            for (i in 0 until gArr.length()) {
                val o = gArr.getJSONObject(i)
                goalList.add(
                    FinancialGoalEntity(
                        title = o.optString("title", "هدف مالی"),
                        targetAmountToman = o.optLong("targetAmountToman", 0L).coerceAtLeast(1L),
                        savedAmountToman = o.optLong("savedAmountToman", 0L).coerceAtLeast(0L),
                        targetDateMillis = o.optLong("targetDateMillis", System.currentTimeMillis()),
                        description = o.optString("description", ""),
                        isCompleted = o.optBoolean("isCompleted", false),
                        reminderEnabled = o.optBoolean("reminderEnabled", true),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }

            val recList = mutableListOf<RecurringTransactionEntity>()
            val rArr = root.optJSONArray("recurring") ?: JSONArray()
            for (i in 0 until rArr.length()) {
                val o = rArr.getJSONObject(i)
                recList.add(
                    RecurringTransactionEntity(
                        type = TransactionType.fromName(o.optString("type")).name,
                        amountToman = o.optLong("amountToman", 0L).coerceAtLeast(0L),
                        title = o.optString("title", "تراکنش دوره‌ای"),
                        categoryKey = o.optString("categoryKey", TransactionCategory.BILLS.key),
                        paymentMethod = PaymentMethod.fromName(o.optString("paymentMethod")).name,
                        intervalDays = o.optInt("intervalDays", 30).coerceAtLeast(1),
                        nextDueMillis = o.optLong("nextDueMillis", System.currentTimeMillis()),
                        isActive = o.optBoolean("isActive", true)
                    )
                )
            }

            val prodList = mutableListOf<TrackedProductEntity>()
            val pArr = root.optJSONArray("products") ?: JSONArray()
            for (i in 0 until pArr.length()) {
                val o = pArr.getJSONObject(i)
                val minP = o.optLong("minPriceToman", 0L).coerceAtLeast(0L)
                prodList.add(
                    TrackedProductEntity(
                        name = o.optString("name", "کالا"),
                        categoryKey = o.optString("categoryKey", "other"),
                        minPriceToman = minP,
                        maxPriceToman = o.optLong("maxPriceToman", minP).coerceAtLeast(minP),
                        sourceLabel = o.optString("sourceLabel", "برآورد تقریبی"),
                        reliability = PriceReliability.fromName(o.optString("reliability")).name,
                        lastUpdatedMillis = o.optLong("lastUpdatedMillis", System.currentTimeMillis()),
                        isFollowed = o.optBoolean("isFollowed", false),
                        inShoppingCart = o.optBoolean("inShoppingCart", false),
                        cartQuantity = o.optInt("cartQuantity", 1).coerceAtLeast(1),
                        lastNotifiedMinPrice = o.optLong("lastNotifiedMinPrice", 0L),
                        isUserCustom = o.optBoolean("isUserCustom", false)
                    )
                )
            }

            val taskList = mutableListOf<TaskBackupItem>()
            val tArr = root.optJSONArray("tasks") ?: JSONArray()
            for (i in 0 until tArr.length()) {
                val o = tArr.getJSONObject(i)
                val task = TaskEntity(
                    title = o.optString("title", "کار"),
                    isCompleted = o.optBoolean("isCompleted", false),
                    reminderAtMillis = if (o.has("reminderAtMillis") && !o.isNull("reminderAtMillis")) o.optLong("reminderAtMillis") else null,
                    isExpanded = o.optBoolean("isExpanded", true),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                    colorTag = o.optString("colorTag", "copper")
                )
                val subs = mutableListOf<SubtaskEntity>()
                val stArr = o.optJSONArray("subtasks") ?: JSONArray()
                for (j in 0 until stArr.length()) {
                    val so = stArr.getJSONObject(j)
                    subs.add(
                        SubtaskEntity(
                            taskId = 0L,
                            title = so.optString("title", ""),
                            isCompleted = so.optBoolean("isCompleted", false),
                            sortOrder = so.optInt("sortOrder", j)
                        )
                    )
                }
                taskList.add(TaskBackupItem(task = task, subtasks = subs))
            }

            val studyClassList = mutableListOf<StudyClassEntity>()
            val scArr = root.optJSONArray("studyClasses") ?: JSONArray()
            for (i in 0 until scArr.length()) {
                val o = scArr.getJSONObject(i)
                studyClassList.add(
                    StudyClassEntity(
                        title = o.optString("title", "درس"),
                        dayOfWeek = o.optInt("dayOfWeek", 0).coerceIn(0, 6),
                        startTime = o.optString("startTime", "08:00"),
                        endTime = o.optString("endTime", "09:30"),
                        location = o.optString("location", ""),
                        instructor = o.optString("instructor", ""),
                        colorTag = o.optString("colorTag", "study"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }

            val journalList = mutableListOf<JournalEntryEntity>()
            val jArr = root.optJSONArray("journalEntries") ?: JSONArray()
            for (i in 0 until jArr.length()) {
                val o = jArr.getJSONObject(i)
                journalList.add(
                    JournalEntryEntity(
                        title = o.optString("title", "خاطره"),
                        content = o.optString("content", ""),
                        moodKey = o.optString("moodKey", "happy"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                        voiceFilePath = null,
                        voiceDurationSeconds = o.optInt("voiceDurationSeconds", 0).coerceAtLeast(0),
                        colorTag = o.optString("colorTag", "blush")
                    )
                )
            }

            PildarBackupPayload(
                version = root.optInt("version", 1),
                exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis()),
                transactions = txList,
                budgets = budgetList,
                goals = goalList,
                recurring = recList,
                products = prodList,
                tasks = taskList,
                studyClasses = studyClassList,
                journalEntries = journalList
            )
        }
    }

    fun buildCsvReport(transactions: List<TransactionEntity>, usePersianDigits: Boolean): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Excel/Sheets reads Persian cleanly
        sb.append('\uFEFF')
        sb.appendLine("تاریخ شمسی,ساعت,نوع,عنوان,دسته‌بندی,مبلغ (تومان),روش پرداخت,توضیحات")
        transactions.forEach { tx ->
            val date = PersianCalendar.toJalali(tx.timestampMillis).formatShort(usePersianDigits)
            val type = TransactionType.fromName(tx.type).titleFa
            val cat = TransactionCategory.fromKey(tx.categoryKey).titleFa
            val pm = PaymentMethod.fromName(tx.paymentMethod).titleFa
            val amount = if (usePersianDigits) PersianFormatters.toPersianDigits(tx.amountToman.toString()) else tx.amountToman.toString()
            val safeTitle = tx.title.replace(",", "،").replace("\n", " ")
            val safeDesc = (tx.description.ifBlank { tx.notes }).replace(",", "،").replace("\n", " ")
            sb.appendLine("$date,${tx.timeText},$type,$safeTitle,$cat,$amount,$pm,$safeDesc")
        }
        return sb.toString()
    }
}
