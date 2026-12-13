# حَكم — تفعيل «نسيت كلمة المرور» (0.8.7 -> patch)

## المشكلة
شاشة الدخول كانت تعرض سطراً ثابتاً: «لا يمكن إرسال رابط استعادة كلمة المرور حالياً…» بدل زر.
بينما كود الاستعادة موجود كاملاً في التطبيق أصلاً (خطوتا `AuthStep.FORGOT` و`AuthStep.RESET`،
ودالتا `AuthRepository.sendRecoveryCode` و`resetPassword` التي تستدعي `/auth/v1/recover`
ثم `/auth/v1/verify` ثم `PUT /auth/v1/user`). أي أن المشكلة كانت في الواجهة وفي إعدادات البريد، لا في المنطق.

## التغيير (3 ملفات + سطر واحد)
1. `AuthScreen.kt`: بدل السطر الثابت، زر `نسيت كلمة المرور؟` ينقل إلى خطوة `FORGOT`
   (يكتب بريده -> يصل رمز 6 أرقام -> يكتب الرمز وكلمة المرور الجديدة -> يدخل).
2. حذف نص `auth_forgot_unavailable` من `values/`, `values-en/`, `values-ckb/`.
3. لا تغيير في الخادم ولا في قاعدة البيانات ولا في أي شاشة أخرى.

الملفات الجاهزة للنسخ: `AuthScreen.kt` (النسخة المعدّلة كاملة) و`diffs/` (فروق موحّدة).

## التحقق
- `gradle :feature:auth:compileDebugKotlin` -> BUILD SUCCESSFUL (الوحدة التي تغيّرت تُترجم بنجاح).
- بناء APK كامل لم يكتمل على جهاز البناء الحالي (ذاكرة غير كافية لمهام KSP/Hilt لكل الوحدات).
  البناء النهائي يحتاج مفتاح توقيع الإنتاج عندكم أصلاً، فابنوه عندكم:
  `gradle :app:assembleRelease -PhakamApiUrl=https://edicrsjkrahrnfbgpexe.supabase.co -PhakamAnonKey=<publishable key>`

## ما يلزم لوصول البريد فعلاً (خارج الكود)
1. **SMTP مخصص** في Supabase (Authentication -> SMTP): مزوّد مجاني مثل Brevo (300/يوم) أو Resend،
   مع عنوان مُرسل موثّق (نطاق + سجلات SPF/DKIM). المرسل المدمج في الخطة المجانية يوصل فقط لأعضاء الفريق.
2. **القالبان** `supabase/templates/recovery.html` و`confirmation.html` (فيهما `{{ .Token }}`) يُلصقان في
   Authentication -> Emails، والعنوان: «رمز استعادة كلمة المرور — حَكم».
3. OTP length = 6، Expiry = 3600، وإبقاء «Confirm email» كما هو.
4. ملاحظة: المشروع الآن `mailer_autoconfirm=true` أي أن التسجيل يؤكد البريد تلقائياً؛ إن فُعّل تأكيد البريد
   لاحقاً فيجب أن يكون قالب التأكيد محمّلاً وإلا توقف التسجيل.
