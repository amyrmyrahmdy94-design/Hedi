package com.example.core

import kotlin.random.Random

enum class FunnyEvent {
    HIGH_BALANCE,
    LOW_BALANCE,
    HIGH_EXPENSE,
    SAVING_MONEY,
    GOAL_COMPLETED,
    INCOME_ADDED,
    EXPENSE_ADDED,
    TRANSFER_DONE,
    BUDGET_WARNING
}

object FunnyMessages {
    private val catalog: Map<FunnyEvent, List<String>> = mapOf(
        FunnyEvent.HIGH_BALANCE to listOf(
            "ماشاالله! بانک مرکزی هم باید ازت مشاوره بگیره!",
            "چه موجودی خفنی! حواست باشه چشم نخوره!",
            "پیلدار واقعی خودتی؛ دیگه اسم رمزت رو می‌ذاریم گنج قارون!",
            "با این موجودی، قلکت الان داره افتخار می‌کنه بهت!"
        ),
        FunnyEvent.LOW_BALANCE to listOf(
            "در حال حاضر حتی قلک هم ازت پولدارتره!",
            "اوضاع موجودی یکم رژیمی شده؛ فعلاً سمت کافه نرو!",
            "موجودی در حالت ذخیره‌سازی انرژی قرار گرفت؛ وقتش رسیده درآمد جدید بزنی!",
            "جیب‌ها دارن اکو می‌دن! یه نفس عمیق بکش و بودجه رو بچین!"
        ),
        FunnyEvent.HIGH_EXPENSE to listOf(
            "داداش پولات کجا میرن؟ GPS روشن کنیم؟",
            "کارت بانکی داره ازت تقاضای مرخصی استعلاجی می‌کنه!",
            "این خرج سنگین بود؛ امیدوارم حداقل خیلی کیف داده باشه!",
            "سرعت خروج پولت از سرعت اینترنت فیبر نوری بیشتر شد!"
        ),
        FunnyEvent.SAVING_MONEY to listOf(
            "بالاخره یکی پیدا شد با پولش قهر نباشه!",
            "آفرین! هر قدم کوچیک سمت هدف، یه پیروزی بزرگه!",
            "قلک هوشمندت لبخند زد؛ همین فرمون رو ادامه بده!",
            "پس‌انداز ثبت شد! نسخه آینده‌ی خودت همین الان برات دست زد!"
        ),
        FunnyEvent.GOAL_COMPLETED to listOf(
            "تبریک! تو از مرحله ولخرجی عبور کردی!",
            "ایول! هدفت تیک خورد و رسماً استاد مدیریت مالی شدی!",
            "دمت گرم! این هدف رو با اقتدار زدی به تور!",
            "هدف مالی کامل شد؛ وقتشه یه هدف بزرگ‌تر بچینی!"
        ),
        FunnyEvent.INCOME_ADDED to listOf(
            "به‌به! پول نو اومد تو حساب؛ حواست باشه سریع فرار نکنه!",
            "درآمد ثبت شد! پیلدار همین لحظه حالش خیلی خوب شد!",
            "نوش جونت! یه بخشش رو هم بذار کنار برای روز مبادا!",
            "ورودی جدید ثبت شد؛ الان دیگه با خیال راحت‌تر نفس بکش!"
        ),
        FunnyEvent.EXPENSE_ADDED to listOf(
            "هزینه ثبت شد! شفافیت مالی یعنی همین!",
            "دمت گرم که ریز خرج‌ها رو می‌نویسی؛ دیگه آخر ماه تعجب نمی‌کنی!",
            "ثبت شد! هر تومنی که ردیابی بشه، نصف راه کنترلشه!",
            "خروجی ثبت شد؛ پیلدار حواسش به تعادل بودجه‌ت هست!"
        ),
        FunnyEvent.TRANSFER_DONE to listOf(
            "انتقال وجه با موفقیت ثبت شد؛ پول از این جیب رفت اون جیب!",
            "جابه‌جایی تمیز انجام شد؛ بدون اینکه حساب‌وکتاب به‌هم بریزه!",
            "انتقال ثبت شد؛ مدیریت حساب‌ها مثل ساعت سوئیسی!"
        ),
        FunnyEvent.BUDGET_WARNING to listOf(
            "هشدار دوستانه پیلدار: داری به خط قرمز بودجه نزدیک می‌شی!",
            "ترمز دستی بودجه رو یکم بکش؛ هنوز چند روز تا آخر ماه مونده!",
            "آژیر بودجه روشن شد! قبل از خرید بعدی یه لحظه مکث کن!"
        )
    )

    fun pick(event: FunnyEvent, random: Random = Random.Default): String {
        val list = catalog[event].orEmpty()
        if (list.isEmpty()) return "پیلدار؛ پولاتو جمع کن، قبل از اینکه جمع‌ت کنن!"
        return list[random.nextInt(list.size)]
    }

    fun pickForBalance(balanceToman: Long, random: Random = Random.Default): String {
        return when {
            balanceToman >= 25_000_000L -> pick(FunnyEvent.HIGH_BALANCE, random)
            balanceToman <= 500_000L -> pick(FunnyEvent.LOW_BALANCE, random)
            else -> pick(FunnyEvent.SAVING_MONEY, random)
        }
    }
}
