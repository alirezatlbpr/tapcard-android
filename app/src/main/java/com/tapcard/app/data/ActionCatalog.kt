package com.tapcard.app.data

import java.util.UUID

fun newId(prefix: String): String =
    prefix + "_" + UUID.randomUUID().toString().replace("-", "").take(8)

sealed interface Seg {
    data class Word(val text: String) : Seg
    data class Slot(val key: String) : Seg
}

data class ChoiceOption(val value: String, val label: LocalizedText)

sealed interface SlotKind {
    data object Text : SlotKind
    data object Time : SlotKind
    data class Choice(val options: List<ChoiceOption>) : SlotKind
}

data class SlotSpec(
    val key: String,
    val label: LocalizedText,
    val kind: SlotKind,
    val tone: String
)

data class ActionSpec(
    val type: String,
    val glyph: String,
    val tint: String,
    val category: String,
    val name: LocalizedText,
    val desc: LocalizedText,
    val segFa: List<Seg>,
    val segEn: List<Seg>,
    val slots: List<SlotSpec>,
    val defaults: Map<String, String>
) {
    fun slot(key: String): SlotSpec = slots.first { it.key == key }
    fun segments(lang: Lang): List<Seg> = if (lang == Lang.FA) segFa else segEn
}

/** Marks a parameter slot inside a sentence template. */
data class K(val key: String)

private fun tpl(vararg parts: Any): List<Seg> = parts.map {
    if (it is K) Seg.Slot(it.key) else Seg.Word(it.toString())
}

object Catalog {

    // ---------------------------------------------------------------- options

    private fun onOff() = listOf(
        ChoiceOption("on", lt("روشن", "On")),
        ChoiceOption("off", lt("خاموش", "Off"))
    )

    private fun dndModes() = listOf(
        ChoiceOption("dnd", lt("مزاحم نشوید", "Do Not Disturb")),
        ChoiceOption("sleep", lt("خواب", "Sleep")),
        ChoiceOption("work", lt("کار", "Work")),
        ChoiceOption("personal", lt("شخصی", "Personal"))
    )

    private fun msgApps() = listOf(
        ChoiceOption("telegram", lt("تلگرام", "Telegram")),
        ChoiceOption("whatsapp", lt("واتساپ", "WhatsApp")),
        ChoiceOption("sms", lt("پیامک", "SMS"))
    )

    private fun minutes(values: List<Int>) = values.map { n ->
        ChoiceOption(n.toString(), lt("${faDigits(n.toString())} دقیقه", "$n min"))
    }

    private fun percents(values: List<Int>) = values.map { n ->
        ChoiceOption(n.toString(), lt("${faDigits(n.toString())}٪", "$n%"))
    }

    private fun ringerModes() = listOf(
        ChoiceOption("normal", lt("زنگ", "Ring")),
        ChoiceOption("vibrate", lt("لرزش", "Vibrate")),
        ChoiceOption("silent", lt("بی‌صدا", "Silent"))
    )

    // --------------------------------------------------------------- catalogue

