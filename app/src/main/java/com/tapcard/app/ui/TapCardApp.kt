package com.tapcard.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.tapcard.app.data.Lang
import com.tapcard.app.data.resolve
import com.tapcard.app.engine.PermKind
import kotlinx.coroutines.delay

@Composable
fun TapCardApp(controller: TapCardController) {
    val lang = controller.lang
    val ui = remember(lang) { UiStrings(lang) }
    val view = LocalView.current
    val dark = rememberIsDark(controller.theme)
    val dir = if (lang == Lang.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        controller.refreshPermissions()
        if (granted) controller.toast("اجازهٔ اعلان داده شد", "Notification permission granted")
    }

    val onRequestPermission: (PermKind) -> Unit = { perm ->
        if (perm == PermKind.NOTIFICATIONS && Build.VERSION.SDK_INT >= 33 && !controller.executor.isGranted(perm)) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            if (!controller.executor.openPermissionSettings(perm)) {
                controller.toast("صفحهٔ تنظیمات باز نشد", "Couldn't open settings")
            }
        }
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val insets = WindowCompat.getInsetsController(window, view)
            insets.isAppearanceLightStatusBars = !dark
            insets.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides dir, LocalUi provides ui) {
        TapTheme(dark = dark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LocalTapColors.current.canvas)
            ) {
                val editing = controller.editing
                when {
                    editing != null -> EditorScreen(controller)
                    controller.showSettings -> SettingsScreen(controller, onRequestPermission)
                    else -> MainTabs(controller)
                }
                RunBannerHost(
                    controller = controller,
                    onGrant = onRequestPermission,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                ToastHost(
                    controller = controller,
                    raised = editing == null && !controller.showSettings,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun MainTabs(controller: TapCardController) {
    var tab by rememberSaveable { mutableStateOf("library") }
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Header(controller)
            Box(Modifier.weight(1f)) {
                when (tab) {
                    "gallery" -> GalleryScreen(controller)
                    "friends" -> FriendsScreen(controller)
                    else -> LibraryScreen(controller)
                }
            }
        }
        TabBar(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 10.dp)
        )
    }
}

@Composable
private fun Header(controller: TapCardController) {
    val c = LocalTapColors.current
    val systemDark = isSystemInDarkTheme()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile("bolt", "sky", 32.dp)
        Spacer(Modifier.width(9.dp))
        Text(
            "TapCard",
            style = TapType.title.copy(fontSize = 20.sp, lineHeight = 26.sp),
            color = c.ink
        )
        Spacer(Modifier.weight(1f))
        MiniLanguageToggle(controller.lang) { controller.selectLang(it) }
        Spacer(Modifier.width(8.dp))
        IconCircleButton(
            glyph = if (c.isDark) "sun" else "moon",
            onClick = { controller.cycleTheme(systemDark) },
            size = 36.dp,
            glyphSize = 17.dp
        )
        Spacer(Modifier.width(8.dp))
        IconCircleButton(
            glyph = "settings",
            onClick = { controller.showSettings = true },
            size = 36.dp,
            glyphSize = 17.dp
        )
    }
}

@Composable
private fun TabBar(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(999.dp)
    val tabs = listOf(
        Triple("library", "grid", ui.library),
        Triple("gallery", "sparkles", ui.gallery),
        Triple("friends", "users", ui.friends)
    )
    Row(
        modifier = modifier
            .clip(shape)
            .background(c.surface1.copy(alpha = 0.97f), shape)
            .border(1.dp, c.hairline, shape)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (key, glyph, label) ->
            val sel = key == selected
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (sel) c.surface3 else Color.Transparent, RoundedCornerShape(999.dp))
                    .clickable { onSelect(key) }
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlyphIcon(glyph, Modifier.size(20.dp), if (sel) c.skyInk else c.ink3)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    style = TapType.caption.copy(
                        fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 12.sp
                    ),
                    color = if (sel) c.ink else c.ink3,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun RunBannerHost(
    controller: TapCardController,
    onGrant: (PermKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val run = controller.runState ?: return
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(c.surface2, shape)
                .border(1.dp, c.hairlineStrong, shape)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(run.glyph, run.tint, 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = run.name.resolve(ui.lang).ifBlank { ui.untitled },
                    style = TapType.tileTitle,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                when (run.status) {
                    RunStatus.RUNNING -> Text(
                        text = ui.runningStep(run.step + 1, run.total),
                        style = TapType.caption,
                        color = c.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RunStatus.DONE -> Text(
                        text = ui.runDone,
                        style = TapType.caption.copy(fontWeight = FontWeight.SemiBold),
                        color = c.success
                    )
                    RunStatus.STOPPED -> Text(
                        text = ui.stopped,
                        style = TapType.caption,
                        color = c.ink3
                    )
                    RunStatus.ERROR -> Text(
                        text = run.message?.resolve(ui.lang) ?: "",
                        style = TapType.caption,
                        color = c.danger,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    RunStatus.NEEDS_PERMISSION -> Text(
                        text = run.message?.resolve(ui.lang) ?: "",
                        style = TapType.caption,
                        color = c.warning,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            when (run.status) {
                RunStatus.RUNNING -> BannerButton(text = ui.stop, bg = c.surface3, fg = c.ink) {
                    controller.stopRun()
                }
                RunStatus.NEEDS_PERMISSION -> Row(verticalAlignment = Alignment.CenterVertically) {
                    BannerButton(text = ui.grantAccess, bg = c.sky, fg = c.onAccent) {
                        run.pendingPerm?.let(onGrant)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { controller.dismissRun() },
                        contentAlignment = Alignment.Center
                    ) {
                        GlyphIcon("x", Modifier.size(14.dp), c.ink3)
                    }
                }
                RunStatus.ERROR -> Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { controller.dismissRun() },
                    contentAlignment = Alignment.Center
                ) {
                    GlyphIcon("x", Modifier.size(14.dp), c.ink3)
                }
                RunStatus.DONE -> GlyphIcon("check_circle", Modifier.size(22.dp), c.success)
                RunStatus.STOPPED -> Unit
            }
        }
    }
}

@Composable
private fun BannerButton(text: String, bg: Color, fg: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg, shape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TapType.caption.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun ToastHost(controller: TapCardController, raised: Boolean, modifier: Modifier = Modifier) {
    val toast = controller.toast ?: return
    val ui = LocalUi.current
    val c = LocalTapColors.current
    LaunchedEffect(toast.id) {
        delay(2200)
        controller.clearToast(toast.id)
    }
    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(
                start = 24.dp,
                end = 24.dp,
                bottom = if (raised) 96.dp else 30.dp
            )
    ) {
        val shape = RoundedCornerShape(999.dp)
        Box(
            modifier = Modifier
                .clip(shape)
                .background(c.surface3, shape)
                .border(1.dp, c.hairline, shape)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(
                text = toast.text.resolve(ui.lang),
                style = TapType.callout,
                color = c.ink,
                maxLines = 2
            )
        }
    }
}
