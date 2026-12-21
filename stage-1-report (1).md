# الشامي ستور — تطبيق Android Native
## تقرير المرحلة الأولى: فحص الموقع، بنية التطبيق، وخطة الملفات

- المستودع المفحوص: `alshamistore7-sys/https-alshami-store-netlify-app-2fd725d1` (آخر إيداع `14aee41`).
- طريقة الفحص: نسخة قراءة فقط في مجلد مؤقت. لم يُعدَّل المستودع ولم يُرسل إليه شيء.
- حدود الفحص: قرأت **ملفات المستودع فقط**. لم أتصل بقاعدة البيانات الحية، فلم أرَ البيانات الفعلية (المنتجات، العملات المفعلة، هوية المتجر المحفوظة) ولا أي تغيير أُجري على القاعدة خارج ملفات المستودع.

---

## 1. بنية الموقع وتقنياته

| البند | ما وُجد |
|---|---|
| الإطار | TanStack Start (React 19 + TypeScript + Vite) مع عرض من الخادم |
| الواجهة | Tailwind CSS 4، مكونات Radix، واجهة عربية RTL |
| الخلفية السحابية | **Lovable Cloud** (مبنية على Supabase) عبر `@supabase/supabase-js` |
| الدخول | Supabase Auth + مكتبة `@lovable.dev/cloud-auth-js` لدخول Google |
| المخطط | 15 ملف migration في `drizzle/migrations` (0000 → 0014) + أنواع مولّدة في `src/integrations/supabase/types.ts` |
| دوال الخادم | 4 دوال (`createServerFn`) أهمها `getPublicCatalog`، ومسار `/media/*` للصور |
| Edge Functions | لا توجد |
| الاختبارات | Vitest (نحو 97 اختباراً حسب سجل المشروع) |

**ملاحظة مهمة:** قاعدة الموقع تُدار عبر Lovable Cloud. لذلك مفتاح `service_role` وكلمة مرور القاعدة غير متاحين أصلاً، والتطبيق لا يحتاجهما. الاتصال يكون بعنوان المشروع والمفتاح العام (publishable) فقط، وكل الحماية من سياسات RLS.

**تنبيه أمني:** ملف `.env` مرفوع داخل المستودع ويحتوي عنوان المشروع والمفتاح العام. المفتاح العام غير سري بطبيعته، لكن المستودع نفسه متاح للقراءة علناً (نسخته دون أي تسجيل دخول). إن لم يكن ذلك مقصوداً فاجعله خاصاً.

---

## 2. الجداول (19 جدولاً في المخطط `public`)

الأنواع المولّدة مطابقة لملفات migrations: نفس الجداول ونفس الدوال.

