package com.tapcard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tapcard.app.data.Friend
import com.tapcard.app.data.LocalizedText
import com.tapcard.app.data.SharedItem
import com.tapcard.app.data.resolve

private enum class FriendSheet { NewTask, ShareShortcut }

@Composable
fun FriendsScreen(controller: TapCardController, modifier: Modifier = Modifier) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val social = controller.social
    var codeInput by rememberSaveable { mutableStateOf("") }
    var sheet by remember { mutableStateOf<FriendSheet?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 118.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(ui.friends, style = TapType.largeTitle, color = c.ink)
            Spacer(Modifier.height(6.dp))
            Text(ui.friendsSub, style = TapType.callout, color = c.ink2)
            Spacer(Modifier.height(18.dp))

            // ------------------------------------------------ account card
            val acc = social.account
            TapSurface(modifier = Modifier.fillMaxWidth(), corner = 26.dp) {
                Column(Modifier.padding(18.dp)) {
                    if (acc == null) {
                        Text(ui.signedOutTitle, style = TapType.section, color = c.ink)
                        Spacer(Modifier.height(6.dp))
                        Text(ui.signedOutDesc, style = TapType.footnote, color = c.ink2)
                        Spacer(Modifier.height(14.dp))
                        var displayName by rememberSaveable { mutableStateOf("") }
                        var username by rememberSaveable { mutableStateOf("") }
                        var error by remember { mutableStateOf<LocalizedText?>(null) }
                        TapTextField(
                            value = displayName,
                            onValueChange = { displayName = it; error = null },
                            placeholder = ui.displayName,
                            background = c.surface2
                        )
                        Spacer(Modifier.height(8.dp))
                        TapTextField(
                            value = username,
                            onValueChange = { username = it; error = null },
                            placeholder = ui.username,
                            leadingIcon = "user",
                            background = c.surface2
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            ui.usernameHint,
                            style = TapType.caption,
                            color = c.ink3,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        val err = error
                        if (err != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                err.resolve(ui.lang),
                                style = TapType.footnote,
                                color = c.danger,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton(
                            text = ui.createAccount,
                            onClick = { error = controller.createAccount(displayName, username) },
                            modifier = Modifier.fillMaxWidth(),
                            icon = "user_plus"
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(c.surface3, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    acc.displayName.take(1).uppercase(),
                                    style = TapType.headline,
                                    color = c.ink
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    acc.displayName,
                                    style = TapType.headline,
                                    color = c.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "@" + acc.username,
                                    style = TapType.footnote,
                                    color = c.ink3,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(ui.yourCode, style = TapType.caption, color = c.ink3)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c.surface2, RoundedCornerShape(10.dp))
                                        .border(1.dp, c.hairline, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        acc.code,
                                        style = TapType.headline.copy(fontSize = 18.sp),
                                        color = c.skyInk
                                    )
                                }
                            }
                            SecondaryButton(
                                text = ui.copyCode,
                                onClick = { controller.copyToClipboard(acc.code) },
                                icon = "copy"
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                text = ui.signOut,
                                style = TapType.footnote.copy(fontWeight = FontWeight.SemiBold),
                                color = c.ink3,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { controller.signOut() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ------------------------------------------------ add friend
            Row(verticalAlignment = Alignment.CenterVertically) {
                TapTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase() },
                    placeholder = ui.addFriendPlaceholder,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        if (codeInput.isNotBlank()) {
                            controller.submitFriendCode(codeInput)
                            codeInput = ""
                        }
                    })
                )
                Spacer(Modifier.width(8.dp))
                SecondaryButton(
                    text = ui.add,
                    icon = "user_plus",
                    iconTint = c.skyInk,
                    onClick = {
                        if (codeInput.isNotBlank()) {
                            controller.submitFriendCode(codeInput)
                            codeInput = ""
                        }
                    }
                )
            }

            // ------------------------------------------------ suggestions
            val suggestions = controller.suggestions()
            if (suggestions.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                SectionLabel(ui.suggested)
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { friend ->
                        SuggestionRow(friend) { controller.addFriend(friend) }
                    }
                }
            }

            // ------------------------------------------------ friends list
            Spacer(Modifier.height(20.dp))
            SectionLabel(ui.myFriends)
            Spacer(Modifier.height(4.dp))
            if (social.friends.isEmpty()) {
                Text(
                    ui.noFriends,
                    style = TapType.footnote,
                    color = c.ink3,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    social.friends.forEach { friend ->
                        FriendRow(friend) { controller.removeFriend(friend.code) }
                    }
                }
            }

            // ------------------------------------------------ shared
            Spacer(Modifier.height(24.dp))
            Text(ui.shared, style = TapType.section, color = c.ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = ui.newTask,
                    icon = "list_checks",
                    iconTint = c.skyInk,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (social.friends.isEmpty()) {
                            controller.toast("اول یک دوست اضافه کن.", "Add a friend first.")
                        } else {
                            sheet = FriendSheet.NewTask
                        }
                    }
                )
                SecondaryButton(
                    text = ui.shareShortcutBtn,
                    icon = "share",
                    iconTint = c.violetInk,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (social.friends.isEmpty()) {
                            controller.toast("اول یک دوست اضافه کن.", "Add a friend first.")
                        } else if (controller.shortcuts.isEmpty()) {
                            controller.toast("شورت‌کاتی در کتابخانه نداری.", "No shortcuts in your library.")
                        } else {
                            sheet = FriendSheet.ShareShortcut
                        }
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            if (social.shared.isEmpty()) {
                Text(
                    ui.sharedEmpty,
                    style = TapType.footnote,
                    color = c.ink3,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    social.shared.forEach { item ->
                        SharedRow(
                            item = item,
                            friendName = controller.friendName(item.friendCode),
                            onToggle = { controller.toggleSharedDone(item.id) },
                            onRun = { controller.runShared(item) },
                            onRemove = { controller.removeShared(item.id) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    when (sheet) {
        FriendSheet.NewTask -> TapSheet(onDismiss = { sheet = null }) { close ->
            NewTaskSheet(controller, onDone = { close() })
        }
        FriendSheet.ShareShortcut -> TapSheet(onDismiss = { sheet = null }) { close ->
            ShareShortcutSheet(controller, onDone = { close() })
        }
        null -> Unit
    }
}

@Composable
private fun Avatar(name: String, size: Int = 38) {
    val c = LocalTapColors.current
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(c.surface3, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            style = TapType.callout.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            color = c.ink
        )
    }
}

@Composable
private fun SuggestionRow(friend: Friend, onAdd: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    TapSurface(modifier = Modifier.fillMaxWidth(), corner = 16.dp) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(friend.name, 36)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(friend.name, style = TapType.tileTitle, color = c.ink)
                Text(friend.code, style = TapType.caption, color = c.ink3)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(c.surface2, CircleShape)
                    .border(1.dp, c.hairline, CircleShape)
                    .clickable { onAdd() },
                contentAlignment = Alignment.Center
            ) {
                GlyphIcon("plus", Modifier.size(16.dp), c.skyInk)
            }
        }
    }
}

@Composable
private fun FriendRow(friend: Friend, onRemove: () -> Unit) {
    val c = LocalTapColors.current
    TapSurface(modifier = Modifier.fillMaxWidth(), corner = 18.dp) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(friend.name, 38)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(friend.name, style = TapType.tileTitle, color = c.ink)
                Text(friend.code, style = TapType.caption, color = c.ink3)
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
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
private fun SharedRow(
    item: SharedItem,
    friendName: String,
    onToggle: () -> Unit,
    onRun: () -> Unit,
    onRemove: () -> Unit
) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val kindLabel = if (item.kind == "task") ui.task else ui.shortcut
    TapSurface(modifier = Modifier.fillMaxWidth(), corner = 18.dp) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.kind == "task") {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (item.done) c.sky else Color.Transparent, CircleShape)
                        .border(1.5.dp, if (item.done) c.sky else c.ink3, CircleShape)
                        .clickable { onToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    if (item.done) GlyphIcon("check", Modifier.size(14.dp), c.onAccent)
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(c.surface2, CircleShape)
                        .border(1.dp, c.hairline, CircleShape)
                        .clickable { onRun() },
                    contentAlignment = Alignment.Center
                ) {
                    GlyphIcon("play", Modifier.size(16.dp), c.skyInk)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = TapType.tileTitle.copy(
                        textDecoration = if (item.done) TextDecoration.LineThrough else null
                    ),
                    color = if (item.done) c.ink3 else c.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$kindLabel • ${ui.withFriend(friendName)}",
                    style = TapType.caption,
                    color = c.ink3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewTaskSheet(controller: TapCardController, onDone: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    var title by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val friends = controller.social.friends
    var selected by remember { mutableStateOf(friends.firstOrNull()?.code ?: "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
    ) {
        Text(ui.newTaskTitle, style = TapType.section, color = c.ink)
        Spacer(Modifier.height(14.dp))
        TapTextField(
            value = title,
            onValueChange = { title = it; error = false },
            placeholder = ui.taskTitlePlaceholder,
            background = c.surface2
        )
        if (error) {
            Spacer(Modifier.height(6.dp))
            Text(ui.needTitle, style = TapType.footnote, color = c.danger)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            ui.pickFriend,
            style = TapType.footnote.copy(fontWeight = FontWeight.SemiBold),
            color = c.ink3
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            friends.forEach { f ->
                FilterChipPill(
                    text = "${f.name} · ${f.code}",
                    selected = selected == f.code
                ) { selected = f.code }
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = ui.create,
            icon = "plus",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val friend = friends.firstOrNull { it.code == selected }
                if (title.isBlank()) {
                    error = true
                } else if (friend != null && controller.addSharedTask(title, friend)) {
                    onDone()
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShareShortcutSheet(controller: TapCardController, onDone: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val friends = controller.social.friends
    val shortcuts = controller.shortcuts
    var selectedFriend by remember { mutableStateOf(friends.firstOrNull()?.code ?: "") }
    var selectedShortcut by remember { mutableStateOf(shortcuts.firstOrNull()?.id ?: "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 22.dp)
    ) {
        Text(ui.shareShortcutTitle, style = TapType.section, color = c.ink)
        Spacer(Modifier.height(14.dp))
        Text(
            ui.pickShortcut,
            style = TapType.footnote.copy(fontWeight = FontWeight.SemiBold),
            color = c.ink3
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 216.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            shortcuts.forEach { sc ->
                val sel = sc.id == selectedShortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) c.surface3 else Color.Transparent, RoundedCornerShape(14.dp))
                        .clickable { selectedShortcut = sc.id }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(sc.glyph, sc.tint, 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        sc.name.resolve(ui.lang),
                        style = TapType.callout,
                        color = if (sel) c.ink else c.ink2,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (sel) GlyphIcon("check", Modifier.size(16.dp), c.skyInk)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            ui.pickFriend,
            style = TapType.footnote.copy(fontWeight = FontWeight.SemiBold),
            color = c.ink3
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            friends.forEach { f ->
                FilterChipPill(
                    text = "${f.name} · ${f.code}",
                    selected = selectedFriend == f.code
                ) { selectedFriend = f.code }
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = ui.shareWithFriend,
            icon = "share",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val friend = friends.firstOrNull { it.code == selectedFriend }
                val sc = shortcuts.firstOrNull { it.id == selectedShortcut }
                if (friend != null && sc != null) {
                    controller.shareShortcut(sc, friend)
                    onDone()
                }
            }
        )
    }
}
