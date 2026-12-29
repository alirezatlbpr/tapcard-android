package com.tapcard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tapcard.app.data.Catalog
import com.tapcard.app.data.GalleryItem
import com.tapcard.app.data.resolve

@Composable
fun GalleryScreen(controller: TapCardController, modifier: Modifier = Modifier) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    var detail by remember { mutableStateOf<GalleryItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(ui.gallery, style = TapType.largeTitle, color = c.ink)
            Spacer(Modifier.height(6.dp))
            Text(ui.gallerySub, style = TapType.callout, color = c.ink2)
        }
        Spacer(Modifier.height(22.dp))
        for (cat in Catalog.galleryCategories) {
            val catItems = Catalog.gallery.filter { it.category == cat }
            Text(
                text = Catalog.categoryName(cat, ui.lang),
                style = TapType.section,
                color = c.ink,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(catItems, key = { it.id }) { item ->
                    GalleryCard(item) { detail = item }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    detail?.let { item ->
        TapSheet(onDismiss = { detail = null }) { close ->
            GalleryDetail(
                item = item,
                onAdd = {
                    controller.addFromGallery(item)
                    close()
                }
            )
        }
    }
}

@Composable
private fun GalleryCard(item: GalleryItem, onClick: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .width(242.dp)
            .height(134.dp)
            .clip(shape)
            .background(c.surface1, shape)
            .border(1.dp, c.hairline, shape)
            .clickable { onClick() }
            .padding(15.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(item.glyph, item.tint, 40.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = item.name.resolve(ui.lang),
                    style = TapType.tileTitle,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.desc.resolve(ui.lang),
                style = TapType.footnote,
                color = c.ink2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GalleryDetail(item: GalleryItem, onAdd: () -> Unit) {
    val ui = LocalUi.current
    val c = LocalTapColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(item.glyph, item.tint, 60.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name.resolve(ui.lang), style = TapType.title, color = c.ink)
                Text(ui.actionsCount(item.actions.size), style = TapType.footnote, color = c.ink3)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(item.desc.resolve(ui.lang), style = TapType.body, color = c.ink2)
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item.actions.forEach { action ->
                ActionCard(action = action, editable = false, onSlotClick = null, onRemove = null)
            }
        }
        Spacer(Modifier.height(22.dp))
        PrimaryButton(
            text = ui.addToLibrary,
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            icon = "plus"
        )
    }
}

@Suppress("unused")
private val galleryHeaderWeight = FontWeight.SemiBold
