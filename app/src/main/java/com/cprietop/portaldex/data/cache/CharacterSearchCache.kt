package com.cprietop.portaldex.data.cache

import com.cprietop.portaldex.domain.model.Character
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale

class CharacterSearchCache(
    private val clock: MonotonicClock,
    private val cacheDurationMillis: Long = 3 * 60 * 1_000L,
    private val maxEntries: Int = 50,
) {
    init {
        require(cacheDurationMillis > 0) { "Cache duration must be positive" }
        require(maxEntries > 0) { "Cache capacity must be positive" }
    }

    private data class Entry(val characters: List<Character>, val storedAt: Long)

    private val mutex = Mutex()
    private val entries = LinkedHashMap<String, Entry>()

    suspend fun get(query: String): List<Character>? = mutex.withLock {
        val key = query.cacheKey()
        val entry = entries[key] ?: return@withLock null
        if (clock.nowMillis() - entry.storedAt >= cacheDurationMillis) {
            entries.remove(key)
            null
        } else {
            // Return a copy so callers cannot mutate the stored list.
            entry.characters.toList()
        }
    }

    suspend fun put(query: String, characters: List<Character>) = mutex.withLock {
        val key = query.cacheKey()
        if (key.isEmpty()) return@withLock
        val now = clock.nowMillis()
        entries.entries.removeAll { now - it.value.storedAt >= cacheDurationMillis }
        entries.remove(key)
        entries[key] = Entry(characters.toList(), now)
        while (entries.size > maxEntries) {
            entries.remove(entries.keys.first())
        }
    }

    private fun String.cacheKey(): String = trim().lowercase(Locale.ROOT)
}
