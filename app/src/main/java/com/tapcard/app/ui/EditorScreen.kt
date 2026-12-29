package com.tapcard.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapcard.app.data.ActionSpec
import com.tapcard.app.data.Catalog
import com.tapcard.app.data.Lang
import com.tapcard.app.data.ShortcutAction
import com.tapcard.app.data.SlotKind
import com.tapcard.app.data.SlotSpec
import com.tapcard.app.data.Tints
import com.tapcard.app.data.resolve
import kotlinx.coroutines.delay

private data class ParamTarget(val actionIndex: Int, val slotKey: String)

@Composable
fun EditorScreen(controller: TapCardController) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val sc = controller.editing ?: return
    val focusManager = LocalFocusManager.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var showIconSheet by remember { mutableStateOf(false) }
    var showActionPicker by remember { mutableStateOf(false) }
    var paramTarget by remember { mutableStateOf<ParamTarget?>(null) }

    BackHandler {
        focusManager.clearFocus()
        controller.closeEditor()
    }

    val closeEditor = {
        focusManager.clearFocus()
        controller.closeEditor()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    onClick = closeEditor
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { closeEditor() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(ui.done, style = TapType.headline, color = c.skyInk)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 130.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { showIconSheet = true }
                ) {
                    IconTile(sc.glyph, sc.tint, 86.dp)
                }
                Spacer(Modifier.height(14.dp))

                BasicTextField(
                    value = sc.name.resolve(ui.lang),
                    onValueChange = { value ->
                        controller.updateEditing { draft ->
                            draft.copy(
                                name = if (ui.lang == Lang.FA) draft.name.copy(fa = value) else draft.name.copy(en = value)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TapType.title.copy(color = c.ink, textAlign = TextAlign.Center),
                    cursorBrush = SolidColor(c.sky),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.Center) {
                            if (sc.name.resolve(ui.lang).isBlank()) {
                                Text(
                                    text = ui.namePlaceholder,
                                    style = TapType.title.copy(textAlign = TextAlign.Center),
                                    color = c.ink3
                                )
                            }
                            inner()
                        }
                    }
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlyphIcon("pencil", Modifier.size(13.dp), c.ink3)
                    Spacer(Modifier.width(5.dp))
                    Text(ui.actionsCount(sc.actions.size), style = TapType.footnote, color = c.ink3)
                }
                Spacer(Modifier.height(22.dp))

                if (sc.actions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ui.edEmpty, style = TapType.callout, color = c.ink3, textAlign = TextAlign.Center)
                    }
                } else {
                    sc.actions.forEachIndexed { index, action ->
                        ActionCard(
                            action = action,
                            editable = true,
                            onSlotClick = { slotKey -> paramTarget = ParamTarget(index, slotKey) },
                            onRemove = {
                                controller.updateEditing { draft ->
                                    draft.copy(actions = draft.actions.filterIndexed { i, _ -> i != index })
                                }
                            },
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }

                AddActionTile { showActionPicker = true }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = ui.footnote,
                    style = TapType.caption,
                    color = c.ink3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(24.dp)
                .size(62.dp)
                .clip(CircleShape)
                .background(c.sky, CircleShape)
                .clickable {
                    focusManager.clearFocus()
                    controller.runShortcut(sc)
                },
            contentAlignment = Alignment.Center
        ) {
            GlyphIcon("play", Modifier.size(26.dp), c.onAccent)
        }
    }

    if (showIconSheet) {
        TapSheet(onDismiss = { showIconSheet = false }) { close ->
            IconPickerContent(
                currentGlyph = sc.glyph,
                currentTint = sc.tint,
                onPickGlyph = { glyph ->
                    controller.updateEditing { it.copy(glyph = glyph) }
                    close()
                },
                onPickTint = { tint ->
                    controller.updateEditing { it.copy(tint = tint) }
                },
                onClose = close
            )
        }
    }

    if (showActionPicker) {
        TapSheet(onDismiss = { showActionPicker = false }) { close ->
            ActionPickerContent(onPick = { spec ->
                controller.updateEditing { draft ->
                    draft.copy(actions = draft.actions + Catalog.newAction(spec))
                }
                close()
            })
        }
    }

    val target = paramTarget
    if (target != null) {
        val action = sc.actions.getOrNull(target.actionIndex)
        val spec = action?.let { Catalog.action(it.type) }
        if (action != null && spec != null) {
            val slot = spec.slot(target.slotKey)
            TapSheet(onDismiss = { paramTarget = null }) { close ->
                ParamSheetContent(
                    action = action,
                    slot = slot,
                    onValue = { value ->
                        controller.updateEditing { draft ->
                            draft.copy(
                                actions = draft.actions.mapIndexed { i, a ->
                                    if (i == target.actionIndex) {
                                        a.copy(params = a.params + (target.slotKey to value))
                                    } else {
                                        a
                                    }
                                }
                            )
                        }
                        close()
                    }
                )
            }
        } else {
            paramTarget = null
        }
    }
}