| الجدول | الحقول | ملاحظات |
|---|---|---|
| `products` | id (نص), name, description, brand (نص), brand_id (uuid), category (نص), subcategory_id, price, cost_price, old_price, sku (فريد), barcode, stock, images (jsonb), notes (jsonb), variants (jsonb), size_label, in_stock, is_new, is_best_seller, is_featured, is_recommended, rating, reviews_count, is_active, ingredients, usage_instructions, created_at, updated_at | `is_active` يستخدم للإخفاء وللحذف الناعم معاً |
| `categories` | id (نص), parent_id, name, description, image, sort_order, is_visible, type (product/blog/mixed), icon, color, seo_title, seo_description, seo_keywords, created_at | شجرة عبر `parent_id` مع منع الدورات |
| `brands` | id (uuid), name, image, sort_order, is_visible, slug (فريد), category_id, description, icon, color, seo_title, seo_description, created_at | |
| `product_options` | id, kind (color/size), label, color_hex, sort_order, is_visible, created_at | قائمة مرجعية للألوان والأحجام |
| `orders` | id, order_number (فريد), user_id, original_user_id, customer_name, customer_phone, customer_email, city, address, notes, currency, exchange_rate, subtotal, shipping, discount, total, total_cost, status, payment_method, payment_method_id, payment_label, coupon_code, zone_id, zone_path, idempotency_key (فريد), created_at, updated_at | الحالات: pending, confirmed, preparing, shipped, delivered, cancelled |
| `order_items` | id, order_id, product_id, product_name, variant_label, image, quantity, unit_price, unit_cost, created_at | لقطة ثابتة وقت الطلب |
| `order_events` | id, order_id, status, note, actor_id, created_at | سجل حالات الطلب |
| `customers` | id, user_id (فريد), original_user_id, name, email (فريد), phone, avatar_url, default_address, created_at | |
| `notifications` | id, user_id, is_admin, title, body, type, link, is_read, created_at | تُنشأ من القاعدة فقط |
| `coupons` | id, code (فريد), title, discount_type (percent/fixed), value, min_subtotal, product_ids[], category_ids[], starts_at, ends_at, max_uses, used_count, is_visible, created_at | |
| `banners` | id, title, subtitle, image, link, placement, starts_at, ends_at, sort_order, is_visible, created_at | |
| `reviews` | id, product_id, user_id, author_name, rating (1–5), comment, status (pending/approved/hidden), reply, created_at | |
| `delivery_zones` | id, parent_id, level (governorate/district/area/neighborhood), name, fee, eta, sort_order, is_visible, created_at | شجرة، والرسوم تورَّث من الأب |
| `payment_methods` | id, name, description, logo, instructions, account_details, kind (cod/manual), sort_order, is_visible, created_at | لا يوجد دفع إلكتروني بالبطاقة |
| `app_settings` | key, value (jsonb), updated_at | المفاتيح: currency, rates, contact, store_profile, currencies وغيرها |
| `user_roles` | user_id, role (owner/admin/staff/viewer) | |
| `staff_permissions` | user_id, section, can_edit | صلاحيات الموظف لكل قسم |
| `audit_logs` | id, actor_id, table_name, action, row_id, old_data, new_data, created_at | يُملأ تلقائياً بمشغلات |
| `migration_identities` | original_user_id, email, auth_user_id, profile, created_at | خاص بالخادم فقط، لا يصل إليه التطبيق |

### العلاقات
- `order_items.order_id → orders.id` (حذف تتابعي)، `order_items.product_id → products.id` (يصبح فارغاً عند حذف المنتج).
- `order_events.order_id → orders.id`، `reviews.product_id → products.id`.
- `categories.parent_id → categories.id`، `delivery_zones.parent_id → delivery_zones.id`، `brands.category_id → categories.id`.
- `user_roles.user_id → auth.users.id`.
- **روابط بلا قيد مرجعي في القاعدة** (يجب التعامل معها بحذر في التطبيق): `products.category`، `products.subcategory_id`، `products.brand_id`، `orders.zone_id`، `orders.payment_method_id`، `orders.user_id`.

### شكل `products.variants` (jsonb)
مصفوفة عناصر: `id`, `type` (size أو color), `label`, `colorHex`, `price`, `image`, `stock`, `available`.
في السلة والطلب يُرسل الخيار بصيغة `معرف_الحجم` أو `معرف_الحجم|معرف_اللون`.

---

## 3. الدوال (RPC) والمشغلات

| الدالة | من يستدعيها | الوظيفة |
|---|---|---|
| `place_order(input jsonb)` | زائر ومسجّل | إنشاء الطلب بشكل ذري: يتحقق من الهاتف، المخزون، الخيارات، الكوبون، منطقة التوصيل، طريقة الدفع، ثم يحسب الأسعار **من القاعدة** ويخصم المخزون |
| `track_order(number, phone)` | زائر ومسجّل | يعيد رقم الطلب وحالته وتاريخه فقط |
| `preview_coupon(coupon_code, items)` | زائر ومسجّل | معاينة الخصم قبل الطلب |
| `zone_fee(zone)` | زائر ومسجّل | الرسوم والمدة والمسار لمنطقة التوصيل |
| `admin_role()` / `is_admin()` | مسجّل | دور المستخدم الحالي |
| `can_view(section)` / `can_edit(section)` | مسجّل | صلاحية القسم |
| `admin_list_team()` | من يملك عرض قسم users | قائمة الفريق |
| `admin_set_member(email, role, perms)` | المالك فقط | تعيين دور وصلاحيات |
| `link_imported_identity()` | مسجّل | ربط حساب قديم مستورد |
| `coupon_discount`, `media_section` | داخلية | لا تُستدعى من التطبيق |

