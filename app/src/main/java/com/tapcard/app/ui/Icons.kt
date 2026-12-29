package com.tapcard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tapcard.app.R

object Glyph {
    private val map: Map<String, Int> = mapOf(
        "bolt" to R.drawable.ic_bolt,
        "wallet" to R.drawable.ic_wallet,
        "pin" to R.drawable.ic_pin,
        "play" to R.drawable.ic_play,
        "lamp" to R.drawable.ic_lamp,
        "clock" to R.drawable.ic_clock,
        "moon" to R.drawable.ic_moon,
        "sunrise" to R.drawable.ic_sunrise,
        "message" to R.drawable.ic_message,
        "sun" to R.drawable.ic_sun,
        "volume" to R.drawable.ic_volume,
        "volume_off" to R.drawable.ic_volume_off,
        "flashlight" to R.drawable.ic_flashlight,
        "music" to R.drawable.ic_music,
        "copy" to R.drawable.ic_copy,
        "link" to R.drawable.ic_link,
        "globe" to R.drawable.ic_globe,
        "bell" to R.drawable.ic_bell,
        "bell_ring" to R.drawable.ic_bell_ring,
        "bell_off" to R.drawable.ic_bell_off,
        "alarm" to R.drawable.ic_alarm,
        "hourglass" to R.drawable.ic_hourglass,
        "smartphone" to R.drawable.ic_smartphone,
        "vibrate" to R.drawable.ic_vibrate,
        "timer" to R.drawable.ic_timer,
        "send" to R.drawable.ic_send,
        "sparkles" to R.drawable.ic_sparkles,
        "headphones" to R.drawable.ic_headphones,
        "clipboard" to R.drawable.ic_clipboard,
        "star" to R.drawable.ic_star,
        "heart" to R.drawable.ic_heart,
        "settings" to R.drawable.ic_settings,
        "search" to R.drawable.ic_search,
        "plus" to R.drawable.ic_plus,
        "more" to R.drawable.ic_more,
        "x" to R.drawable.ic_x,
        "check" to R.drawable.ic_check,
        "check_circle" to R.drawable.ic_check_circle,
        "chevron_left" to R.drawable.ic_chevron_left,
        "chevron_right" to R.drawable.ic_chevron_right,
        "chevron_up" to R.drawable.ic_chevron_up,
        "chevron_down" to R.drawable.ic_chevron_down,
        "pencil" to R.drawable.ic_pencil,
        "trash" to R.drawable.ic_trash,
        "share" to R.drawable.ic_share,
        "users" to R.drawable.ic_users,
        "grid" to R.drawable.ic_grid,
        "monitor" to R.drawable.ic_monitor,
        "languages" to R.drawable.ic_languages,
        "palette" to R.drawable.ic_palette,
        "sliders" to R.drawable.ic_sliders,
        "log_out" to R.drawable.ic_log_out,
        "user_plus" to R.drawable.ic_user_plus,
        "user" to R.drawable.ic_user,
        "stop" to R.drawable.ic_stop,
        "square_pen" to R.drawable.ic_square_pen,
        "files" to R.drawable.ic_files,
        "rotate" to R.drawable.ic_rotate,
        "shield" to R.drawable.ic_shield,
        "circle" to R.drawable.ic_circle,
        "wifi" to R.drawable.ic_wifi,
        "calendar" to R.drawable.ic_calendar,
        "swap" to R.drawable.ic_swap,
        "list_checks" to R.drawable.ic_list_checks,
        "lock" to R.drawable.ic_lock,
        "info" to R.drawable.ic_info,
        "help" to R.drawable.ic_help
    )

    val picker: List<String> = listOf(
        "bolt", "wallet", "pin", "play", "lamp", "clock", "moon", "sunrise",
        "message", "sun", "volume", "flashlight", "music", "copy", "link", "globe",
        "bell", "alarm", "hourglass", "smartphone", "vibrate", "timer", "send", "sparkles",
        "headphones", "clipboard", "star", "heart"
    )

    fun res(name: String): Int = map[name] ?: R.drawable.ic_bolt
}

@Composable
fun GlyphIcon(name: String, modifier: Modifier = Modifier, tint: Color = Color.White) {
    Icon(
        painter = painterResource(id = Glyph.res(name)),
        contentDescription = null,
        modifier = modifier,
        tint = tint
    )
}

/** Rounded-square coloured icon badge used on tiles and action cards. */
@Composable
fun IconTile(
    glyph: String,
    tint: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(c.tintBrush(tint), shape),
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(
            name = glyph,
            modifier = Modifier.size(size * 0.54f),
            tint = Color.White
        )
    }
}
