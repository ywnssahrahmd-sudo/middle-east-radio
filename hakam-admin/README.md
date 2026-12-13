# حَكم — تطبيق الإدارة (HAKAM Admin)

تطبيق أندرويد أصلي (Kotlin + Jetpack Compose) لإدارة تطبيق حَكم، يعمل على نفس خادم Supabase
الذي يستخدمه التطبيق ولوحة الويب: `edicrsjkrahrnfbgpexe.supabase.co`.

## الدخول
- بحساب مشرف Supabase (بريد + كلمة مرور). لا يوجد أي مفتاح سري داخل التطبيق — فقط المفتاح العام
  (publishable) نفسه الموجود في تطبيق حَكم.
- بعد الدخول يتحقق التطبيق من صلاحية المشرف باستدعاء `admin_web_dashboard`؛ أي حساب غير مشرف يُرفض
  على الخادم (42501) ولا تُفتح أي شاشة.
- كل العمليات تمر عبر دوال الخادم المحمية بـ `public.is_admin()` وتُسجَّل في `admin.audit_log`.

## الشاشات
| الشاشة | الدوال |
|---|---|
| لوحة التحكم | admin_web_dashboard |
| المستخدمون | admin_web_list_users, admin_web_user_detail, admin_web_set_user_status, admin_web_adjust_points |
| الرسائل | admin_web_preview_audience, admin_web_create_announcement, admin_web_list_announcements, admin_web_revoke_announcement |
| الإحصائيات | admin_web_stats |
| الجوائز والطلبات | admin_web_list_claims, admin_update_claim, admin_web_update_prize_tier, admin_web_set_catalog_active, admin_set_budget |
| المباريات | admin_web_list_fixtures, admin_create_fixture, admin_enter_result, admin_rescore_fixture, admin_reschedule_fixture, admin_set_fixture_status, admin_web_update_fixture, admin_web_delete_fixture, admin_upsert_league, admin_upsert_team |

## ملاحظات
- الجوائز **سجلات فقط**: لا يوجد أي تحويل رصيد تلقائي. الدفع يبقى يدوياً خارج التطبيق ويُسجَّل بحالة
  `paid` مع رقم مرجع.
- لا توجد بيانات وهمية: كل شاشة تعرض ما في قاعدة البيانات فقط، وتعرض خطأ الخادم كما هو.
- الشاشة تعمل بالعربية RTL بهوية حَكم (أسود/أخضر/ذهبي).

## البناء
```
export JAVA_HOME=<jdk17>
echo "sdk.dir=<android-sdk>" > local.properties
gradle :app:assembleDebug
```

## التوقيع
نسخة الإصدار تُوقَّع بمفتاح خاص خارج المستودع (keystore.properties + jks). المسار الافتراضي
`/downloads/keys/keystore.properties` ويمكن تغييره بـ `-PhakamAdminKeystoreProps=/path` أو
متغير البيئة `HAKAM_ADMIN_KEYSTORE_PROPS`. المفتاح محفوظ في خزنة Instinct ولا يُرفع للمستودع.
