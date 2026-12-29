package com.tapcard.app.data

import kotlinx.serialization.Serializable

@Serializable
data class LocalizedText(val fa: String, val en: String)

fun lt(fa: String, en: String) = LocalizedText(fa, en)

fun LocalizedText.resolve(lang: Lang): String = if (lang == Lang.FA) fa else en

enum class Lang(val code: String) {
    FA("fa"), EN("en");

    companion object {
        fun from(code: String?): Lang = if (code == "en") EN else FA
    }
}

/** Converts ASCII digits in a string to Persian digits. */
fun faDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        sb.append(
            when (ch) {
                in '0'..'9' -> '۰' + (ch - '0')
                else -> ch
            }
        )
    }
    return sb.toString()
}

@Serializable
data class ShortcutAction(
    val id: String,
    val type: String,
    val params: Map<String, String> = emptyMap()
)

@Serializable
data class Shortcut(
    val id: String,
    val name: LocalizedText,
    val glyph: String = "bolt",
    val tint: String = "sky",
    val actions: List<ShortcutAction> = emptyList()
)

@Serializable
data class GalleryItem(
    val id: String,
    val category: String,
    val name: LocalizedText,
    val desc: LocalizedText,
    val glyph: String,
    val tint: String,
    val actions: List<ShortcutAction>
)

@Serializable
data class Friend(val code: String, val name: String)

@Serializable
data class SharedItem(
    val id: String,
    val kind: String,
    val title: String,
    val friendCode: String,
    val done: Boolean = false,
    val shortcutId: String? = null,
    val createdAt: Long = 0L
)

@Serializable
data class Account(val displayName: String, val username: String, val code: String)

@Serializable
data class SocialState(
    val account: Account? = null,
    val friends: List<Friend> = emptyList(),
    val shared: List<SharedItem> = emptyList()
)

object Tints {
    const val SKY = "sky"
    const val STEEL = "steel"
    const val VIOLET = "violet"
    val all = listOf(SKY, STEEL, VIOLET)
}
