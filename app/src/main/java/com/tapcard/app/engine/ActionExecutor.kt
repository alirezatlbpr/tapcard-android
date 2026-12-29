package com.tapcard.app.engine

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tapcard.app.R
import com.tapcard.app.data.Lang
import com.tapcard.app.data.LocalizedText
import com.tapcard.app.data.ShortcutAction
import com.tapcard.app.data.lt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

enum class PermKind { DND, WRITE_SETTINGS, NOTIFICATIONS }

sealed interface ActionResult {
    data class Ok(val note: LocalizedText? = null) : ActionResult
    data class NeedsPermission(val perm: PermKind, val message: LocalizedText) : ActionResult
    data class Failed(val message: LocalizedText) : ActionResult
}

/** Runs TapCard actions for real using Android system APIs. */
class ActionExecutor(context: Context) {

    private val context: Context = context.applicationContext
    private val notifyId = AtomicInteger(1000)

    suspend fun execute(action: ShortcutAction, lang: Lang): ActionResult {
        val params = action.params
        return when (action.type) {
            "dnd" -> doDnd(params)
            "brightness" -> doBrightness(params)
            "flashlight" -> doFlashlight(params)
            "volume" -> doVolume(params)
            "ringer" -> doRinger(params)
            "timer" -> doTimer(params)
            "alarm" -> doAlarm(params)
            "open" -> doOpen(params)
            "message" -> doMessage(params)
            "copy" -> doCopy(params)
            "notify" -> doNotify(params)
            "speak" -> doSpeak(params["text"] ?: "", lang)
            "wait" -> {
                val minutes = params["duration"]?.toIntOrNull() ?: 5
                delay(minutes * 60_000L)
                ActionResult.Ok()
            }
            "webhook" -> doWebhook(params)
            else -> ActionResult.Failed(lt("این اکشن پشتیبانی نمی‌شود", "This action is not supported"))
        }
    }

    // ------------------------------------------------------------- permissions

    fun isGranted(perm: PermKind): Boolean = when (perm) {
        PermKind.DND -> (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .isNotificationPolicyAccessGranted
        PermKind.WRITE_SETTINGS -> Settings.System.canWrite(context)
        PermKind.NOTIFICATIONS ->
            if (Build.VERSION.SDK_INT >= 33) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
    }

    fun openPermissionSettings(perm: PermKind): Boolean {
        val intent = when (perm) {
            PermKind.DND -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            PermKind.WRITE_SETTINGS -> Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:" + context.packageName)
            )
            PermKind.NOTIFICATIONS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (t: Throwable) {
            false
        }
    }

    // ---------------------------------------------------------------- actions

    private fun doDnd(params: Map<String, String>): ActionResult {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val state = params["state"] ?: "on"
        val mode = params["mode"] ?: "dnd"
        // Reading/changing the interruption filter needs policy access for both "on" and "off":
        // without it setInterruptionFilter silently does nothing or throws SecurityException.
        if (!nm.isNotificationPolicyAccessGranted) {
            return ActionResult.NeedsPermission(
                PermKind.DND,
                lt("برای تغییر حالت تمرکز، دسترسی «مزاحم نشوید» لازم است.", "Do Not Disturb access is needed to change focus mode.")
            )
        }
        return try {
            val filter = when {
                state == "off" -> NotificationManager.INTERRUPTION_FILTER_ALL
                mode == "sleep" -> NotificationManager.INTERRUPTION_FILTER_NONE
                else -> NotificationManager.INTERRUPTION_FILTER_PRIORITY
            }
            nm.setInterruptionFilter(filter)
            ActionResult.Ok()
        } catch (se: SecurityException) {
            ActionResult.NeedsPermission(
                PermKind.DND,
                lt("برای تغییر حالت تمرکز، دسترسی «مزاحم نشوید» لازم است.", "Do Not Disturb access is needed to change focus mode.")
            )
        } catch (t: Throwable) {
            ActionResult.Failed(lt("تغییر حالت تمرکز ممکن نشد", "Couldn't change focus mode"))
        }
    }

    private fun doBrightness(params: Map<String, String>): ActionResult {
        if (!Settings.System.canWrite(context)) {
            return ActionResult.NeedsPermission(
                PermKind.WRITE_SETTINGS,
                lt("برای تنظیم روشنایی، اجازهٔ «تغییر تنظیمات سیستم» لازم است.", "“Modify system settings” access is needed to set brightness.")
            )
        }
        val level = (params["level"]?.toIntOrNull() ?: 80).coerceIn(0, 100)
        val value = (level * 255 / 100).coerceIn(1, 255)
        return try {
            val resolver = context.contentResolver
            // Switch to manual mode first: on auto-brightness ROMs the brightness value is ignored
            // (or immediately overwritten by the sensor) unless the mode is manual.
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, value)
            ActionResult.Ok()
        } catch (se: SecurityException) {
            ActionResult.NeedsPermission(
                PermKind.WRITE_SETTINGS,
                lt("برای تنظیم روشنایی، اجازهٔ «تغییر تنظیمات سیستم» لازم است.", "“Modify system settings” access is needed to set brightness.")
            )
        } catch (t: Throwable) {
            ActionResult.Failed(lt("تنظیم روشنایی ممکن نشد", "Couldn't set brightness"))
        }
    }

