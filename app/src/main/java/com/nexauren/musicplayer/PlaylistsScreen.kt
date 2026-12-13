package com.nexauren.musicplayer2

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun PlaylistsScreen(
    modifier: Modifier,
    songs: List<Song>,
    vm: PlayerViewModel
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember(context) { PlaylistStore(context) }
    var revision by remember { mutableIntStateOf(0) }
    val playlists = remember(revision) { store.load() }
    var activeId by remember { mutableStateOf<String?>(null) }
    var addingSongs by remember { mutableStateOf(false) }
    var selectedSongIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var nameDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var deleteId by remember { mutableStateOf<String?>(null) }

    val activePlaylist = playlists.firstOrNull { it.id == activeId }
    val songLookup = remember(songs) { songs.associateBy { it.id } }
    val activeSongs = activePlaylist?.songIds.orEmpty().mapNotNull(songLookup::get)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (activePlaylist == null) {
            item {
                PlaylistHero(
                    title = I18n.t("Your playlists"),
                    subtitle = I18n.t("Build collections from the music stored on this device."),
                    count = playlists.size
                )
            }
            item {
                Button(
                    onClick = {
                        editingId = null
                        nameInput = ""
                        nameDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.size(8.dp))
                    Text(I18n.t("Create playlist"))
                }
            }
            if (playlists.isEmpty()) {
                item {
                    PlaylistEmptyState(
                        title = I18n.t("No playlists yet"),
                        subtitle = I18n.t("Create your first playlist and organize your favorite tracks.")
                    )
                }
            } else {
                items(playlists, key = { it.id }) { playlist ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            activeId = playlist.id
                            addingSongs = false
                            selectedSongIds = emptySet()
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlaylistGlyph()
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(
                                    playlist.name,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${playlist.songIds.size} ${I18n.t("tracks")}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = {
                                editingId = playlist.id
                                nameInput = playlist.name
                                nameDialog = true
                            }) {
                                Icon(Icons.Filled.Edit, I18n.t("Rename playlist"))
                            }
                            IconButton(onClick = { deleteId = playlist.id }) {
                                Icon(Icons.Filled.DeleteOutline, I18n.t("Delete playlist"), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        activeId = null
                        addingSongs = false
                        selectedSongIds = emptySet()
                    }) {
                        Icon(Icons.Filled.ArrowBack, I18n.t("Back"))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(I18n.t("PLAYLIST"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                        Text(activePlaylist.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = {
                        editingId = activePlaylist.id
                        nameInput = activePlaylist.name
                        nameDialog = true
                    }) {
                        Icon(Icons.Filled.Edit, I18n.t("Rename playlist"))
                    }
                }
            }

            if (addingSongs) {
                item {
                    PlaylistHero(
                        title = I18n.t("Add tracks"),
                        subtitle = I18n.t("Choose songs to include in this playlist."),
                        count = selectedSongIds.size
                    )
                }
                item {
                    Button(
                        onClick = {
                            store.addSongs(activePlaylist.id, selectedSongIds.toList())
                            revision++
                            selectedSongIds = emptySet()
                            addingSongs = false
                        },
                        enabled = selectedSongIds.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Filled.Check, null)
                        Spacer(Modifier.size(8.dp))
                        Text(I18n.t("Add selected tracks"))
                    }
                }
                items(songs, key = { it.id }) { song ->
                    val checked = song.id in selectedSongIds
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedSongIds = if (checked) selectedSongIds - song.id else selectedSongIds + song.id
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (checked) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedSongIds = if (it) selectedSongIds + song.id else selectedSongIds - song.id
                                }
                            )
                            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                                Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(formatPlaylistDuration(song.duration), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            } else {
                item {
                    PlaylistHero(
                        title = I18n.t("Playlist collection"),
                        subtitle = "${activeSongs.size} ${I18n.t("tracks")} • ${I18n.t("Stored on this device")}",
                        count = activeSongs.size
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.playSongs(activeSongs) },
                                enabled = activeSongs.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, null)
                                Spacer(Modifier.size(6.dp))
                                Text(I18n.t("Play all"))
                            }
                            FilledTonalButton(
                                onClick = { vm.playSongs(activeSongs.shuffled()) },
                                enabled = activeSongs.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.Shuffle, null)
                                Spacer(Modifier.size(6.dp))
                                Text(I18n.t("Shuffle"))
                            }
                        }
                        FilledTonalButton(
                            onClick = { vm.addSongsToQueue(activeSongs) },
                            enabled = activeSongs.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.QueueMusic, null)
                            Spacer(Modifier.size(7.dp))
                            Text(I18n.t("Add to queue"))
                        }
                        Button(
                            onClick = {
                                addingSongs = true
                                selectedSongIds = emptySet()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.PlaylistAdd, null)
                            Spacer(Modifier.size(7.dp))
                            Text(I18n.t("Add tracks"))
                        }
                    }
                }
                if (activeSongs.isEmpty()) {
                    item {
                        PlaylistEmptyState(
                            title = I18n.t("This playlist is empty"),
                            subtitle = I18n.t("Add tracks from your music library to start listening.")
                        )
                    }
                } else {
                    items(activeSongs, key = { it.id }) { song ->
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.MusicNote, null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                    Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                                    Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { vm.play(song) }) {
                                    Icon(Icons.Filled.PlayArrow, I18n.t("Play"))
                                }
                                IconButton(onClick = {
                                    store.removeSong(activePlaylist.id, song.id)
                                    revision++
                                }) {
                                    Icon(Icons.Filled.DeleteOutline, I18n.t("Remove track"), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (nameDialog) {
        AlertDialog(
            onDismissRequest = { nameDialog = false },
            title = { Text(I18n.t(if (editingId == null) "Create playlist" else "Rename playlist")) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(48) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(I18n.t("Playlist name")) }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val changed = if (editingId == null) {
                        store.create(nameInput) != null
                    } else {
                        store.rename(editingId!!, nameInput)
                    }
                    if (changed) {
                        revision++
                        nameDialog = false
                    }
                }) { Text(I18n.t("Save")) }
            },
            dismissButton = {
                TextButton(onClick = { nameDialog = false }) { Text(I18n.t("Cancel")) }
            }
        )
    }

    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text(I18n.t("Delete playlist?")) },
            text = { Text(I18n.t("This only removes the playlist. Your audio files stay untouched.")) },
            confirmButton = {
                TextButton(onClick = {
                    store.delete(id)
                    if (activeId == id) activeId = null
                    deleteId = null
                    revision++
                }) { Text(I18n.t("Delete"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text(I18n.t("Cancel")) }
            }
        )
    }
}

@Composable
private fun PlaylistHero(title: String, subtitle: String, count: Int) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = .96f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = .92f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = .90f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(62.dp).clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = .18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlaylistPlay, null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(subtitle, color = Color.White.copy(alpha = .82f), style = MaterialTheme.typography.bodySmall)
                }
                Text(count.toString(), style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun PlaylistGlyph() {
    Box(
        Modifier.size(54.dp).clip(RoundedCornerShape(17.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = .28f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = .18f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.PlaylistPlay, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun PlaylistEmptyState(title: String, subtitle: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlaylistGlyph()
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.ExtraBold)
            Text(
                subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatPlaylistDuration(milliseconds: Long): String {
    val seconds = milliseconds.coerceAtLeast(0L) / 1000L
    return "${seconds / 60L}:${(seconds % 60L).toString().padStart(2, '0')}"
}
