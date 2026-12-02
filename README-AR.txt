مشروع Android Studio لتطبيق «نحن مسلمون»

مهم قبل الاستخدام:
1) هذا مشروع مصدر Android Studio وليس APK جاهزاً. افتح المجلد في Android Studio ثم Build > Build APK(s).
2) أضف تسجيلاً تملكه أو لديك إذن باستخدامه باسم app/src/main/res/raw/adhan.mp3 (أو استبدل adhan.wav مع تعديل R.raw.adhan في AdhanPlaybackService إلى R.raw.adhan). لا يوجد تسجيل أذان مرفق؛ الملف الحالي صامت للاختبار البنيوي فقط.
3) واجهة الموقع الأصلية مضمّنة في app/src/main/assets/index.html.
4) جسر أندرويد متاح من JavaScript باسم NahnuNative:
   NahnuNative.schedulePrayer('الفجر', timestampMilliseconds)
   NahnuNative.cancelPrayer('الفجر')
   NahnuNative.testAdhan()
5) يجب ربط أوقات الصلاة التي يحسبها الموقع بهذه الدوال عند تفعيل الأذان وعند تحديث المواقيت. لا يتم ذلك تلقائياً بعد بمجرد استيراد المشروع.
6) يلزم طلب إذن الإشعارات في Android 13+ وإذن المنبهات الدقيقة في Android 12+، والسماح للتطبيق بالعمل دون قيود البطارية من إعدادات الهاتف. بعض الشركات قد تؤخر التنبيهات.
7) إعادة جدولة المواقيت بعد إعادة تشغيل الهاتف تحتاج حفظ أوقات الصلاة/إعادة حسابها ثم استدعاء schedulePrayer؛ BootReceiver موجود كنقطة ربط لكنه لا يعيد الجدولة وحده.
8) اختبر صوت الأذان عبر زر تجريبي بعد إضافة ملف صوت حقيقي. لا تعتبره جاهزاً قبل اختبار الجهاز فعلياً.

التقنيات: Android Java + WebView + AlarmManager exact alarms + Foreground Media Playback Service.