    private fun doFlashlight(params: Map<String, String>): ActionResult {
        val on = (params["state"] ?: "on") == "on"
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        return try {
            val id = cm.cameraIdList.firstOrNull { camId ->
                cm.getCameraCharacteristics(camId).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (id == null) {
                ActionResult.Failed(lt("این دستگاه چراغ‌قوه ندارد", "This device has no flashlight"))
            } else {
                cm.setTorchMode(id, on)
                ActionResult.Ok()
            }
        } catch (t: Throwable) {
            ActionResult.Failed(lt("چراغ‌قوه در دسترس نیست", "Flashlight is not available"))
        }
    }

    private fun doVolume(params: Map<String, String>): ActionResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val level = (params["level"]?.toIntOrNull() ?: 50).coerceIn(0, 100)
        return try {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, level * max / 100, 0)
            ActionResult.Ok()
        } catch (t: Throwable) {
            ActionResult.Failed(lt("تنظیم صدا ممکن نشد", "Couldn't set volume"))
        }
    }

    private fun doRinger(params: Map<String, String>): ActionResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val mode = when (params["mode"]) {
            "silent" -> AudioManager.RINGER_MODE_SILENT
            "vibrate" -> AudioManager.RINGER_MODE_VIBRATE
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        // Since Android 7, switching to RINGER_MODE_SILENT is only allowed with DND access.
        // Check up front so the user gets a clear prompt instead of an OEM-specific SecurityException.
        if (mode == AudioManager.RINGER_MODE_SILENT) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (!nm.isNotificationPolicyAccessGranted) {
                return ActionResult.NeedsPermission(
                    PermKind.DND,
                    lt("برای حالت بی‌صدا، دسترسی «مزاحم نشوید» لازم است.", "Do Not Disturb access is needed for silent mode.")
                )
            }
        }
        return try {
            am.ringerMode = mode
            ActionResult.Ok()
        } catch (se: SecurityException) {
            // Some OEM builds (Samsung One UI, Xiaomi HyperOS) throw for other modes too when
            // policy access is missing; report the same DND permission request.
            ActionResult.NeedsPermission(
                PermKind.DND,
                lt("برای تغییر حالت زنگ، دسترسی «مزاحم نشوید» لازم است.", "Do Not Disturb access is needed to change the ringer.")
            )
        } catch (t: Throwable) {
            ActionResult.Failed(lt("تغییر حالت زنگ ممکن نشد", "Couldn't change ringer mode"))
        }
    }

    private fun doTimer(params: Map<String, String>): ActionResult {
        val minutes = (params["duration"]?.toIntOrNull() ?: 25).coerceAtLeast(1)
        fun clockIntent(skipUi: Boolean) = Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, minutes * 60)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, skipUi)
            .putExtra(AlarmClock.EXTRA_MESSAGE, "TapCard")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchClockWithFallback(
            skipUi = clockIntent(true),
            openUi = clockIntent(false),
            failMessage = lt("برنامهٔ ساعت روی این گوشی پیدا نشد", "No clock app found on this phone")
        )
    }

    private fun doAlarm(params: Map<String, String>): ActionResult {
        val raw = params["time"] ?: "07:00"
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(raw)
        val hour = (m?.groupValues?.get(1)?.toIntOrNull() ?: 7).coerceIn(0, 23)
        val minute = (m?.groupValues?.get(2)?.toIntOrNull() ?: 0).coerceIn(0, 59)
        fun clockIntent(skipUi: Boolean) = Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, hour)
            .putExtra(AlarmClock.EXTRA_MINUTES, minute)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, skipUi)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchClockWithFallback(
            skipUi = clockIntent(true),
            openUi = clockIntent(false),
            failMessage = lt("برنامهٔ ساعت روی این گوشی پیدا نشد", "No clock app found on this phone")
        )
    }

    /**
     * Stock/AOSP clock apps accept EXTRA_SKIP_UI = true and set the timer/alarm silently.
     * Several OEM ROMs (Xiaomi HyperOS/MIUI, some Samsung One UI builds) reject that launch,
     * so when the skip-UI attempt throws we retry with SKIP_UI = false, which opens the Clock
     * app with the timer/alarm already pre-filled for one tap on Start/Save.
     */
    private fun launchClockWithFallback(skipUi: Intent, openUi: Intent, failMessage: LocalizedText): ActionResult {
        if (startExternal(skipUi, failMessage) is ActionResult.Ok) return ActionResult.Ok()
        if (startExternal(openUi, failMessage) is ActionResult.Ok) return ActionResult.Ok()
        return ActionResult.Failed(failMessage)
    }

    private fun doOpen(params: Map<String, String>): ActionResult {
        val raw = (params["url"] ?: "").trim()
        if (raw.isEmpty()) return ActionResult.Failed(lt("لینک خالی است", "The link is empty"))
        val url = if (raw.contains("://")) raw else "https://$raw"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return startExternal(intent, lt("برنامه‌ای برای باز کردن این لینک پیدا نشد", "No app can open this link"))
    }

    private fun doMessage(params: Map<String, String>): ActionResult {
        val text = params["text"] ?: ""
        val app = params["app"] ?: "telegram"
        val fail = lt("اپ پیام‌رسان پیدا نشد", "No messaging app found")
        val encoded = try {
            URLEncoder.encode(text, "UTF-8").replace("+", "%20")
        } catch (t: Throwable) {
            text
        }
        return try {
            when (app) {
                "sms" -> {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
                        .putExtra("sms_body", text)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startExternal(intent, fail)
                }
                "whatsapp" -> {
                    // Direct share intent into WhatsApp first (no browser round-trip); if WhatsApp
                    // isn't installed or refuses it, fall back to the wa.me https link.
                    if (startExternal(shareText(text, "com.whatsapp"), fail) is ActionResult.Ok) {
                        ActionResult.Ok()
                    } else {
                        val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startExternal(web, fail)
                    }
                }
                else -> {
                    // Telegram: main app -> Telegram Web package -> t.me share link -> system share sheet.
                    val telegramPackages = listOf("org.telegram.messenger", "org.telegram.messenger.web")
                    var result: ActionResult? = null
                    for (pkg in telegramPackages) {
                        val r = startExternal(shareText(text, pkg), fail)
                        if (r is ActionResult.Ok) {
                            result = r
                            break
                        }
                    }
                    if (result is ActionResult.Ok) {
                        result
                    } else {
                        val url = "https://t.me/share/url?url=" + URLEncoder.encode("https://tapcard.app", "UTF-8") +
                            "&text=" + encoded
                        val tg = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        if (startExternal(tg, fail) is ActionResult.Ok) {
                            ActionResult.Ok()
                        } else {
                            val chooser = Intent.createChooser(
                                Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, text),
                                null
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startExternal(chooser, fail)
                        }
                    }
                }
            }
        } catch (t: Throwable) {
            ActionResult.Failed(lt("ارسال پیام ممکن نشد", "Couldn't send the message"))
        }
    }

    private fun shareText(text: String, pkg: String): Intent =
        Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
            .setPackage(pkg)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun doCopy(params: Map<String, String>): ActionResult {
        return try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("TapCard", params["text"] ?: ""))
            ActionResult.Ok()
        } catch (t: Throwable) {
            ActionResult.Failed(lt("کپی ممکن نشد", "Couldn't copy"))
        }
    }

    private fun doNotify(params: Map<String, String>): ActionResult {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return ActionResult.NeedsPermission(
                PermKind.NOTIFICATIONS,
                lt("برای نمایش اعلان، اجازهٔ اعلان‌ها لازم است.", "Notification permission is needed to show notifications.")
            )
        }
        // Even with the runtime permission granted (or on Android < 13), the user may have
        // switched off notifications for TapCard in system settings; notify() would silently drop it.
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return ActionResult.NeedsPermission(
                PermKind.NOTIFICATIONS,
                lt("اعلان‌های TapCard در تنظیمات گوشی خاموش است.", "Notifications for TapCard are turned off in phone settings.")
            )
        }
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "TapCard", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
            val text = params["text"] ?: ""
            val n = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bolt)
                .setContentTitle("TapCard")
                .setContentText(text)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            nm.notify(notifyId.incrementAndGet(), n)
            ActionResult.Ok()
        } catch (t: Throwable) {
            ActionResult.Failed(lt("نمایش اعلان ممکن نشد", "Couldn't show the notification"))
        }
    }

    private suspend fun doSpeak(text: String, lang: Lang): ActionResult {
        if (text.isBlank()) return ActionResult.Ok()
        return withContext(Dispatchers.Main.immediate) {
            val init = CompletableDeferred<Int>()
            var tts: TextToSpeech? = null
            try {
                tts = TextToSpeech(context) { status -> init.complete(status) }
                val status = withTimeoutOrNull(6000) { init.await() }
                if (status != TextToSpeech.SUCCESS || tts == null) {
                    return@withContext ActionResult.Failed(
                        lt("موتور صدا در دسترس نیست", "Text-to-speech is not available")
                    )
                }
                // Pick the first language the installed TTS engine actually supports:
                // for Persian try fa-IR -> fa -> en-US -> device default, never fail on a missing voice.
                val candidates = if (lang == Lang.FA) {
                    listOf(Locale("fa", "IR"), Locale("fa"), Locale.US, Locale.getDefault())
                } else {
                    listOf(Locale.US, Locale.getDefault())
                }
                try {
                    var applied = false
                    for (candidate in candidates) {
                        val available = tts.isLanguageAvailable(candidate)
                        if (available >= TextToSpeech.LANG_AVAILABLE) {
                            val res = tts.setLanguage(candidate)
                            if (res >= TextToSpeech.LANG_AVAILABLE) {
                                applied = true
                                break
                            }
                        }
                    }
                    if (!applied) {
                        runCatching { tts.setLanguage(Locale.getDefault()) }
                    }
                } catch (t: Throwable) {
                    // keep the engine's default language
                }
                val done = CompletableDeferred<Boolean>()
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        done.complete(true)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        done.complete(false)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        done.complete(false)
                    }
                })
                val res = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tapcard_tts")
                if (res != TextToSpeech.SUCCESS) {
                    return@withContext ActionResult.Failed(lt("خواندن متن ممکن نشد", "Couldn't speak the text"))
                }
                val ok = withTimeoutOrNull(30000) { done.await() }
                if (ok == false) {
                    ActionResult.Failed(lt("خواندن متن ممکن نشد", "Couldn't speak the text"))
                } else {
                    ActionResult.Ok()
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                ActionResult.Failed(lt("خواندن متن ممکن نشد", "Couldn't speak the text"))
            } finally {
                runCatching {
                    tts?.stop()
                    tts?.shutdown()
                }
            }
        }
    }

    private suspend fun doWebhook(params: Map<String, String>): ActionResult {
        val raw = (params["url"] ?: "").trim()
        if (raw.isEmpty()) return ActionResult.Failed(lt("آدرس وب‌هوک خالی است", "The webhook URL is empty"))
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(if (raw.contains("://")) raw else "https://$raw")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.requestMethod = "GET"
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..399) ActionResult.Ok()
                else ActionResult.Failed(lt("پاسخ سرور: کد $code", "Server responded with code $code"))
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                ActionResult.Failed(lt("ارسال درخواست ممکن نشد", "Couldn't send the request"))
            }
        }
    }

    private fun startExternal(intent: Intent, failMessage: LocalizedText): ActionResult {
        return try {
            context.startActivity(intent)
            ActionResult.Ok()
        } catch (t: Throwable) {
            ActionResult.Failed(failMessage)
        }
    }

    private companion object {
        const val CHANNEL_ID = "tapcard_actions"
    }
}