**حقول `place_order`:** `customerName`, `customerPhone`, `customerEmail`, `city`, `address`, `notes`, `currency`, `items[{productId, quantity, variantId}]`, `idempotencyKey` (20 حرفاً على الأقل), `paymentMethodId` أو `payment: "cod"`, `zoneId`, `coupon`.
**النتيجة:** `ok`, `orderNumber`, `total`, `discount`, `shipping`.

قواعد مثبتة داخل الدالة يجب أن يطابقها التطبيق في العرض فقط (القرار للقاعدة):
- الهاتف يمني: `7` ثم أحد `0,1,3,7,8` ثم 7 أرقام، ويُحفظ بصيغة `+967…`.
- الكمية 1–99، والسلة 1–100 صنف.
- التوصيل: رسوم المنطقة إن وُجدت، وإلا مجاني عند 300 ريال سعودي فأكثر، وإلا 25.
- رقم الطلب بصيغة `SH-XXXXXXXXXX`.
- إعادة الإرسال بنفس `idempotencyKey` ونفس الهاتف تعيد نفس الطلب دون تكرار.

**مشغلات:** تسجيل تغييرات الإدارة في `audit_logs`، تسجيل حالات الطلب في `order_events`، إشعار العميل عند تغير الحالة، التحقق من إعدادات المتجر والعملات، منع الدورات في الأقسام والمناطق، حماية سعر المنتج (غير المالك لا يحفظ سعراً صفرياً أو أقل من التكلفة)، وتعيين المالك الرئيسي تلقائياً من بريد مثبت في القاعدة.

---

## 4. سياسات RLS والصلاحيات

RLS مفعّل على كل الجداول.

| الجدول | الزائر | العميل المسجّل | فريق المتجر |
|---|---|---|---|
| `products` | قراءة النشط فقط | قراءة النشط | كتابة بصلاحية `products` |
| `categories`, `brands`, `product_options` | قراءة الظاهر | قراءة الظاهر | قسم `catalog` |
| `banners` | قراءة الظاهر | قراءة الظاهر | قسم `marketing` |
| `delivery_zones` | قراءة الظاهر | قراءة الظاهر | قسم `delivery` |
| `payment_methods` | قراءة الظاهر | قراءة الظاهر | قسم `payments` |
| `reviews` | المعتمدة فقط | المعتمدة + تقييماته، وإضافة تقييم بحالة pending | قسم `reviews` |
| `orders` | لا شيء (الإنشاء عبر `place_order` فقط) | طلباته فقط | عرض بصلاحية `orders`، والتعديل **لعمودي `status` و`updated_at` فقط** |
| `order_items`, `order_events` | لا شيء | التابعة لطلباته | حسب صلاحية الطلبات |
| `customers` | لا شيء | سجله فقط (قراءة، إضافة، تعديل) | عرض بصلاحية `customers` |
| `notifications` | لا شيء | إشعاراته (قراءة وتعليم كمقروء) | إشعارات الإدارة |
| `coupons` | لا شيء | **لا قراءة مباشرة** (المعاينة عبر `preview_coupon`) | قسم `marketing` |
| `app_settings` | المفاتيح العامة الخمسة | نفسها | الباقي بصلاحية `settings` |
| `user_roles`, `staff_permissions` | لا شيء | سجله فقط | التعديل عبر `admin_set_member` للمالك |
| `audit_logs` | لا شيء | لا شيء | من يملك عرض `users` |

