package com.example.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.EmojiCatalog
import com.example.engine.EmojiCategory
import com.example.engine.SkinTone
import com.example.ui.theme.LocalGlossTheme

@Composable
fun EmojiDrawer(
    recentEmojis: List<String>,
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    var activeCategory by remember { mutableStateOf(EmojiCategory.SMILEYS) }
    var searchQuery by remember { mutableStateOf("") }
    var skinTone by remember { mutableStateOf(SkinTone.DEFAULT) }
    var showTones by remember { mutableStateOf(false) }

    val displayed = remember(activeCategory, searchQuery, recentEmojis) {
        if (searchQuery.isNotBlank()) EmojiCatalog.search(searchQuery)
        else EmojiCatalog.getEntries(activeCategory, recentEmojis)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(256.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        // Search + skin tone + close header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.keyBottom)
                    .border(
                        width = 1.dp,
                        color = theme.rimStart.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = theme.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search emojis…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary.copy(alpha = 0.7f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = theme.textPrimary,
                            fontSize = 13.sp
                        ),
                        cursorBrush = SolidColor(theme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emoji_search_input")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { showTones = !showTones }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("emoji_skin_tone_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(text = skinTone.swatch, fontSize = 18.sp)
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("emoji_close_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close_panel),
                    tint = theme.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showTones) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SkinTone.entries.forEach { tone ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(
                                if (tone == skinTone) theme.primary.copy(alpha = 0.25f)
                                else theme.keyBottom.copy(alpha = 0.4f)
                            )
                            .clickable {
                                skinTone = tone
                                showTones = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = tone.swatch, fontSize = 18.sp)
                    }
                }
            }
        }

        // Lazy paged grid for minimal RAM usage
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 44.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(displayed, key = { "${activeCategory.id}_${it.glyph}_${it.keywords}" }) { entry ->
                val glyph = EmojiCatalog.applySkinTone(entry, skinTone)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onEmojiSelected(glyph) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = glyph, fontSize = 24.sp)
                }
            }
        }

        // Category strip + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                EmojiCategory.entries.forEach { cat ->
                    val selected = cat == activeCategory && searchQuery.isEmpty()
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) theme.primary.copy(alpha = 0.22f)
                                else theme.keyboardDeckBottom.copy(alpha = 0f)
                            )
                            .clickable {
                                searchQuery = ""
                                activeCategory = cat
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = cat.iconGlyph, fontSize = 17.sp)
                    }
                }
            }
            IconButton(
                onClick = onBackspace,
                modifier = Modifier.testTag("emoji_backspace_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = theme.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