    val actions: List<ActionSpec> = listOf(
        ActionSpec(
            type = "dnd",
            glyph = "moon", tint = Tints.VIOLET, category = "focus",
            name = lt("حالت مزاحم نشوید", "Do Not Disturb"),
            desc = lt("مزاحم نشوید، خواب یا تمرکز را روشن یا خاموش کن.", "Turn Do Not Disturb, Sleep or Work focus on or off."),
            segFa = tpl("حالت", K("mode"), "را", K("state"), "کن"),
            segEn = tpl("Turn", K("state"), K("mode")),
            slots = listOf(
                SlotSpec("mode", lt("حالت", "Focus"), SlotKind.Choice(dndModes()), Tints.VIOLET),
                SlotSpec("state", lt("وضعیت", "State"), SlotKind.Choice(onOff()), Tints.STEEL)
            ),
            defaults = mapOf("mode" to "dnd", "state" to "on")
        ),
        ActionSpec(
            type = "brightness",
            glyph = "sun", tint = Tints.SKY, category = "device",
            name = lt("روشنایی صفحه", "Set Brightness"),
            desc = lt("روشنایی نمایشگر را روی درصد دلخواه بگذار.", "Set the screen brightness to a percentage."),
            segFa = tpl("تنظیم روشنایی روی", K("level")),
            segEn = tpl("Set brightness to", K("level")),
            slots = listOf(
                SlotSpec("level", lt("روشنایی", "Brightness"), SlotKind.Choice(percents(listOf(20, 50, 80, 100))), Tints.SKY)
            ),
            defaults = mapOf("level" to "80")
        ),
        ActionSpec(
            type = "flashlight",
            glyph = "flashlight", tint = Tints.STEEL, category = "device",
            name = lt("چراغ‌قوه", "Flashlight"),
            desc = lt("چراغ‌قوه گوشی را روشن یا خاموش کن.", "Turn the phone torch on or off."),
            segFa = tpl("چراغ‌قوه", K("state")),
            segEn = tpl("Flashlight", K("state")),
            slots = listOf(
                SlotSpec("state", lt("وضعیت", "State"), SlotKind.Choice(onOff()), Tints.STEEL)
            ),
            defaults = mapOf("state" to "on")
        ),
        ActionSpec(
            type = "volume",
            glyph = "volume", tint = Tints.SKY, category = "device",
            name = lt("صدا", "Set Volume"),
            desc = lt("صدای پخش موسیقی را تنظیم کن.", "Set the media volume."),
            segFa = tpl("تنظیم صدا روی", K("level")),
            segEn = tpl("Set volume to", K("level")),
            slots = listOf(
                SlotSpec("level", lt("صدا", "Volume"), SlotKind.Choice(percents(listOf(20, 50, 80, 100))), Tints.SKY)
            ),
            defaults = mapOf("level" to "50")
        ),
        ActionSpec(
            type = "ringer",
            glyph = "vibrate", tint = Tints.SKY, category = "device",
            name = lt("حالت زنگ", "Ringer Mode"),
            desc = lt("زنگ، لرزش یا بی‌صدا را انتخاب کن.", "Switch between ring, vibrate and silent."),
            segFa = tpl("حالت زنگ", K("mode")),
            segEn = tpl("Ringer", K("mode")),
            slots = listOf(
                SlotSpec("mode", lt("حالت", "Mode"), SlotKind.Choice(ringerModes()), Tints.SKY)
            ),
            defaults = mapOf("mode" to "normal")
        ),
        ActionSpec(
            type = "timer",
            glyph = "clock", tint = Tints.SKY, category = "utilities",
            name = lt("تایمر", "Timer"),
            desc = lt("یک تایمر با مدت دلخواه شروع کن.", "Start a countdown timer."),
            segFa = tpl("تایمر", K("duration")),
            segEn = tpl("Timer", K("duration")),
            slots = listOf(
                SlotSpec("duration", lt("مدت", "Duration"), SlotKind.Choice(minutes(listOf(5, 10, 15, 25, 30, 45, 60))), Tints.SKY)
            ),
            defaults = mapOf("duration" to "25")
        ),
        ActionSpec(
            type = "alarm",
            glyph = "alarm", tint = Tints.VIOLET, category = "utilities",
            name = lt("تنظیم آلارم", "Set Alarm"),
            desc = lt("آلارم را برای ساعت دلخواه تنظیم کن.", "Set an alarm for a time."),
            segFa = tpl("تنظیم آلارم برای", K("time")),
            segEn = tpl("Set alarm for", K("time")),
            slots = listOf(
                SlotSpec("time", lt("ساعت", "Time"), SlotKind.Time, Tints.SKY)
            ),
            defaults = mapOf("time" to "07:00")
        ),
        ActionSpec(
            type = "open",
            glyph = "globe", tint = Tints.SKY, category = "utilities",
            name = lt("باز کردن لینک", "Open URL"),
            desc = lt("یک لینک را در مرورگر باز کن.", "Open a link in the browser."),
            segFa = tpl("باز کردن", K("url")),
            segEn = tpl("Open", K("url")),
            slots = listOf(
                SlotSpec("url", lt("آدرس", "URL"), SlotKind.Text, Tints.SKY)
            ),
            defaults = mapOf("url" to "https://maps.google.com")
        ),
        ActionSpec(
            type = "message",
            glyph = "message", tint = Tints.SKY, category = "communication",
            name = lt("ارسال پیام", "Send Message"),
            desc = lt("پیام را در تلگرام، واتساپ یا پیامک بفرست.", "Send a message via Telegram, WhatsApp or SMS."),
            segFa = tpl("ارسال", K("text"), "با", K("app")),
            segEn = tpl("Send", K("text"), "via", K("app")),
            slots = listOf(
                SlotSpec("text", lt("پیام", "Message"), SlotKind.Text, Tints.SKY),
                SlotSpec("app", lt("اپ", "App"), SlotKind.Choice(msgApps()), Tints.VIOLET)
            ),
            defaults = mapOf("text" to "سلام!", "app" to "telegram")
        ),
        ActionSpec(
            type = "copy",
            glyph = "copy", tint = Tints.STEEL, category = "utilities",
            name = lt("کپی در کلیپ‌بورد", "Copy to Clipboard"),
            desc = lt("یک متن را در کلیپ‌بورد کپی کن.", "Copy a text to the clipboard."),
            segFa = tpl("کپی", K("text"), "در کلیپ‌بورد"),
            segEn = tpl("Copy", K("text"), "to clipboard"),
            slots = listOf(
                SlotSpec("text", lt("متن", "Text"), SlotKind.Text, Tints.SKY)
            ),
            defaults = mapOf("text" to "متن من")
        ),
        ActionSpec(
            type = "notify",
            glyph = "bell", tint = Tints.VIOLET, category = "utilities",
            name = lt("نمایش اعلان", "Show Notification"),
            desc = lt("یک اعلان روی گوشی نشان بده.", "Show a notification on the phone."),
            segFa = tpl("نمایش اعلان", K("text")),
            segEn = tpl("Show notification", K("text")),
            slots = listOf(
                SlotSpec("text", lt("متن", "Message"), SlotKind.Text, Tints.VIOLET)
            ),
            defaults = mapOf("text" to "انجام شد!")
        ),
        ActionSpec(
            type = "speak",
            glyph = "music", tint = Tints.VIOLET, category = "media",
            name = lt("خواندن با صدا", "Speak Text"),
            desc = lt("یک متن را با صدای بلند بخوان.", "Read a text aloud with text-to-speech."),
            segFa = tpl("خواندن", K("text"), "با صدای بلند"),
            segEn = tpl("Speak", K("text")),
            slots = listOf(
                SlotSpec("text", lt("متن", "Text"), SlotKind.Text, Tints.VIOLET)
            ),
            defaults = mapOf("text" to "وقت حرکت است!")
        ),
        ActionSpec(
            type = "wait",
            glyph = "hourglass", tint = Tints.STEEL, category = "utilities",
            name = lt("صبر کن", "Wait"),
            desc = lt("اجرای ادامهٔ اکشن‌ها را کمی به تأخیر بینداز.", "Pause before running the next actions."),
            segFa = tpl("صبر", K("duration")),
            segEn = tpl("Wait", K("duration")),
            slots = listOf(
                SlotSpec("duration", lt("مدت", "Duration"), SlotKind.Choice(minutes(listOf(1, 5, 10, 15, 30))), Tints.SKY)
            ),
            defaults = mapOf("duration" to "5")
        ),
        ActionSpec(
            type = "webhook",
            glyph = "link", tint = Tints.STEEL, category = "utilities",
            name = lt("درخواست وب‌هوک", "Send Webhook"),
            desc = lt("یک درخواست HTTP به آدرس دلخواه بفرست.", "Send an HTTP request to a URL."),
            segFa = tpl("ارسال درخواست به", K("url")),
            segEn = tpl("Send request to", K("url")),
            slots = listOf(
                SlotSpec("url", lt("آدرس", "URL"), SlotKind.Text, Tints.STEEL)
            ),
            defaults = mapOf("url" to "https://api.example.com/hook")
        )
    )