**الأدوار:** `owner` كل شيء، `admin` كل شيء عدا تعديل المستخدمين، `viewer` عرض فقط عدا المستخدمين، `staff` حسب `staff_permissions`.
**الأقسام المعرّفة في القاعدة:** products, catalog, orders, marketing, reviews, delivery, payments, settings, customers, users.
أعضاء الفريق (غير المالك) لا يستطيعون استخدام الكوبونات.

---

## 5. الدخول (Authentication)

- بريد وكلمة مرور: تسجيل، دخول، استعادة كلمة المرور، تحديثها. يعمل مباشرة من Android.
- تأكيد البريد مطلوب عملياً: الطلب لا يُربط بالحساب إلا إذا كان البريد مؤكداً.
- دخول Google في الموقع يمر عبر وسيط Lovable الخاص بالمتصفح. **لم أتحقق** من إمكانية استخدامه من تطبيق Android، ويُحسم ذلك في مرحلة الربط. الخطة الآمنة: البدء بالبريد وكلمة المرور.
- لا يوجد دخول برقم الهاتف.

## 6. التخزين (Storage)

- حاوية واحدة خاصة: `store-media` (إنشاؤها غير موجود في ملفات migrations).
- المجلدات: `products/`, `variants/`, `categories/`, `brands/`, `banners/`, `payment_methods/`, `store_profile/`, `settings/`, `logo/`, `favicon/`.
- القراءة: مجلدات الكتالوج الأربعة الأولى مقروءة للجميع عبر روابط موقّعة. الباقي للفريق حسب القسم.
- الرفع والحذف: حسب صلاحية القسم المطابق للمجلد. الحد 10 ميجابايت للصورة.
- قيمة الصورة المحفوظة إما **مسار داخل الحاوية** أو **رابط https كامل** (جزء من الصور ما زال على روابط خارجية حسب سجل المشروع). التطبيق يجب أن يدعم الشكلين.

## 7. العملات وأسعار الصرف

- كل الأسعار والطلبات محفوظة **بالريال السعودي** كمرجع محاسبي.
- العملات في `app_settings` بالمفتاح `currencies`: `defaultCode` و`items[{code, label, symbol, rate, enabled}]`.
- القاعدة تفرض بقاء SAR مفعّلاً بسعر 1. القيم الافتراضية في الكود: SAR، YER (140)، USD (0.266)، AED (0.979)، والعملة الافتراضية للعرض YER.
- التحويل للعرض فقط: `المبلغ × rate`، والريال اليمني يُقرَّب لعدد صحيح والباقي لخانتين.
- الطلب يحفظ `currency` و`exchange_rate` وقت الشراء، والمبالغ تبقى بالريال السعودي.

## 8. هوية المتجر

- الاسم: «الشامي ستور للعطور والتجميل».
- `store_profile` يحتوي: name, logoUrl, faviconUrl, primaryColor, secondaryColor, backgroundColor, accentColor, font, tagline, aboutTitle, aboutText, phone, whatsapp, email, address, hours, instagram, facebook, x, tiktok.
- ألوان الموقع في ملف التنسيق: تركوازي `#157A7D`، عنابي `#6E2246`، خلفية `#F8FBFC`. الافتراضي في الإعدادات: `#168F8F` و`#55233F`. ملف التثبيت: `#6B2F4F` و`#FCFAF6`.
- الخطوط المسموحة في القاعدة: Cairo, Tajawal, Marhey.
- **الشعار:** `alshami-official-logo.jpg` (27 كيلوبايت). الموجود في المستودع ملف إشارة فقط، والصورة نفسها محفوظة على خوادم Lovable. توجد أيقونة `public/icons/icon-192x192.png`.

### فروق عن طلبك تحتاج قرارك
1. **الذهبي الهادئ والأبيض الكريمي** غير معرّفين كألوان في الموقع الحالي.
2. **El Messiri** غير مستخدم في الموقع، والقاعدة ترفض حفظه كخط للمتجر.
3. ثلاث قيم مختلفة قليلاً للتركوازي والعنابي داخل الموقع نفسه.

## 9. الدفع والتوصيل

