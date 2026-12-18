# GOLD AI PRO v0.2.0

مزود البيانات: XAUS API مجاني ولا يحتاج مفتاح API.
- السعر الفوري: `https://xaus.com/api/v1/spot?currency=USD&unit=oz&compact=1`
- الشموع: `https://xaus.com/api/v1/chart?symbol=xau&range=5d&interval=5m`
- التوثيق: https://xaus.com/api/

يتحقق التطبيق من حالة المصدر وعمر السعر، ويجلب شموع 5 دقائق. محرك التحليل يحسب EMA20/50 وRSI14 وMACD Histogram وATR14، ثم ينتج BUY/SELL/WAIT ومستويات مرجعية مبنية على ATR.

تنبيه: هذا محرك قواعد فنية أولي وليس ذكاءً اصطناعياً متعلماً. السعر مرجعي mid-market وليس سعر تنفيذ وسيط، والشموع لا تمثل بالضرورة وسيطك ولا توفر حجماً مركزياً موثوقاً. لا يوجد بعد تحليل متعدد الفريمات أو فلتر أخبار أو SMC مؤسسي. اختبر تاريخياً وتجريبياً قبل أي استخدام مالي.

بناء APK: افتح المشروع في Android Studio مع JDK 17، نفّذ Gradle Sync، ثم Build > Build Bundle(s) / APK(s) > Build APK(s). ملف debug عادة في `app/build/outputs/apk/debug/app-debug.apk`.