    val categories: List<String> = listOf("communication", "focus", "device", "media", "utilities")

    fun action(type: String): ActionSpec? = actions.firstOrNull { it.type == type }

    fun categoryName(cat: String, lang: Lang): String = when (cat) {
        "communication" -> lt("ارتباطات", "Communication").resolve(lang)
        "focus" -> lt("تمرکز", "Focus").resolve(lang)
        "device" -> lt("دستگاه", "Device").resolve(lang)
        "media" -> lt("رسانه", "Media").resolve(lang)
        "utilities" -> lt("ابزار", "Utilities").resolve(lang)
        "essentials" -> lt("ضروری‌ها", "Essentials").resolve(lang)
        "home" -> lt("خانه", "Home").resolve(lang)
        else -> cat
    }

    // ---------------------------------------------------------------- helpers

    fun newAction(spec: ActionSpec): ShortcutAction =
        ShortcutAction(id = newId("a"), type = spec.type, params = spec.defaults)

    fun act(type: String, vararg params: Pair<String, String>): ShortcutAction =
        ShortcutAction(id = newId("a"), type = type, params = mapOf(*params))

    fun formattedTime(hhmm: String, lang: Lang): String {
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(hhmm) ?: return hhmm
        val h = (m.groupValues[1].toIntOrNull() ?: 7).coerceIn(0, 23)
        val mm = m.groupValues[2]
        return if (lang == Lang.FA) {
            faDigits(String.format("%02d:%02d", h, mm.toInt()))
        } else {
            val suffix = if (h < 12) "AM" else "PM"
            val h12 = if (h % 12 == 0) 12 else h % 12
            "$h12:$mm $suffix"
        }
    }

