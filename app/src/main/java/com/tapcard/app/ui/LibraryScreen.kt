package com.tapcard.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapcard.app.data.Shortcut
import com.tapcard.app.data.resolve

@Composable
fun LibraryScreen(controller: TapCardController, modifier: Modifier = Modifier) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    var query by rememberSaveable { mutableStateOf("") }
    val list = controller.searchShortcuts(query)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text(ui.library, style = TapType.largeTitle, color = c.ink)
                Spacer(Modifier.height(14.dp))
                TapTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = ui.searchPlaceholder,
                    leadingIcon = "search",
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { query = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                GlyphIcon("x", Modifier.size(14.dp), c.ink3)
                            }
                        }
                    } else null
                )
                Spacer(Modifier.height(16.dp))
            }
        }

        if (list.isEmpty() && query.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ui.noResults, style = TapType.body, color = c.ink3)
                }
            }
        }

        items(list, key = { it.id }) { sc ->
            ShortcutTile(
                shortcut = sc,
                onRun = { controller.runShortcut(sc) },
                onEdit = { controller.editShortcut(sc) },
                onDuplicate = { controller.duplicateShortcut(sc) },
                onDelete = { controller.deleteShortcut(sc) }
            )
        }

        if (query.isEmpty()) {
            item {
                NewShortcutTile { controller.startNewShortcut() }
            }
        }
    }
}

@Composable
private fun ShortcutTile(
    shortcut: Shortcut,
    onRun: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(26.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 1f, stiffness = 400f),
        label = "tilePress"
    )
    var menuOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(c.surface1, shape)
                .border(1.dp, c.hairline, shape)
                .clickable(interactionSource = interaction, indication = null) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onRun()
                }
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                IconTile(shortcut.glyph, shortcut.tint, 44.dp)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { menuOpen = true },
                    contentAlignment = Alignment.Center
                ) {
                    GlyphIcon("more", Modifier.size(19.dp), c.ink3)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = shortcut.name.resolve(ui.lang).ifBlank { ui.untitled },
                style = TapType.tileTitle,
                color = c.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(ui.actionsCount(shortcut.actions.size), style = TapType.footnote, color = c.ink3)
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = c.surface2,
            border = BorderStroke(1.dp, c.hairline),
            shadowElevation = 10.dp
        ) {
            MenuRow(ui.edit, "pencil", c.ink) { menuOpen = false; onEdit() }
            MenuRow(ui.duplicate, "files", c.ink) { menuOpen = false; onDuplicate() }
            MenuRow(ui.delete, "trash", c.danger) { menuOpen = false; onDelete() }
        }
    }
}

@Composable
private fun MenuRow(label: String, glyph: String, color: Color, onClick: () -> Unit) {
    val c = LocalTapColors.current
    DropdownMenuItem(
        text = { Text(label, style = TapType.callout.copy(fontWeight = FontWeight.Medium), color = color) },
        leadingIcon = { GlyphIcon(glyph, Modifier.size(18.dp), color) },
        onClick = onClick
    )
}

@Composable
private fun NewShortcutTile(onClick: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(shape)
            .drawBehind {
                val stroke = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
                drawRoundRect(
                    color = c.hairlineStrong,
                    cornerRadius = CornerRadius(26.dp.toPx()),
                    style = stroke
                )
            }
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surface2)
                    .border(1.dp, c.hairline, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                GlyphIcon("plus", Modifier.size(20.dp), c.ink2)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = ui.newShortcut,
                style = TapType.tileTitle.copy(fontSize = 14.sp),
                color = c.ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
