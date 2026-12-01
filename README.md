# WatchSync — CS 526 Term Project

تطبيق Android (Java + XML) زي **TV Time**: كل مستخدم يتابع مسلسلاته وأفلامه ويعلّم الحلقات اللي شافها،
وفوقها: قروبات، تصويت على وش تشوفون، جلسات مشاهدة، وحماية من الحرق.

---

## خطوات التشغيل (أول مرة)

### 1. افتحي المشروع
Android Studio ← **File ← Open** ← اختاري مجلد `WatchSync` كامل ← انتظري Gradle Sync.

> المشروع ما يشتغل قبل الخطوة 2، لأنه يحتاج ملف Firebase حقكم.

### 2. سوّي مشروع Firebase (وحدة بس من الفريق، والباقي ياخذون نفس الملف)
1. ادخلي [console.firebase.google.com](https://console.firebase.google.com) ← **Create a project** ← سميه `WatchSync` (تقدرين تقفلين Google Analytics).
2. من القائمة: **Build ← Authentication ← Get started ← Email/Password ← Enable ← Save**.
3. من القائمة: **Build ← Realtime Database ← Create Database** ← اختاري أي موقع ← **Start in locked mode**.
4. في صفحة Realtime Database افتحي تبويب **Rules**، امسحي اللي فيه، والصقي محتوى ملف `database.rules.json` (موجود في المشروع) ← **Publish**.
5. ارجعي لـ **Project settings** (أيقونة الترس) ← **Add app ← Android**:
   - Android package name: `com.cs526.watchsync` (لازم يكون نفسه بالضبط)
   - ← Register app ← **Download google-services.json**
6. حطي `google-services.json` داخل مجلد **`WatchSync/app/`** (جنب `build.gradle.kts`).

> مهم: نزّلي `google-services.json` **بعد** ما تسوين الـ Realtime Database (خطوة 3)، لأن الملف لازم يحتوي رابط قاعدة البيانات.
> لو نزلتيه قبل، نزليه مرة ثانية من Project settings.

### 3. مفتاح TMDB
موجود جاهز في ملف `secrets.properties` في المجلد الرئيسي. هذا الملف ما ينرفع على GitHub،
فأرسليه للبنات بالخاص وكل وحدة تحطه في نفس المكان.

### 4. شغّلي على جوالك (أخف من الـ Emulator)
1. في الجوال: Settings ← About phone ← اضغطي **Build number** 7 مرات.
2. Settings ← Developer options ← فعّلي **USB debugging**.
3. وصّلي الجوال بالكيبل ← اختاريه فوق في Android Studio ← اضغطي ▶ Run.

---

## كيف تجربين التطبيق كامل
1. سوي حساب (Sign up) ← تطلع لك Home فاضية.
2. **My Shows** ← زر البحث ← ابحثي عن مسلسل ← **+ Add** ← افتحيه وعلّمي حلقات.
3. **Groups ← Create** ← خذي الكود.
4. سوي حساب ثاني (من جوال ثاني، أو Logout وسوي حساب جديد) ← **Groups ← Join** بالكود.
5. في القروب: **Watchlist** ← أضيفوا مسلسلين أو أكثر ← الأدمن يضغط **Start a vote**.
6. صوتوا ← الأدمن **End vote** ← الفائز يصير **Now Watching**.
7. **Watch Parties ← Schedule party** ← اختاري حلقة ووقت.
8. افتحي الجلسة: تشوفين العد التنازلي، وتحذير الحرق لو أنتِ متأخرة، ومين جاهز ومين متأخر.
9. **My Progress** (Spoiler radar): مين قدامك ويقدر يحرق عليك، ومين وراك.

---

## منطق التطبيق
- كل مستخدم له **My Shows** وتقدمه الخاص (مثل TV Time). التقدم واحد في كل القروبات.
- الحلقات تنحسب كرقم واحد متسلسل عبر كل المواسم (S2 E3 = حلقة 27 لو الموسم الأول 24 حلقة).
- كل قروب يشوف **مسلسل واحد** بنفس الوقت (Now Watching).
- حالات المسلسل في القروب: Watchlist ← In vote ← Up next ← Now watching ← Finished.
- **الأدمن** (اللي أنشأ القروب) بس: يبدأ وينهي التصويت، يعلّم المسلسل خلص، يحذف أي جلسة.
- الفائز بالتصويت يصير Now Watching لو القروب فاضي، وإلا Up next.
- جلسة على حلقة N ← لازم تكونين شايفة لين N-1. الحلقات الباقية = (N-1) − حلقتك.
- بعد ما تخلص الجلسة، التطبيق يسأل الحضور "شفتوها؟" ← نعم = تقدمك يصير N.
- الفلم = حلقة وحدة (شفته / ما شفته).
- لو الأدمن طلع، أقدم عضو يصير أدمن. آخر واحد يطلع ← القروب ينحذف.

## قاعدة البيانات (Firebase Realtime Database)
```
users/{uid}                 name, email, color, photo (صورة 512×512 JPEG بصيغة Base64، اختيارية)
users/{uid}/groups/{code}   true
users/{uid}/shows/{tmdbId}  title, posterPath, mediaType, totalEpisodes, seasonCounts, progress ...
users/{uid}/ratings/{tmdbId}/{episode}  stars (0.5–5), review (500 حرف بالكثير), showTitle, label, ratedAt

groups/{code}               name, adminUid, createdAt
  members/{uid}             name, color, joinedAt
  watchlist/{tmdbId}        show + addedByName
  nowWatching               show
  upNext                    show
  finished/{tmdbId}         show
  vote                      open, options/{tmdbId}, ballots/{uid}, winnerTitle
  parties/{id}              tmdbId, showTitle, episode, time, note, createdBy, rsvp/{uid}, checkedIn/{uid}
```

## SQLite (على الجوال) — `watchsync.db`
| الجدول | وش فيه | وين يُستخدم |
|---|---|---|
| `my_shows` | نسخة من My Shows مع التقدم | الشاشات تفتح بسرعة وتشتغل بدون نت |
| `parties` | جلسات كل القروبات وهل أنا رايحة | `BootReceiver` يرجّع التذكيرات بعد إعادة تشغيل الجوال |
| `recent_activity` | آخر نشاطاتي (إضافة مسلسل، حلقة، قروب، تصويت، جلسة، تقييم) | قسم Recent activity في Home |
| `ratings` | تقييماتي (النجوم والرأي) لكل حلقة أو فلم (نسخة 3 من قاعدة البيانات) | نعرف إذا الحلقة متقيّمة قبل، وتطلع تقييماتي بدون نت |

## SharedPreferences
اسم المستخدم ولونه، وإعداد تذكير الجلسات، والوضع الليلي.

## AlarmManager + BroadcastReceivers
- تذكير قبل الجلسة بساعة (`reminders/ReminderScheduler` + `PartyReminderReceiver`).
- "كيف كانت الجلسة؟" بعد ما تخلص الجلسة بـ ٢٠ دقيقة (`AfterPartyReceiver`). الإشعار يفتح الجلسة: تأكد إنك شفتها، وبعدها تقيّمها (اختياري).
- `BootReceiver`: يستقبل `ACTION_BOOT_COMPLETED` (رسالة من النظام) ويرجّع التذكيرات (قبل وبعد الجلسة) من جدول `parties`.

## Intents
- صريحة (Explicit): التنقل بين كل الشاشات مع `putExtra`.
- ضمنية (Implicit): `ACTION_SEND` لمشاركة كود القروب أو مسلسل، و`ACTION_VIEW` لفتح صفحة المسلسل في المتصفح.
- اختيار صورة البروفايل: منتقي الصور حق الجوال (Photo Picker) عن طريق `ActivityResultContracts.PickVisualMedia`، وبعدها شاشة القص `CropPhotoActivity` ترجع النتيجة بـ `StartActivityForResult`.

## Menus
- Options menu في شاشة المسلسل: Share، Open on TMDB website، Remove from My Shows.
- Context menu: ضغطة مطوّلة على البوستر.

## صورة البروفايل
- من Profile ← Edit profile ← **Choose photo**: تختار صورة من الجوال، وبعدها تحركها وتكبرها أو تصغرها داخل الدائرة (بإصبعين أو بالشريط).
- الصورة تنقص لـ 512×512 بكسل، وهذا أكبر من أكبر دائرة في التطبيق، فتطلع واضحة. تنحفظ JPEG بصيغة Base64 في `users/{uid}/photo`.
- ما استخدمنا Firebase Storage لأنه صار يحتاج خطة Blaze المدفوعة.
- الصورة تطلع في Home وProfile وقائمة الأعضاء والجلسات وSpoiler radar. اللي ما عنده صورة تبقى دائرته باللون.
- الكود: `util/Avatars.java` (الحفظ والتحميل)، `util/CropView.java` (القص والتكبير)، `main/CropPhotoActivity.java`.

## التقييمات
- لما تعلّم **حلقة وحدة** إنك شفتها (أو تخلص فلم)، تطلع نافذة من تحت (Bottom Sheet): ٥ نجوم بأنصاف (`RatingBar` بـ stepSize 0.5)، ورأي اختياري لين ٥٠٠ حرف مع عدّاد، وزر **تخطي**.
- لو علّمت كذا حلقة مرة وحدة، ما تطلع النافذة (عشان ما تصير ١٠ نوافذ ورا بعض). ولو الحلقة متقيّمة قبل، ما تطلع بعد.
- تقدر تقيّم أي حلقة شفتها بضغطة طويلة عليها، أو من زر **Rate** في قسم Ratings.
- قسم **Ratings** في صفحة المسلسل: متوسط تقييمك، متوسط أصدقائك (كل اللي معك في القروبات)، وآراءهم.
- **حماية من الحرق:** تقييم صاحبتك لحلقة ٨ ما يطلع لك إلا إذا وصلت لحلقة ٨. قبلها ينحسب بس كـ "مخفي".
- الكود: `shows/RatingSheet.java`، `shows/RatingsSection.java`، `data/RatingStore.java`، `model/Rating.java`.

## الوضع الليلي
من Profile ← Dark mode. الألوان في `res/values-night/colors.xml`.

## اللغة (English / العربية)
- كل نصوص التطبيق في `res/values/strings.xml` (إنجليزي) و`res/values-ar/strings.xml` (عربي). ما فيه نص مكتوب مباشرة في الصفحات أو الكود.
- النصوص العربية مكتوبة بالفصحى وبصيغة محايدة: العناوين والأزرار بالمصدر (مثل "تحديث التقدم")، والرسائل بالمبني للمجهول (مثل "تم حفظ التقييم").
- من Profile ← Language: لغة الجوال، English، أو العربية. الاختيار ينحفظ في SharedPreferences مثل الوضع الليلي، والتطبيق ينقلب من اليمين لليسار بالعربي.
- الكود في `util/Lang.java`. لما يكون التطبيق عربي، وصف المسلسل وأسماء الحلقات تجي من TMDB بالعربي إذا متوفرة.

---

## توزيع الملفات على الفريق
| الجزء | المجلد / الملفات |
|---|---|
| 1. UI & Navigation (ريماس) | `auth/` (Splash, Welcome, Login, SignUp, ForgotPassword) · `main/` (MainActivity, HomeFragment, ProfileFragment, EditProfile) · `res/values/` الثيم والألوان |
| 2. Groups & Database (جوري) | `groups/` (CreateGroup, JoinGroup, GroupActivity, Members) · `data/Db.java` · `database.rules.json` |
| 3. Shows & Voting (لمى) | `shows/` (Search, ShowDetail, ShowAdapter, EpisodeAdapter) · `main/MyShowsFragment` · `groups/` (GroupWatchlist, StartVote, Vote) · `data/TmdbApi.java` |
| 4. Watch Parties & Spoilers (لمى عسيري) | `parties/` (Parties, ScheduleParty, PartyDetail, SpoilerRadar, PartyAdapter) · `reminders/` · `util/EpisodeMath.java` |
| مشترك | `model/`, `util/`, `data/LocalDb.java`, `data/Prefs.java`, `data/ProgressStore.java` |

This product uses the TMDB API but is not endorsed or certified by TMDB.