    /** Human label shown inside the sentence pill for a slot. */
    fun displayValue(action: ShortcutAction, slot: SlotSpec, lang: Lang): String {
        val raw = action.params[slot.key]?.takeIf { it.isNotBlank() }
        return when (val kind = slot.kind) {
            is SlotKind.Text -> raw ?: slot.label.resolve(lang)
            is SlotKind.Choice -> {
                val v = raw ?: ""
                kind.options.firstOrNull { it.value == v }?.label?.resolve(lang) ?: slot.label.resolve(lang)
            }
            is SlotKind.Time -> formattedTime(raw ?: "07:00", lang)
        }
    }

    // ------------------------------------------------------------------ seeds

    fun seedShortcuts(): List<Shortcut> = listOf(
        Shortcut(
            id = "sc_pay", glyph = "wallet", tint = Tints.SKY,
            name = lt("پرداخت و ثبت", "Tap to Pay & Log"),
            actions = listOf(
                act("copy", "text" to "پرداخت ۱۲۰٬۰۰۰ تومان"),
                act("notify", "text" to "پرداخت ثبت شد"),
                act("webhook", "url" to "https://api.example.com/hook")
            )
        ),
        Shortcut(
            id = "sc_commute", glyph = "pin", tint = Tints.STEEL,
            name = lt("حالت مسیر", "Commute Mode"),
            actions = listOf(
                act("dnd", "mode" to "work", "state" to "off"),
                act("volume", "level" to "80"),
                act("open", "url" to "https://maps.google.com"),
                act("speak", "text" to "دارم می‌رسم!")
            )
        ),
        Shortcut(
            id = "sc_home", glyph = "lamp", tint = Tints.SKY,
            name = lt("رسیدن به خانه", "Arrive Home"),
            actions = listOf(
                act("brightness", "level" to "80"),
                act("dnd", "mode" to "dnd", "state" to "off"),
                act("speak", "text" to "خوش اومدی!")
            )
        ),
        Shortcut(
            id = "sc_work", glyph = "play", tint = Tints.VIOLET,
            name = lt("تمرکز کاری", "Work Focus"),
            actions = listOf(
                act("dnd", "mode" to "work", "state" to "on"),
                act("brightness", "level" to "50"),
                act("timer", "duration" to "25"),
                act("notify", "text" to "جلسهٔ تمرکز شروع شد")
            )
        ),
        Shortcut(
            id = "sc_bed", glyph = "moon", tint = Tints.VIOLET,
            name = lt("روتین خواب", "Bedtime Routine"),
            actions = listOf(
                act("dnd", "mode" to "sleep", "state" to "on"),
                act("alarm", "time" to "07:00"),
                act("volume", "level" to "20")
            )
        ),
        Shortcut(
            id = "sc_timer", glyph = "clock", tint = Tints.SKY,
            name = lt("تایمر سریع", "Quick Timer"),
            actions = listOf(
                act("timer", "duration" to "10"),
                act("notify", "text" to "زمان تمام شد")
            )
        ),
        Shortcut(
            id = "sc_morning", glyph = "sunrise", tint = Tints.SKY,
            name = lt("شروع صبح", "Morning Kickstart"),
            actions = listOf(
                act("dnd", "mode" to "sleep", "state" to "off"),
                act("brightness", "level" to "100"),
                act("speak", "text" to "صبح بخیر! روز خوبی داشته باشی")
            )
        )
    )

    // ---------------------------------------------------------------- gallery

