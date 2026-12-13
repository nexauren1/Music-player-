package com.nexauren.musicplayer2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun QueueScreen(
    modifier: Modifier,
    vm: PlayerViewModel,
    onBack: () -> Unit
) {
    val revision by vm.queueVersion.collectAsState()
    val shuffleEnabled by vm.shuffleEnabled.collectAsState()
    val entries = remember(revision) { vm.queueEntries() }
    val currentId = remember(revision) { vm.queueCurrentMediaId() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, I18n.t("Back"))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        I18n.t("Playback queue"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        entries.size.toString() + " " + I18n.t("tracks") + " • " + I18n.t("Reorder your next tracks"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (entries.isNotEmpty()) {
                    IconButton(onClick = vm::clearQueue) {
                        Icon(Icons.Filled.ClearAll, I18n.t("Clear queue"), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (entries.isNotEmpty()) {
            item {
                FilledTonalButton(
                    onClick = { vm.toggleShuffle() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        Icons.Filled.Shuffle,
                        null,
                        tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(I18n.t(if (shuffleEnabled) "Shuffle is on" else "Enable shuffle"))
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            null,
                            modifier = Modifier.size(38.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(I18n.t("The playback queue is empty."), fontWeight = FontWeight.Bold)
                        Text(
                            I18n.t("Add tracks from your library or a playlist."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            itemsIndexed(entries, key = { _, entry -> entry.mediaId }) { index, entry ->
                val isCurrent = entry.mediaId == currentId
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = if (isCurrent) androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = .55f)
                    ) else null
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            (index + 1).toString().padStart(2, '0'),
                            Modifier.padding(horizontal = 7.dp),
                            fontWeight = FontWeight.Black,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(
                            Modifier.weight(1f).padding(start = 4.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = if (isCurrent) .24f else 0f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(vertical = 5.dp)
                        ) {
                            Text(
                                entry.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (entry.isVideo) I18n.t("Video") + " • " + entry.subtitle else entry.subtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (isCurrent) {
                                Text(
                                    I18n.t("Now playing"),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        IconButton(onClick = { vm.playQueueItem(index) }) {
                            Icon(Icons.Filled.PlayArrow, I18n.t("Play"))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                enabled = index > 0,
                                onClick = { vm.moveQueueItem(index, index - 1) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Filled.ArrowUpward, I18n.t("Move up"))
                            }
                            IconButton(
                                enabled = index < entries.lastIndex,
                                onClick = { vm.moveQueueItem(index, index + 1) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Filled.ArrowDownward, I18n.t("Move down"))
                            }
                        }
                        IconButton(onClick = { vm.removeFromQueueMedia(entry.mediaId) }) {
                            Icon(Icons.Filled.DeleteOutline, I18n.t("Remove from queue"), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