@Composable
private fun AddActionTile(onClick: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(c.surface1, shape)
            .border(1.dp, c.hairline, shape)
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlyphIcon("plus", Modifier.size(18.dp), c.skyInk)
        Spacer(Modifier.width(8.dp))
        Text(ui.addAction, style = TapType.callout.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconPickerContent(
    currentGlyph: String,
    currentTint: String,
    onPickGlyph: (String) -> Unit,
    onPickTint: (String) -> Unit,
    onClose: () -> Unit
) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
    ) {
        Text(ui.chooseIcon, style = TapType.section, color = c.ink)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Tints.all.forEach { tint ->
                val selected = tint == currentTint
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (selected) c.hairlineStrong else Color.Transparent, CircleShape)
                        .clickable { onPickTint(tint) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.tintBrush(tint), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) GlyphIcon("check", Modifier.size(18.dp), Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Glyph.picker.forEach { glyph ->
                val selected = glyph == currentGlyph
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) c.tintBrush(currentTint) else SolidColor(c.surface2), RoundedCornerShape(14.dp))
                        .border(1.dp, if (selected) c.sky else c.hairline, RoundedCornerShape(14.dp))
                        .clickable { onPickGlyph(glyph) },
                    contentAlignment = Alignment.Center
                ) {
                    GlyphIcon(glyph, Modifier.size(21.dp), if (selected) Color.White else c.ink2)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        SecondaryButton(text = ui.close, onClick = onClose, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ActionPickerContent(onPick: (ActionSpec) -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    var query by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("all") }
    val cats = listOf("all") + Catalog.categories
    val q = query.trim()
    val filtered = Catalog.actions.filter { spec ->
        (cat == "all" || spec.category == cat) &&
            (q.isEmpty() ||
                spec.name.fa.contains(q, true) || spec.name.en.contains(q, true) ||
                spec.desc.fa.contains(q, true) || spec.desc.en.contains(q, true))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.86f)
            .padding(horizontal = 20.dp)
    ) {
        Text(ui.addActionTitle, style = TapType.title, color = c.ink)
        Spacer(Modifier.height(12.dp))
        TapTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = ui.searchActions,
            leadingIcon = "search"
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cats) { key ->
                FilterChipPill(
                    text = if (key == "all") ui.catAll else Catalog.categoryName(key, ui.lang),
                    selected = cat == key,
                    onClick = { cat = key }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.type }) { spec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onPick(spec) }
                        .padding(horizontal = 6.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(spec.glyph, spec.tint, 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(spec.name.resolve(ui.lang), style = TapType.tileTitle, color = c.ink)
                        Text(
                            spec.desc.resolve(ui.lang),
                            style = TapType.caption,
                            color = c.ink3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    GlyphIcon("plus", Modifier.size(18.dp), c.ink3)
                }
            }
        }
    }
}

@Composable
private fun ParamSheetContent(action: ShortcutAction, slot: SlotSpec, onValue: (String) -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
    ) {
        Text(ui.chooseValue(slot.label.resolve(ui.lang)), style = TapType.section, color = c.ink)
        Spacer(Modifier.height(14.dp))
        when (val kind = slot.kind) {
            is SlotKind.Choice -> ChoiceList(kind, action.params[slot.key] ?: "", onValue)
            is SlotKind.Text -> TextSlotEditor(
                initial = action.params[slot.key] ?: "",
                placeholder = slot.label.resolve(ui.lang),
                onValue = onValue
            )
            is SlotKind.Time -> TimeSlotEditor(action.params[slot.key] ?: "07:00", onValue)
        }
    }
}

@Composable
private fun ChoiceList(kind: SlotKind.Choice, current: String, onValue: (String) -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        kind.options.forEach { opt ->
            val selected = opt.value == current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) c.surface3 else Color.Transparent, RoundedCornerShape(14.dp))
                    .clickable { onValue(opt.value) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = opt.label.resolve(ui.lang),
                    style = TapType.body.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                    color = if (selected) c.ink else c.ink2,
                    modifier = Modifier.weight(1f)
                )
                if (selected) GlyphIcon("check", Modifier.size(18.dp), c.skyInk)
            }
        }
    }
}

@Composable
private fun TextSlotEditor(initial: String, placeholder: String, onValue: (String) -> Unit) {
    val ui = LocalUi.current
    var text by remember(initial) { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(280)
        runCatching { focus.requestFocus() }
    }
    Column {
        TapTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = placeholder,
            singleLine = false,
            minHeight = 112.dp,
            focusRequester = focus,
            background = LocalTapColors.current.surface2,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onValue(text) })
        )
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = ui.save,
            onClick = { onValue(text) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TimeSlotEditor(initial: String, onValue: (String) -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val m = Regex("^(\\d{1,2}):(\\d{2})").find(initial)
    var hour by remember(initial) {
        mutableStateOf((m?.groupValues?.get(1)?.toIntOrNull() ?: 7).coerceIn(0, 23))
    }
    var minute by remember(initial) {
        mutableStateOf((((m?.groupValues?.get(2)?.toIntOrNull() ?: 0) / 5) * 5).coerceIn(0, 55))
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeStepper(
                value = hour,
                onUp = { hour = (hour + 1) % 24 },
                onDown = { hour = (hour + 23) % 24 }
            )
            Text(
                text = ":",
                style = TapType.title.copy(fontSize = 40.sp, lineHeight = 46.sp),
                color = c.ink2,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            TimeStepper(
                value = minute,
                onUp = { minute = (minute + 5) % 60 },
                onDown = { minute = (minute + 55) % 60 }
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            listOf("06:30", "07:00", "08:00", "22:00").forEach { preset ->
                FilterChipPill(text = Catalog.formattedTime(preset, ui.lang), selected = false) {
                    val pm = Regex("^(\\d{1,2}):(\\d{2})").find(preset)!!
                    hour = pm.groupValues[1].toInt()
                    minute = pm.groupValues[2].toInt()
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = ui.save,
            onClick = { onValue(String.format("%02d:%02d", hour, minute)) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TimeStepper(value: Int, onUp: () -> Unit, onDown: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconCircleButton(glyph = "chevron_up", onClick = onUp, size = 42.dp, glyphSize = 20.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = ui.d(String.format("%02d", value)),
            style = TapType.title.copy(fontSize = 40.sp, lineHeight = 48.sp),
            color = c.ink
        )
        Spacer(Modifier.height(6.dp))
        IconCircleButton(glyph = "chevron_down", onClick = onDown, size = 42.dp, glyphSize = 20.dp)
    }
}

