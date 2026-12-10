package com.cprietop.portaldex.data.repository

import com.cprietop.portaldex.data.cache.CharacterSearchCache
import com.cprietop.portaldex.data.mapper.toDomain
import com.cprietop.portaldex.data.remote.RickAndMortyApi
import com.cprietop.portaldex.domain.model.Character
import com.cprietop.portaldex.domain.repository.CharacterRepository
import com.cprietop.portaldex.domain.repository.CharacterRepositoryException
import com.cprietop.portaldex.domain.repository.CharacterRepositoryException.Reason
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class CharacterRepositoryImpl(
    private val api: RickAndMortyApi,
    private val cache: CharacterSearchCache,
    private val dispatcher: CoroutineDispatcher,
) : CharacterRepository {
    override suspend fun searchCharactersByName(query: String): List<Character> = withContext(dispatcher) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) return@withContext emptyList()
        cache.get(trimmedQuery)?.let { return@withContext it }

        val characters = request {
            try {
                api.searchCharactersByName(trimmedQuery).results.map { it.toDomain() }
            } catch (exception: HttpException) {
                // This API uses 404 for searches with no matches.
                if (exception.code() == 404) emptyList() else throw exception
            }
        }
        currentCoroutineContext().ensureActive()
        cache.put(trimmedQuery, characters)
        characters
    }

    override suspend fun getCharacter(id: Int): Character = withContext(dispatcher) {
        require(id > 0) { "Character ID must be positive" }
        request { api.getCharacter(id).toDomain() }
    }

    private suspend fun <T> request(block: suspend () -> T): T = try {
        block()
    } catch (exception: IOException) {
        throw CharacterRepositoryException(Reason.NETWORK, exception)
    } catch (exception: HttpException) {
        val reason = if (exception.code() == 404) Reason.NOT_FOUND else Reason.UNKNOWN
        throw CharacterRepositoryException(reason, exception)
    } catch (exception: SerializationException) {
        throw CharacterRepositoryException(Reason.UNKNOWN, exception)
    }
}
