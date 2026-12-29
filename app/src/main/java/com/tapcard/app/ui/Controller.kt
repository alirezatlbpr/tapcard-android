package com.tapcard.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tapcard.app.data.Account
import com.tapcard.app.data.Catalog
import com.tapcard.app.data.Friend
import com.tapcard.app.data.GalleryItem
import com.tapcard.app.data.Lang
import com.tapcard.app.data.LocalizedText
import com.tapcard.app.data.SharedItem
import com.tapcard.app.data.Shortcut
import com.tapcard.app.data.SocialState
import com.tapcard.app.data.TapCardStore
import com.tapcard.app.data.lt
import com.tapcard.app.data.newId
import com.tapcard.app.data.resolve
import com.tapcard.app.engine.ActionExecutor
import com.tapcard.app.engine.ActionResult
import com.tapcard.app.engine.PermKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class RunStatus { RUNNING, DONE, ERROR, STOPPED, NEEDS_PERMISSION }

data class RunState(
    val shortcutId: String,
    val name: LocalizedText,
    val glyph: String,
    val tint: String,
    val status: RunStatus,
    val step: Int = 0,
    val total: Int = 0,
    val message: LocalizedText? = null,
    val pendingPerm: PermKind? = null
)

data class ToastMsg(val id: Long, val text: LocalizedText)

class TapCardController(context: Context) {

