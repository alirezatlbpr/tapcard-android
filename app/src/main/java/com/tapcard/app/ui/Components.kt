package com.tapcard.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapcard.app.data.Catalog
import com.tapcard.app.data.Lang
import com.tapcard.app.data.Seg
import com.tapcard.app.data.ShortcutAction
import kotlinx.coroutines.launch

/** Rounded neutral card surface with a 1dp hairline border. */
@Composable
fun TapSurface(
    modifier: Modifier = Modifier,
    corner: Dp = 26.dp,
    color: Color? = null,
    borderColor: Color? = null,
    content: @Composable () -> Unit
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color ?: c.surface1, shape)
            .border(1.dp, borderColor ?: c.hairline, shape)
    ) {
        content()
    }
}

@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(c.surface1)
            .border(1.dp, c.hairline, shape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) c.surface3 else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TapType.callout.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp),
                    color = if (selected) c.ink else c.ink2,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: String? = null,
    enabled: Boolean = true
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 1f, stiffness = 500f),
        label = "primaryPress"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(if (enabled) c.sky else c.surface3)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                GlyphIcon(icon, Modifier.size(18.dp), if (enabled) c.onAccent else c.ink3)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = TapType.button,
                color = if (enabled) c.onAccent else c.ink3,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: String? = null,
    iconTint: Color? = null,
    enabled: Boolean = true
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(c.surface2)
            .border(1.dp, c.hairline, shape)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                GlyphIcon(icon, Modifier.size(17.dp), iconTint ?: c.ink2)
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = TapType.callout.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) c.ink else c.ink3,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IconCircleButton(
    glyph: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    glyphSize: Dp = 18.dp,
    tint: Color? = null,
    background: Color? = null
) {
    val c = LocalTapColors.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background ?: c.surface1)
            .border(1.dp, c.hairline, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, Modifier.size(glyphSize), tint ?: c.ink2)
    }
}

@Composable
fun TapPill(
    text: String,
    tone: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(8.dp)
    var base = modifier.clip(shape).background(c.pillBg(tone), shape)
    if (onClick != null) base = base.clickable { onClick() }
    Box(modifier = base.padding(horizontal = 9.dp, vertical = 3.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = TapType.pill,
            color = c.pillFg(tone),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TapTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: String? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    minHeight: Dp = 48.dp,
    textStyle: TextStyle = TapType.body,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
    background: Color? = null
) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(14.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = if (focusRequester != null) modifier.focusRequester(focusRequester) else modifier,
        singleLine = singleLine,
        textStyle = textStyle.copy(color = c.ink),
        cursorBrush = SolidColor(c.sky),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .clip(shape)
                    .background(background ?: c.surface1, shape)
                    .border(1.dp, c.hairline, shape)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                if (leadingIcon != null) {
                    GlyphIcon(leadingIcon, Modifier.size(18.dp), c.ink3)
                    Spacer(Modifier.width(9.dp))
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle,
                            color = c.ink3,
                            maxLines = if (singleLine) 1 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
                if (trailingIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    trailingIcon()
                }
            }
        }
    )
}

@Composable
fun FilterChipPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) c.surface3 else c.surface1, shape)
            .border(1.dp, if (selected) c.hairlineStrong else c.hairline, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = TapType.footnote.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
            color = if (selected) c.ink else c.ink2,
            maxLines = 1
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val c = LocalTapColors.current
    Text(
        text = text,
        style = TapType.footnote.copy(fontWeight = FontWeight.SemiBold),
        color = c.ink3,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TapSheet(
    onDismiss: () -> Unit,
    content: @Composable (close: () -> Unit) -> Unit
) {
    val c = LocalTapColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface1,
        contentColor = c.ink,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = c.ink3, width = 40.dp, height = 4.dp) },
        scrimColor = Color.Black.copy(alpha = 0.55f)
    ) {
        content(close)
    }
}

/** Sentence card: icon tile + natural sentence with inline tappable parameter pills. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActionCard(
    action: ShortcutAction,
    editable: Boolean,
    onSlotClick: ((String) -> Unit)?,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val c = LocalTapColors.current
    val ui = LocalUi.current
    val spec = Catalog.action(action.type)
    val shape = RoundedCornerShape(20.dp)
    if (spec == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(c.surface1, shape)
                .border(1.dp, c.hairline, shape)
                .padding(14.dp)
        ) {
            Text(action.type, style = TapType.body, color = c.ink2)
        }
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface1, shape)
            .border(1.dp, c.hairline, shape)
            .padding(start = 12.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(spec.glyph, spec.tint, 34.dp)
        Spacer(Modifier.width(11.dp))
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (seg in spec.segments(ui.lang)) {
                when (seg) {
                    is Seg.Word -> Text(
                        text = seg.text,
                        style = TapType.sentence,
                        color = c.ink,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(vertical = 3.dp)
                    )
                    is Seg.Slot -> {
                        val slot = spec.slot(seg.key)
                        val value = Catalog.displayValue(action, slot, ui.lang)
                        TapPill(
                            text = value,
                            tone = slot.tone,
                            modifier = Modifier.align(Alignment.CenterVertically),
                            onClick = if (editable && onSlotClick != null) {
                                { onSlotClick(seg.key) }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
        if (editable && onRemove != null) {
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                GlyphIcon("x", Modifier.size(15.dp), c.ink3)
            }
        }
    }
}

@Composable
fun MiniLanguageToggle(lang: Lang, onSelect: (Lang) -> Unit) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(c.surface1, shape)
            .border(1.dp, c.hairline, shape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LangOption("FA", lang == Lang.FA) { onSelect(Lang.FA) }
        LangOption("EN", lang == Lang.EN) { onSelect(Lang.EN) }
    }
}

@Composable
private fun LangOption(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) c.surface3 else Color.Transparent, shape)
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TapType.caption.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
            color = if (selected) c.ink else c.ink3,
            maxLines = 1
        )
    }
}

@Suppress("unused")
private val unusedSpring = Spring.DampingRatioNoBouncy
