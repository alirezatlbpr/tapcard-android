package com.tapcard.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.tapcard.app.data.Lang
import com.tapcard.app.data.faDigits

class UiStrings(val lang: Lang) {
    private val fa = lang == Lang.FA
    private fun s(f: String, e: String) = if (fa) f else e

    fun d(input: String): String = if (fa) faDigits(input) else input
    fun d(n: Int): String = d(n.toString())

    // Tabs & header
    val library = s("کتابخانه", "Library")
    val gallery = s("گالری", "Gallery")
    val friends = s("دوستان", "Friends")
    val settings = s("تنظیمات", "Settings")

    // Library
    val searchPlaceholder = s("جست‌وجوی تَپ‌کارت‌ها…", "Search tapcards…")
    fun actionsCount(n: Int) = if (fa) "${faDigits(n.toString())} اکشن" else if (n == 1) "1 action" else "$n actions"
    val newShortcut = s("شورت‌کات جدید", "New shortcut")
    val untitled = s("شورت‌کات بی‌نام", "Untitled shortcut")
    val noResults = s("شورت‌کاتی پیدا نشد", "No shortcuts found")

    // Common actions
    val done = s("تمام", "Done")
    val addAction = s("افزودن اکشن", "Add action")
    val removeAction = s("حذف اکشن", "Remove action")
    val rename = s("تغییر نام", "Rename")
    val namePlaceholder = s("نام…", "Name…")
    val save = s("ذخیره", "Save")
    val cancel = s("انصراف", "Cancel")
    val close = s("بستن", "Close")
    fun chooseValue(label: String) = s("تغییر $label", "Change $label")
    val chooseIcon = s("انتخاب آیکون و رنگ", "Icon & colour")

    // Editor / pickers
    val addActionTitle = s("افزودن اکشن", "Add action")
    val searchActions = s("جست‌وجوی اکشن‌ها…", "Search actions…")
    val catAll = s("همه", "All")
    val edit = s("ویرایش", "Edit")
    val duplicate = s("تکثیر", "Duplicate")
    val delete = s("حذف", "Delete")
    val shareWithFriend = s("اشتراک با دوست", "Share with a friend")
    val deleted = s("حذف شد", "Deleted")
    val duplicated = s("تکثیر شد", "Duplicated")
    val saved = s("ذخیره شد", "Saved")
    val copied = s("کپی شد", "Copied")
    val added = s("به کتابخانه اضافه شد", "Added to library")
    val options = s("گزینه‌ها", "Options")
    val edEmpty = s("هنوز اکشنی ندارد. «افزودن اکشن» را بزن تا شورت‌کات ساخته شود.", "No actions yet. Tap “Add action” to build your shortcut.")
    val footnote = s("نسخهٔ ۳ — اکشن‌ها روی همین دستگاه به‌صورت واقعی اجرا می‌شوند و اطلاعات همین‌جا ذخیره می‌شود.", "v3 — actions really run on this device and your data stays here.")

    // Run HUD
    val run = s("اجرا", "Run")
    val running = s("در حال اجرا…", "Running…")
    val runDone = s("انجام شد", "Done")
    val stopped = s("متوقف شد", "Stopped")
    val stop = s("توقف", "Stop")
    val grantAccess = s("اعطای دسترسی", "Grant access")
    fun stepOf(step: Int, total: Int) = if (fa) "اکشن ${faDigits(step.toString())} از ${faDigits(total.toString())}" else "Action $step of $total"
    fun runningStep(step: Int, total: Int) = if (fa) "در حال اجرا… • اکشن ${faDigits(step.toString())} از ${faDigits(total.toString())}" else "Running… • action $step of $total"

    // Gallery
    val gallerySub = s("شورت‌کات‌های آماده؛ با یک لمس به کتابخانه اضافه‌اش کن.", "Curated shortcuts — add one to your library in a tap.")
    val addToLibrary = s("افزودن به کتابخانه", "Add to Library")