    val gallery: List<GalleryItem> = listOf(
        GalleryItem(
            id = "g_evening", category = "home", glyph = "moon", tint = Tints.VIOLET,
            name = lt("آرامش شب", "Evening Wind-down"),
            desc = lt("موبایل را برای خواب آماده کن: مزاحم نشوید، نور کم، صدای ملایم و آلارم صبح.", "Get your phone ready for sleep: DND, dim light, low volume and a morning alarm."),
            actions = listOf(
                act("dnd", "mode" to "sleep", "state" to "on"),
                act("brightness", "level" to "20"),
                act("volume", "level" to "20"),
                act("alarm", "time" to "06:30")
            )
        ),
        GalleryItem(
            id = "g_morning", category = "essentials", glyph = "sunrise", tint = Tints.SKY,
            name = lt("شروع صبح", "Morning Kickstart"),
            desc = lt("خواب را خاموش کن، صفحه را روشن کن و یک صبح‌بخیر بشنو.", "Turn off Sleep focus, light up the screen and hear a good morning."),
            actions = listOf(
                act("dnd", "mode" to "sleep", "state" to "off"),
                act("brightness", "level" to "100"),
                act("speak", "text" to "صبح بخیر! روز خوبی داشته باشی")
            )
        ),
        GalleryItem(
            id = "g_deepwork", category = "focus", glyph = "play", tint = Tints.VIOLET,
            name = lt("تمرکز عمیق", "Deep Work"),
            desc = lt("یک جلسهٔ ۵۰ دقیقه‌ای بی‌مزاحمت با اعلان شروع.", "A distraction-free 50-minute session with a start notification."),
            actions = listOf(
                act("dnd", "mode" to "work", "state" to "on"),
                act("timer", "duration" to "50"),
                act("notify", "text" to "جلسهٔ تمرکز شروع شد")
            )
        ),
        GalleryItem(
            id = "g_reading", category = "home", glyph = "flashlight", tint = Tints.STEEL,
            name = lt("چراغ مطالعه", "Reading Light"),
            desc = lt("چراغ‌قوه روشن، نور کم و یک تایمر ۱۵ دقیقه‌ای برای مطالعه.", "Flashlight on, soft brightness and a 15-minute reading timer."),
            actions = listOf(
                act("flashlight", "state" to "on"),
                act("brightness", "level" to "20"),
                act("timer", "duration" to "15")
            )
        ),
        GalleryItem(
            id = "g_shareloc", category = "essentials", glyph = "pin", tint = Tints.SKY,
            name = lt("ارسال موقعیت", "Share Location"),
            desc = lt("لینک موقعیت را کپی کن و در تلگرام برای رفیقت بفرست.", "Copy your location link and send it on Telegram."),
            actions = listOf(
                act("copy", "text" to "https://maps.app.goo.gl/tapcard"),
                act("message", "text" to "دارم می‌رسم", "app" to "telegram")
            )
        ),
        GalleryItem(
            id = "g_meeting", category = "essentials", glyph = "bell", tint = Tints.VIOLET,
            name = lt("یادآور جلسه", "Meeting Reminder"),
            desc = lt("پنج دقیقه صبر کن، بعد اعلان و اعلام صوتی جلسه.", "Wait five minutes, then a notification and a spoken reminder."),
            actions = listOf(
                act("wait", "duration" to "5"),
                act("notify", "text" to "جلسه تا چند دقیقهٔ دیگر شروع می‌شود"),
                act("speak", "text" to "وقت جلسه‌ست")
            )
        ),
        GalleryItem(
            id = "g_sleeptimer", category = "home", glyph = "clock", tint = Tints.VIOLET,
            name = lt("تایمر خواب", "Sleep Timer"),
            desc = lt("تایمر ۳۰ دقیقه، صدای کم و حالت خواب.", "A 30-minute timer, low volume and Sleep focus."),
            actions = listOf(
                act("timer", "duration" to "30"),
                act("volume", "level" to "20"),
                act("dnd", "mode" to "sleep", "state" to "on")
            )
        ),
        GalleryItem(
            id = "g_quickcopy", category = "essentials", glyph = "copy", tint = Tints.STEEL,
            name = lt("کپی سریع", "Quick Copy"),
            desc = lt("یک متن پرتکرار را کپی کن و اعلانش را ببین.", "Copy a text you reuse and get a confirmation."),
            actions = listOf(
                act("copy", "text" to "کد تخفیف: TAPCARD"),
                act("notify", "text" to "در کلیپ‌بورد کپی شد")
            )
        )
    )

    val galleryCategories: List<String> = listOf("essentials", "focus", "home")
}