    private val appContext: Context = context.applicationContext
    private val store = TapCardStore(appContext)
    val executor = ActionExecutor(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    var lang by mutableStateOf(Lang.from(store.loadLang()))
        private set

    /** "dark" | "light" | "system" */
    var theme by mutableStateOf(store.loadTheme())
        private set

    val shortcuts = mutableStateListOf<Shortcut>()

    var social by mutableStateOf(store.loadSocial())
        private set

    var runState by mutableStateOf<RunState?>(null)
        private set

    var toast by mutableStateOf<ToastMsg?>(null)
        private set

    var editing by mutableStateOf<Shortcut?>(null)
    var showSettings by mutableStateOf(false)
    var permTick by mutableStateOf(0)
        private set

    private var runJob: Job? = null
    private var runToken = 0
    private var toastSeq = 0L

    val sampleFriends: List<Friend> = listOf(Friend("TC-4829", "Sara"), Friend("TC-7K2M", "Amir"))

    init {
        val stored = store.loadShortcuts()
        if (stored == null) {
            shortcuts.addAll(Catalog.seedShortcuts())
            persistShortcuts()
        } else {
            shortcuts.addAll(stored)
        }
    }

    // ------------------------------------------------------------------ prefs

    fun selectLang(value: Lang) {
        if (lang != value) {
            lang = value
            store.saveLang(value.code)
        }
    }

    fun selectTheme(mode: String) {
        theme = mode
        store.saveTheme(mode)
    }

    fun cycleTheme(systemDark: Boolean) {
        val resolvedDark = when (theme) {
            "dark" -> true
            "light" -> false
            else -> systemDark
        }
        selectTheme(if (resolvedDark) "light" else "dark")
    }

    fun refreshPermissions() {
        permTick++
    }

    // ---------------------------------------------------------------- library

    private fun persistShortcuts() {
        store.saveShortcuts(shortcuts.toList())
    }

    private fun upsert(sc: Shortcut) {
        val index = shortcuts.indexOfFirst { it.id == sc.id }
        if (index >= 0) shortcuts[index] = sc else shortcuts.add(0, sc)
    }

    fun newShortcut(): Shortcut = Shortcut(
        id = newId("sc"),
        name = lt("شورت‌کات بی‌نام", "Untitled shortcut"),
        glyph = "bolt",
        tint = "sky",
        actions = emptyList()
    )

    fun startNewShortcut() {
        editing = newShortcut()
    }

    fun editShortcut(sc: Shortcut) {
        editing = sc
    }

    fun updateEditing(transform: (Shortcut) -> Shortcut) {
        editing = editing?.let(transform)
    }

    fun closeEditor() {
        val draft = editing ?: return
        upsert(draft)
        persistShortcuts()
        editing = null
    }

    fun duplicateShortcut(sc: Shortcut) {
        val copy = sc.copy(
            id = newId("sc"),
            name = lt(
                sc.name.fa + " (کپی)",
                sc.name.en + " copy"
            ),
            actions = sc.actions.map { it.copy(id = newId("a")) }
        )
        val index = shortcuts.indexOfFirst { it.id == sc.id }
        if (index >= 0) shortcuts.add(index + 1, copy) else shortcuts.add(0, copy)
        persistShortcuts()
        toast("تکثیر شد", "Duplicated")
    }

    fun deleteShortcut(sc: Shortcut) {
        shortcuts.removeAll { it.id == sc.id }
        persistShortcuts()
        toast("حذف شد", "Deleted")
    }

    fun addFromGallery(item: GalleryItem) {
        val sc = Shortcut(
            id = newId("sc"),
            name = item.name,
            glyph = item.glyph,
            tint = item.tint,
            actions = item.actions.map { it.copy(id = newId("a")) }
        )
        shortcuts.add(0, sc)
        persistShortcuts()
        toast("به کتابخانه اضافه شد", "Added to library")
    }

    fun searchShortcuts(query: String): List<Shortcut> {
        val q = query.trim()
        if (q.isEmpty()) return shortcuts.toList()
        return shortcuts.filter { sc ->
            sc.name.fa.contains(q, ignoreCase = true) || sc.name.en.contains(q, ignoreCase = true)
        }
    }

    // -------------------------------------------------------------------- run

    fun runShortcut(sc: Shortcut) {
        runJob?.cancel()
        runToken++
        val token = runToken
        val total = sc.actions.size
        runState = RunState(
            shortcutId = sc.id,
            name = sc.name,
            glyph = sc.glyph,
            tint = sc.tint,
            status = RunStatus.RUNNING,
            step = 0,
            total = total
        )
        runJob = scope.launch {
            try {
                if (total == 0) {
                    runState = runState?.copy(status = RunStatus.DONE, step = 0)
                    delay(1400)
                    if (runToken == token && runState?.status == RunStatus.DONE) runState = null
                    return@launch
                }
                var step = 0
                for (action in sc.actions) {
                    if (runToken != token) return@launch
                    runState = runState?.copy(step = step)
                    when (val res = executor.execute(action, lang)) {
                        is ActionResult.Ok -> step++
                        is ActionResult.NeedsPermission -> {
                            runState = runState?.copy(
                                status = RunStatus.NEEDS_PERMISSION,
                                message = res.message,
                                pendingPerm = res.perm
                            )
                            return@launch
                        }
                        is ActionResult.Failed -> {
                            runState = runState?.copy(status = RunStatus.ERROR, message = res.message)
                            delay(2600)
                            if (runToken == token && runState?.status == RunStatus.ERROR) runState = null
                            return@launch
                        }
                    }
                }
                if (runToken == token) {
                    runState = runState?.copy(status = RunStatus.DONE, step = total)
                    delay(1400)
                    if (runToken == token && runState?.status == RunStatus.DONE) runState = null
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                if (runToken == token) {
                    runState = runState?.copy(
                        status = RunStatus.ERROR,
                        message = lt("خطای غیرمنتظره", "Unexpected error")
                    )
                    delay(2400)
                    if (runToken == token && runState?.status == RunStatus.ERROR) runState = null
                }
            }
        }
    }

    fun stopRun() {
        val current = runState ?: return
        runToken++
        runJob?.cancel()
        val token = runToken
        runState = current.copy(status = RunStatus.STOPPED)
        scope.launch {
            delay(900)
            if (runToken == token && runState?.status == RunStatus.STOPPED) runState = null
        }
    }

    fun dismissRun() {
        runToken++
        runJob?.cancel()
        runState = null
    }

    // ----------------------------------------------------------------- social

    private fun persistSocial() {
        store.saveSocial(social)
    }

    private fun generateCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "TC-" + (1..4).map { chars.random() }.joinToString("")
    }

    fun createAccount(displayName: String, username: String): LocalizedText? {
        val name = displayName.trim()
        val user = username.trim().lowercase()
        if (name.isEmpty()) return lt("نامت را بنویس", "Enter your name")
        if (!Regex("^[a-z0-9_]{3,16}$").matches(user)) {
            return lt(
                "نام کاربری باید ۳ تا ۱۶ حرف انگلیسی، عدد یا _ باشد",
                "Username must be 3–16 chars (a–z, 0–9, _)"
            )
        }
        social = social.copy(account = Account(name, user, generateCode()))
        persistSocial()
        toast("حسابت ساخته شد!", "Account created!")
        return null
    }

    fun signOut() {
        social = social.copy(account = null)
        persistSocial()
        toast("از حساب خارج شدی", "Signed out")
    }

    private fun normalizeCode(raw: String): String {
        val t = raw.trim().uppercase()
        return if (Regex("^[A-Z0-9]{4}$").matches(t)) "TC-$t" else t
    }

    fun submitFriendCode(raw: String) {
        val code = normalizeCode(raw)
        if (code.isEmpty()) return
        val acc = social.account
        if (acc != null && code == acc.code) {
            toast("این کد خودتونه!", "That's your own code!")
            return
        }
        if (social.friends.any { it.code == code }) {
            toast("این دوست از قبل اضافه شده", "Already friends")
            return
        }
        val known = sampleFriends.firstOrNull { it.code == code }
        if (known == null) {
            toast("کدی با این شماره پیدا نشد", "No account found with that code")
            return
        }
        addFriend(known)
    }

    fun addFriend(friend: Friend) {
        if (social.friends.any { it.code == friend.code }) {
            toast("این دوست از قبل اضافه شده", "Already friends")
            return
        }
        social = social.copy(friends = social.friends + friend)
        persistSocial()
        toast("${friend.name} به دوستان اضافه شد", "${friend.name} added as a friend")
    }

    fun removeFriend(code: String) {
        social = social.copy(friends = social.friends.filterNot { it.code == code })
        persistSocial()
    }

    fun addSharedTask(title: String, friend: Friend): Boolean {
        val t = title.trim()
        if (t.isEmpty()) return false
        val item = SharedItem(
            id = newId("sh"),
            kind = "task",
            title = t,
            friendCode = friend.code,
            done = false,
            shortcutId = null,
            createdAt = System.currentTimeMillis()
        )
        social = social.copy(shared = listOf(item) + social.shared)
        persistSocial()
        toast("به اشتراک گذاشته شد", "Shared")
        return true
    }

    fun shareShortcut(shortcut: Shortcut, friend: Friend) {
        val item = SharedItem(
            id = newId("sh"),
            kind = "shortcut",
            title = shortcut.name.resolve(lang),
            friendCode = friend.code,
            done = false,
            shortcutId = shortcut.id,
            createdAt = System.currentTimeMillis()
        )
        social = social.copy(shared = listOf(item) + social.shared)
        persistSocial()
        toast("به اشتراک گذاشته شد", "Shared")
    }

    fun toggleSharedDone(id: String) {
        social = social.copy(
            shared = social.shared.map { if (it.id == id) it.copy(done = !it.done) else it }
        )
        persistSocial()
    }

    fun removeShared(id: String) {
        social = social.copy(shared = social.shared.filterNot { it.id == id })
        persistSocial()
    }

    fun runShared(item: SharedItem) {
        val sc = shortcuts.firstOrNull { it.id == item.shortcutId }
        if (sc == null) {
            toast("شورت‌کات پیدا نشد", "Shortcut not found")
        } else {
            runShortcut(sc)
        }
    }

    fun friendName(code: String): String = social.friends.firstOrNull { it.code == code }?.name ?: code

    fun suggestions(): List<Friend> =
        sampleFriends.filter { f -> social.friends.none { it.code == f.code } }

    // ------------------------------------------------------------------ misc

    fun copyToClipboard(text: String) {
        try {
            val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("TapCard", text))
            toast("کپی شد", "Copied")
        } catch (t: Throwable) {
            // ignore
        }
    }

    fun toast(fa: String, en: String) {
        toastSeq++
        toast = ToastMsg(toastSeq, lt(fa, en))
    }

    fun clearToast(id: Long) {
        if (toast?.id == id) toast = null
    }

    fun dispose() {
        runJob?.cancel()
        scope.cancel()
    }
}