- الدفع: نوعان فقط، عند الاستلام (`cod`) ويدوي (`manual`: تحويل مع تعليمات وبيانات حساب). لا يوجد بوابة دفع.
- التوصيل: شجرة مناطق من أربعة مستويات، مزروعة بمحافظات اليمن، والرسوم تُؤخذ من أقرب مستوى له رسم.

---

## 10. ما طلبته ولا يوجد له مكان في قاعدة الموقع

هذه البنود لا يمكن بناؤها «متوافقة مع القاعدة الحالية» دون إضافة جداول، وأنت طلبت عدم تعديل القاعدة:

| المطلوب | الوضع في الموقع |
|---|---|
| الموردون والمشتريات | لا يوجد أي جدول |
| الفواتير المحفوظة | تُرسم من بيانات الطلب، ولا جدول لها |
| سجل حركات المخزون وتعديل الكميات الآمن | غير موجود، ومؤجل في الموقع نفسه |
| المفضلة والسلة | محفوظتان في المتصفح فقط، لا في القاعدة |
| إشعارات الدفع (Push) | غير موجودة، الإشعارات صفوف داخل القاعدة فقط |
| الباركود | حقل نصي فقط `barcode` |
| العروض | عبر `old_price` والبنرات، لا جدول عروض |
| النسخ الاحتياطي الكامل | يتم من Lovable Cloud، والموقع يصدّر CSV فقط |
| تعديل بيانات الطلب | القاعدة تسمح بتغيير الحالة فقط |
| الولاء والسلات المتروكة | غير موجودة |

اقتراحي: هذه البنود تُبنى في التطبيق كواجهات **محلية على الجهاز** بعلامة واضحة «غير مرتبط بالموقع بعد»، أو تؤجَّل إلى أن تعتمد إضافتها في القاعدة من مشروع الموقع نفسه.

---

## 11. قيد مهم على التنفيذ هنا

- هذه البيئة لا تحتوي JDK ولا Gradle ولا Android SDK (تحققت فعلياً). **لا أستطيع بناء التطبيق أو تشغيله أو اختباره هنا**، ولن أدّعي نجاح أي بناء.
- المعاينة داخل Lovable لا تعرض تطبيقات Kotlin.
- ما أستطيعه: كتابة ملفات المشروع كاملة بمساراتها، ومراجعتها قراءةً، وتسليمها لك لتفتحها وتبنيها في Android Studio. أي خطأ بناء تظهره عندك أصححه.
- هذا المشروع فيه قالب Expo فارغ أنشأته قبل وصول رسالتك. لم أبنِ عليه شيئاً ولن أستخدمه.

---

## 12. بنية التطبيق المقترحة

```text
ui (Compose) ──► ViewModel (StateFlow) ──► UseCase ──► Repository (واجهة في domain)
                                                         │
                                   ┌─────────────────────┴──────────────────────┐
                              LocalDataSource                             RemoteDataSource
                         (Room + DataStore)                      (واجهة: Fake الآن، Supabase لاحقاً)
```

- **مصدر الحقيقة للعرض:** Room. الشبكة تحدّث Room، والواجهة تقرأ من Room، فيعمل التصفح دون إنترنت.
- **السلة والمفضلة:** محليتان في Room (كما في الموقع)، فلا تضيعان.
- **الطلبات:** تُحفظ أولاً في جدول محلي `pending_orders` مع `idempotencyKey` يُولَّد مرة واحدة، ثم تُرسل عبر `place_order`. إعادة المحاولة بنفس المفتاح تمنع التكرار من جهة القاعدة نفسها.
- **الأسعار:** التطبيق يعرض تقديراً فقط، والمبلغ النهائي ما تعيده القاعدة.
- **الصلاحيات:** تُقرأ من `admin_role` و`staff_permissions` لإظهار الأقسام فقط. الحماية الحقيقية تبقى RLS.
- **المال:** `BigDecimal` مخزَّن كنص، بلا `Double`.
- **الحقن:** Hilt. **التنقل:** Navigation Compose بمسارات مكتوبة الأنواع.
- **الإعدادات السرية:** تُقرأ من `local.properties` إلى `BuildConfig`، ولا تدخل المستودع.