    // Friends
    val friendsSub = s("حساب بساز، با کد دوست اضافه کن و کارها و شورت‌کات‌ها را با هم داشته باشید.", "Create an account, add friends by code, and share tasks and shortcuts together.")
    val addFriend = s("افزودن دوست", "Add friend")
    val addFriendPlaceholder = s("کد دوست: TC-XXXX", "Friend code: TC-XXXX")
    val add = s("افزودن", "Add")
    fun friendAdded(name: String) = s("$name به دوستان اضافه شد", "$name added as a friend")
    val friendNotFound = s("کدی با این شماره پیدا نشد", "No account found with that code")
    val alreadyFriend = s("این دوست از قبل اضافه شده", "Already friends")
    val cannotAddSelf = s("این کد خودتونه!", "That's your own code!")
    val suggested = s("پیشنهاد برای شروع", "Suggested to try")
    val myFriends = s("دوستان من", "My friends")
    val noFriends = s("هنوز دوستی اضافه نکردی. کد بالات را برای دوستت بفرست یا یکی از پیشنهادها را اضافه کن.", "No friends yet. Share your code above or add one of the suggestions.")
    val removeFriend = s("حذف دوست", "Remove friend")
    val shared = s("کارها و شورت‌کات‌های مشترک", "Shared tasks & shortcuts")
    val sharedEmpty = s("هنوز چیزی به اشتراک نگذاشتی. یک کار مشترک بساز یا یکی از شورت‌کات‌هات را با دوستت شریک کن.", "Nothing shared yet. Create a shared task or share one of your shortcuts.")
    val newTask = s("کار مشترک", "Shared task")
    val shareShortcutBtn = s("اشتراک شورت‌کات", "Share shortcut")
    val taskTitlePlaceholder = s("مثلاً: خرید کردن", "e.g. Buy groceries")
    val newTaskTitle = s("کار مشترک جدید", "New shared task")
    val shareShortcutTitle = s("اشتراک شورت‌کات", "Share a shortcut")
    val pickFriend = s("با کی؟", "With whom?")
    val pickShortcut = s("کدام شورت‌کات؟", "Which shortcut?")
    val create = s("ساختن", "Create")
    val needFriend = s("اول یک دوست اضافه کن.", "Add a friend first.")
    val needTitle = s("یه عنوان بنویس.", "Enter a title.")
    val sharedCreated = s("به اشتراک گذاشته شد", "Shared")
    val noShortcutsToShare = s("شورت‌کاتی در کتابخانه نداری.", "No shortcuts in your library.")
    val task = s("کار", "Task")
    val shortcut = s("شورت‌کات", "Shortcut")
    fun withFriend(name: String) = s("با $name", "with $name")
    val byYou = s("ساختهٔ تو", "by you")
    fun byThem(name: String) = s("ساختهٔ $name", "by $name")
    val yourAccount = s("حساب تو", "Your account")
    val signedOutTitle = s("به تَپ‌کارت وصل شو", "Join TapCard")
    val signedOutDesc = s("با ساخت حساب، یک نام کاربری و کد دوستِ کوتاه می‌گیری تا شورت‌کات‌ها و کارها را با دوستانت مشترک کنی.", "Create an account to get a username and a short friend code, then share shortcuts and tasks with friends.")
    val createAccount = s("ساخت حساب", "Create account")
    val signOut = s("خروج از حساب", "Sign out")
    val displayName = s("نام نمایشی", "Display name")
    val username = s("نام کاربری", "Username")
    val usernameHint = s("حروف انگلیسی، عدد و _ (۳ تا ۱۶ حرف)", "a–z, 0–9, _ (3–16 chars)")
    val needName = s("نامت را بنویس", "Enter your name")
    val needUsername = s("نام کاربری باید ۳ تا ۱۶ حرف انگلیسی، عدد یا _ باشد", "Username must be 3–16 chars (a–z, 0–9, _)")
    val accountCreated = s("حسابت ساخته شد!", "Account created!")
    val yourCode = s("کد دوست", "Friend code")
    val copyCode = s("کپی کد", "Copy code")
    val signOutDone = s("از حساب خارج شدی", "Signed out")

    // Settings
    val languageLabel = s("زبان", "Language")
    val themeLabel = s("پوسته", "Appearance")
    val themeDark = s("تیره", "Dark")
    val themeLight = s("روشن", "Light")
    val themeSystem = s("سیستم", "System")
    val sectionPermissions = s("دسترسی‌های سیستم", "System permissions")
    val permDnd = s("دسترسی «مزاحم نشوید»", "Do Not Disturb access")
    val permDndDesc = s("برای اجرای اکشن حالت تمرکز و تغییر حالت زنگ", "Needed for focus mode and ringer actions")
    val permWrite = s("تغییر تنظیمات سیستم", "Modify system settings")
    val permWriteDesc = s("برای تنظیم روشنایی صفحه", "Needed to set screen brightness")
    val permNotif = s("اجازهٔ اعلان‌ها", "Notification permission")
    val permNotifDesc = s("برای نمایش اعلان اکشن‌ها", "Needed to show action notifications")
    val granted = s("فعال", "Granted")
    val notGranted = s("غیرفعال", "Not granted")
    val openSettings = s("باز کردن", "Open")
    val allow = s("اجازه دادن", "Allow")
    val sectionAbout = s("دربارهٔ تَپ‌کارت", "About TapCard")
    val versionLabel = s("نسخهٔ ۳٫۰٫۰", "Version 3.0.0")
    val langNameFa = "فارسی"
    val langNameEn = "English"
}

val LocalUi = staticCompositionLocalOf { UiStrings(Lang.FA) }
