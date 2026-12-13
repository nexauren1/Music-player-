package com.nexauren.musicplayer2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class LocalPlaylist(
    val id: String,
    val name: String,
    val songIds: List<Long>,
    val updatedAt: Long
)

/**
 * User playlists are stored locally. The music library itself remains in MediaStore,
 * so playlist records only keep stable MediaStore song IDs.
 */
class PlaylistStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("local_playlists", Context.MODE_PRIVATE)

    @Synchronized
    fun load(): List<LocalPlaylist> {
        val raw = prefs.getString(KEY_PLAYLISTS, "[]").orEmpty()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val ids = item.optJSONArray("songs") ?: JSONArray()
                    val songIds = buildList {
                        for (songIndex in 0 until ids.length()) {
                            val id = ids.optLong(songIndex, -1L)
                            if (id > 0L) add(id)
                        }
                    }.distinct()
                    val id = item.optString("id").ifBlank { UUID.randomUUID().toString() }
                    val name = item.optString("name").trim()
                    if (name.isNotBlank()) {
                        add(
                            LocalPlaylist(
                                id = id,
                                name = name,
                                songIds = songIds,
                                updatedAt = item.optLong("updatedAt", 0L)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun create(name: String): LocalPlaylist? {
        val cleanName = name.trim().take(48)
        if (cleanName.isBlank()) return null
        val current = load()
        if (current.any { it.name.equals(cleanName, ignoreCase = true) }) return null
        val playlist = LocalPlaylist(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            songIds = emptyList(),
            updatedAt = System.currentTimeMillis()
        )
        save(current + playlist)
        return playlist
    }

    @Synchronized
    fun rename(id: String, name: String): Boolean {
        val cleanName = name.trim().take(48)
        if (cleanName.isBlank()) return false
        val current = load()
        if (current.any { it.id != id && it.name.equals(cleanName, ignoreCase = true) }) return false
        if (current.none { it.id == id }) return false
        save(current.map {
            if (it.id == id) it.copy(name = cleanName, updatedAt = System.currentTimeMillis()) else it
        })
        return true
    }

    @Synchronized
    fun addSongs(id: String, songIds: List<Long>): Boolean {
        val current = load()
        if (current.none { it.id == id }) return false
        val validIds = songIds.filter { it > 0L }
        save(current.map {
            if (it.id == id) {
                it.copy(
                    songIds = (it.songIds + validIds).distinct(),
                    updatedAt = System.currentTimeMillis()
                )
            } else it
        })
        return true
    }

    @Synchronized
    fun removeSong(playlistId: String, songId: Long): Boolean {
        val current = load()
        if (current.none { it.id == playlistId }) return false
        save(current.map {
            if (it.id == playlistId) {
                it.copy(
                    songIds = it.songIds.filterNot { id -> id == songId },
                    updatedAt = System.currentTimeMillis()
                )
            } else it
        })
        return true
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val current = load()
        if (current.none { it.id == id }) return false
        save(current.filterNot { it.id == id })
        return true
    }

    private fun save(playlists: List<LocalPlaylist>) {
        val array = JSONArray()
        playlists.forEach { playlist ->
            val songs = JSONArray().apply { playlist.songIds.forEach(::put) }
            array.put(
                JSONObject()
                    .put("id", playlist.id)
                    .put("name", playlist.name)
                    .put("songs", songs)
                    .put("updatedAt", playlist.updatedAt)
            )
        }
        prefs.edit().putString(KEY_PLAYLISTS, array.toString()).apply()
    }

    private companion object {
        const val KEY_PLAYLISTS = "items_v1"
    }
}