### خطة المجلدات والملفات

```text
android-native/
├─ README.md
├─ .gitignore
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle.properties
├─ local.properties.example
├─ app-config.example.properties
├─ keystore.properties.example
├─ gradle/
│  ├─ libs.versions.toml
│  └─ wrapper/gradle-wrapper.properties
├─ docs/
│  ├─ database-map.md            (هذا التوثيق مختصراً)
│  ├─ manual-setup.md            (أين تضع كل قيمة حقيقية)
│  └─ feature-coverage.md        (كل وظيفة ومصدر بياناتها)
└─ app/
   ├─ build.gradle.kts
   ├─ proguard-rules.pro
   └─ src/
      ├─ main/
      │  ├─ AndroidManifest.xml
      │  ├─ java/com/alshami/store/
      │  │  ├─ AlshamiApp.kt, MainActivity.kt
      │  │  ├─ core/        common (Result, Dispatchers, AppError)، money (Money, CurrencyConverter)،
      │  │  │               phone (YemenPhone)، connectivity، designsystem (Color, Type, Shape, Theme, مكونات)
      │  │  ├─ domain/      model/ ، repository/ (واجهات) ، usecase/
      │  │  ├─ data/        mapper/ ، repository/ (التنفيذ) ، sync/ (WorkManager)
      │  │  ├─ database/    AlshamiDatabase، entity/ ، dao/ ، converter/
      │  │  ├─ network/     dto/ ، RemoteDataSource واجهات، fake/ ، supabase/ (المرحلة 8)
      │  │  ├─ security/    SecureConfig، SessionStore، PermissionGate
      │  │  ├─ di/          AppModule، DatabaseModule، NetworkModule، RepositoryModule
      │  │  ├─ navigation/  Routes، AppNavHost، AdminNavHost
      │  │  └─ features/
      │  │     ├─ home/ products/ categories/ brands/ search/ favorites/
      │  │     ├─ cart/ checkout/ orders/ account/ notifications/
      │  │     └─ admin/    dashboard، products، inventory، pricing، catalog، orders، customers،
      │  │                  team، coupons، banners، reviews، delivery، currencies، payments،
      │  │                  settings، reports، backup، audit
      │  └─ res/  drawable/ ، mipmap-*/ ، font/ ، values/ ، values-ar/ ، xml/
      ├─ test/            (وحدات: المال، الهاتف، الخيارات، الصلاحيات، المستودعات)
      └─ androidTest/     (Room وواجهات Compose)
```

كل ميزة داخل `features/` تحتوي: `Screen` و`ViewModel` و`UiState`.
عدّلت اقتراحك في نقطة واحدة: `repositories/` أصبحت جزءاً من `domain/repository` (الواجهات) و`data/repository` (التنفيذ)، وهو الفصل الذي تتطلبه Clean Architecture.

---

## 13. قرارات مطلوبة منك قبل المرحلة الثانية

1. **مكان التسليم:** ملف مضغوط في ملفاتك تحمّله وترفعه إلى GitHub بنفسك (اقتراحي)، أم مجلد `android-native/` داخل هذا المشروع؟
2. **البنود العشرة في القسم 10:** محلية بعلامة واضحة، أم مؤجلة؟
3. **الألوان:** أي قيمة للتركوازي والعنابي أعتمد، وما قيمتا الذهبي والكريمي؟
4. **الخط:** Tajawal + Cairo (الموجودان في الموقع)، أم إضافة El Messiri للعناوين داخل التطبيق فقط؟
5. **الشعار:** هل ترفق ملف الشعار الأصلي هنا، أم أنسخه من رابط الموقع المنشور (أحتاج الرابط)؟
6. **أقل إصدار Android مدعوم:** اقتراحي Android 7.0 (API 24).
7. **اللغة:** عربي فقط، أم عربي مع إنجليزي؟
