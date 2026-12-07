# الورديات بلس - Wardiyati Plus (Android)
تطبيق أندرويد حقيقي كامل: WebView يعرض `app/src/main/assets/index.html` (ملفك بعد التعديلات) + طبقة أندرويد أصلية (Kotlin) للتنبيهات الدقيقة.

## التعديلات المطلوبة (تمت)
- كود التفعيل الجديد: `442-244-2412-1224` (مخزّن كهاش `1719cef222e39c` بنفس دالة `c53` الأصلية - الإدخال يتجاهل الشرطات).
- تنبيه الصلاة على النبي صلى الله عليه وسلم: **صوت فقط، بدون أي إشعار** - لا Notification، لا Banner، لا اهتزاز. وهو التنبيه الوحيد بهذا السلوك. يعمل في وضع الخمول (Doze) عبر `setExactAndAllowWhileIdle` + خدمة Foreground + WakeLock جزئي أثناء تشغيل الصوت.
- باقي التنبيهات (الوردية / البريك / الأذان / اقتربت الصلاة) تعمل كالمعتاد: إشعار + رنين + شاشة تنبيه كاملة.

## الأذونات (تُطلب عند أول تشغيل من PermissionActivity)
1. `POST_NOTIFICATIONS` - إرسال الإشعارات
2. `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` - الرنين في المعاد بالضبط حتى في الخمول
3. `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` - تجاوز حماية البطارية
4. `FOREGROUND_SERVICE` + `WAKE_LOCK` + `RECEIVE_BOOT_COMPLETED` - العمل في الخلفية + إعادة الجدولة بعد إعادة التشغيل
5. حفظ البيانات محلياً: WebView `localStorage` + `SharedPreferences` للأحداث - تبقى بعد إغلاق الهاتف / إعادة التشغيل (مع `allowBackup`).

## البناء على GitHub (Actions)
1. أنشئ repo جديد على GitHub وارفع كل محتويات هذا الـ ZIP (وليس مجلد الـ ZIP نفسه).
2. تأكد أن ملف `gradlew` موجود وقابل للتنفيذ - هو الملف القياسي من Android Studio. إن لم يكن موجوداً، أنشئ مشروعاً جديداً في Android Studio وانسخ منه `gradlew` + `gradle/wrapper/gradle-wrapper.jar`.
3. من تبويب Actions فعّل الـ workflow - سيبني APK تلقائياً عند كل push.
4. نزّل الـ APK من Artifacts.

## البناء محلياً
```
./gradlew assembleDebug
# أو من Android Studio: Build > Build APK(s)
```

## اختبار الصلاة على النبي
- فعّل التذكير من داخل التطبيق، اختر 1 مرة/ساعة، اقفل الشاشة وفعّل وضع الخمول - ستسمع الصوت فقط بدون أي إشعار في شريط الإشعارات.
