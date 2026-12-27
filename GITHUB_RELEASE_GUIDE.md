# راهنمای ساخت و امضای APK انتشار (Release) برای کافه بازار با GitHub Actions

این پروژه یک اپلیکیشن **بومی اندروید (Kotlin + Jetpack Compose)** است (نیازی به Capacitor یا Android Studio روی سیستم شما نیست).

## مشخصات فنی پروژه
- **نام برنامه:** `Hedi Bank`
- **شناسه بسته (`applicationId`):** `com.aistudio.pildar.kzmwqx`
- **نسخه:** `versionCode = 4` ، `versionName = 1.3`
- **سطح API:** `minSdk = 24` ، `targetSdk = 36` ، `compileSdk = 36.1`
- **سیستم ساخت:** Gradle `9.3.1` + Android Gradle Plugin `9.1.1` + JDK `21`
- **مجوزها:** فقط `POST_NOTIFICATIONS` (یادآورها) و `INTERNET` (همگام‌سازی اختیاری قیمت‌ها)
- **هزینه GitHub Actions:** در طرح رایگان گیت‌هاب برای مخزن خصوصی **۲۰۰۰ دقیقه رایگان در ماه** دارید (هر بیلد لینوکسی حدود ۴ تا ۷ دقیقه مصرف می‌کند و هیچ سرویس پولی فعال نیست).

---

## گام ۱: ساخت کلید امضای انتشار (فقط یک‌بار روی سیستم خودتان)
اگر قبلاً کلید انتشار معتبر برای این برنامه دارید، **حتماً از همان کلید قبلی استفاده کنید**. در غیر این صورت، روی سیستم شخصی خودتان (نه در چت و نه در مخزن) این دستور را اجرا کنید:

```bash
keytool -genkeypair -v \
  -keystore hedibank-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

> **بسیار مهم:** فایل `hedibank-release.jks`، نام `alias` و هر دو رمز را در یک جای امن و رمزگذاری‌شده خارج از GitHub نگه دارید. فایل کلید به دلیل تنظیمات `.gitignore` هرگز نباید وارد مخزن شود. (توجه: Base64 رمزنگاری نیست، فقط کدگذاری متنی است.)

---

## گام ۲: تبدیل فایل کلید به Base64 بدون خط اضافه
- **لینوکس:**
  ```bash
  base64 -w 0 hedibank-release.jks > keystore.b64
  ```
- **مک (macOS):**
  ```bash
  base64 -i hedibank-release.jks | tr -d '\n' > keystore.b64
  ```
- **ویندوز (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("hedibank-release.jks")) | Set-Content -NoNewline keystore.b64
  ```
پس از کپی کردن محتوای `keystore.b64` در Secret گیت‌هاب، فایل موقت `keystore.b64` را پاک کنید.

---

## گام ۳: ثبت ۴ Secret در مخزن گیت‌هاب
به این مسیر در مخزن خصوصی خودتان بروید:
`GitHub Repository > Settings > Secrets and variables > Actions > New repository secret`

دقیقاً با همین ۴ نام بسازید:
1. `ANDROID_KEYSTORE_BASE64` — رشته Base64 یک‌خطی فایل کلید
2. `ANDROID_KEYSTORE_PASSWORD` — رمز فایل keystore
3. `ANDROID_KEY_ALIAS` — نام alias (پیشنهاد: `upload`؛ حتی اگر alias دیگری باشد Workflow به صورت خودکار و بدون تغییر گواهی آن را سازگار می‌کند)
4. `ANDROID_KEY_PASSWORD` — رمز کلید خصوصی

---

## گام ۴: اجرای ساخت Release و دانلود APK امضاشده
1. این پروژه را از منوی AI Studio (Export / Push to GitHub) به شاخه پیش‌فرض (`main`) مخزن خصوصی خود بفرستید.
2. در مخزن گیت‌هاب وارد تب **`Actions`** شوید.
3. از ستون سمت چپ، گزینه **`Build Signed Release APK (Cafe Bazaar)`** را انتخاب کنید.
4. دکمه **`Run workflow`** را بزنید و منتظر بمانید تا مراحل تمام شوند:
   - بررسی خودکار وجود هر ۴ Secret، دیکد کلید و صحت رمز و alias قبل از شروع کامپایل
   - اجرای تست‌های واحد و ساخت `assembleRelease`
   - بررسی امضای واقعی با `apksigner verify --verbose --print-certs`
   - انتشار نسخه جدید در بخش **Releases** گیت‌هاب بدون پاک شدن یا بازنویسی نسخه‌های قبلی (هر بیلد با تگ یکتا مثل `v1.1` یا `v1.1-build2` ذخیره می‌شود)
   - نمایش تاریخچه کامل نسخه‌ها و آپدیت مستقیم داخل تنظیمات برنامه
5. فایل APK نسخه جدید را از بخش **Releases** دانلود کنید یا در نسخه‌های بعدی اجازه دهید خود برنامه آن را دریافت و نصب کند.

> برای ساخت آزمایشی قبل از تنظیم Secretها، Workflow جداگانه **`Build Debug Test APK (Test Only - Not for Store)`** در همین بخش Actions آماده است.
