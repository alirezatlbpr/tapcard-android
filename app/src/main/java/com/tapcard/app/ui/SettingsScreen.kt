package com.tapcard.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tapcard.app.data.Lang
import com.tapcard.app.engine.PermKind

private data class PermItem(
    val perm: PermKind,
    val title: String,
    val desc: String,
    val glyph: String,
    val tint: String
)

@Composable
fun SettingsScreen(
    controller: TapCardController,
    onRequestPermission: (PermKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) controller.refreshPermissions()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Reading permTick forces permission rows to refresh after returning from system settings.
    val tick = controller.permTick
    BackHandler { controller.showSettings = false }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(c.canvas)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircleButton(
                glyph = if (rtl) "chevron_right" else "chevron_left",
                onClick = { controller.showSettings = false }
            )
            Spacer(Modifier.width(10.dp))
            Text(ui.settings, style = TapType.title, color = c.ink)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 30.dp)
        ) {
            SectionLabel(ui.languageLabel)
            SegmentedControl(
                options = listOf(ui.langNameFa, ui.langNameEn),
                selectedIndex = if (controller.lang == Lang.FA) 0 else 1,
                onSelect = { index -> controller.selectLang(if (index == 0) Lang.FA else Lang.EN) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            SectionLabel(ui.themeLabel)
            val modes = listOf("dark", "light", "system")
            SegmentedControl(
                options = listOf(ui.themeDark, ui.themeLight, ui.themeSystem),
                selectedIndex = modes.indexOf(controller.theme).coerceAtLeast(0),
                onSelect = { index -> controller.selectTheme(modes[index]) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel(ui.sectionPermissions)
            Spacer(Modifier.height(4.dp))

            val items = listOf(
                PermItem(PermKind.DND, ui.permDnd, ui.permDndDesc, "moon", "violet"),
                PermItem(PermKind.WRITE_SETTINGS, ui.permWrite, ui.permWriteDesc, "sun", "sky"),
                PermItem(PermKind.NOTIFICATIONS, ui.permNotif, ui.permNotifDesc, "bell", "steel")
            )
            items.forEach { item ->
                @Suppress("UNUSED_VARIABLE")
                val refresh = tick
                PermissionRow(
                    item = item,
                    granted = controller.executor.isGranted(item.perm),
                    onAction = { onRequestPermission(item.perm) }
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel(ui.sectionAbout)
            Spacer(Modifier.height(4.dp))
            TapSurface(modifier = Modifier.fillMaxWidth(), corner = 22.dp) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile("bolt", "sky", 46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("TapCard", style = TapType.headline, color = c.ink)
                        Text(ui.versionLabel, style = TapType.footnote, color = c.ink3)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                ui.footnote,
                style = TapType.caption,
                color = c.ink3,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun PermissionRow(item: PermItem, granted: Boolean, onAction: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    TapSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        corner = 20.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(item.glyph, item.tint, 38.dp)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = TapType.tileTitle, color = c.ink)
                Spacer(Modifier.height(2.dp))
                Text(item.desc, style = TapType.caption, color = c.ink3)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (granted) c.success else c.warning, CircleShape)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (granted) ui.granted else ui.notGranted,
                        style = TapType.caption.copy(fontWeight = FontWeight.SemiBold),
                        color = if (granted) c.success else c.warning
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            if (granted) {
                GlyphIcon("check_circle", Modifier.size(24.dp), c.success)
            } else {
                SecondaryButton(
                    text = if (item.perm == PermKind.NOTIFICATIONS) ui.allow else ui.openSettings,
                    onClick = onAction
                )
            }
        }
    }
}
