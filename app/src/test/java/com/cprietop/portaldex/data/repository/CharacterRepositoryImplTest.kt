package com.cprietop.portaldex.data.repository

import com.cprietop.portaldex.character
import com.cprietop.portaldex.characterDto
import com.cprietop.portaldex.data.cache.CharacterSearchCache
import com.cprietop.portaldex.data.cache.MonotonicClock
import com.cprietop.portaldex.data.remote.RickAndMortyApi
import com.cprietop.portaldex.data.remote.dto.CharacterSearchResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterRepositoryImplTest {
    private val api = mockk<RickAndMortyApi>()
    private var nowMillis = 0L
    private val cache = CharacterSearchCache(MonotonicClock { nowMillis })

    @Test
    fun `repeated search uses cache instead of calling the api again`() = runTest {
        val repository = CharacterRepositoryImpl(api, cache, StandardTestDispatcher(testScheduler))
        coEvery { api.searchCharactersByName("rick") } returns CharacterSearchResponseDto(listOf(characterDto()))

        repository.searchCharactersByName("rick")
        val result = repository.searchCharactersByName("rick")

        assertEquals(listOf(character()), result)
        coVerify(exactly = 1) { api.searchCharactersByName("rick") }
    }

    @Test
    fun `expired cache fetches and stores fresh results`() = runTest {
        val repository = CharacterRepositoryImpl(api, cache, StandardTestDispatcher(testScheduler))
        coEvery { api.searchCharactersByName("rick") } returns CharacterSearchResponseDto(listOf(characterDto()))
        repository.searchCharactersByName("rick")

        nowMillis = 180_000L
        coEvery { api.searchCharactersByName("rick") } returns CharacterSearchResponseDto(
            listOf(characterDto(3, "Pickle Rick")),
        )
        val result = repository.searchCharactersByName("rick")
        val cachedResult = repository.searchCharactersByName("rick")

        assertEquals(listOf(character(3, "Pickle Rick")), result)
        assertEquals(result, cachedResult)
        coVerify(exactly = 2) { api.searchCharactersByName("rick") }
    }

    @Test
    fun `different queries keep their own cached results`() = runTest {
        val repository = CharacterRepositoryImpl(api, cache, StandardTestDispatcher(testScheduler))
        coEvery { api.searchCharactersByName("rick") } returns CharacterSearchResponseDto(listOf(characterDto()))
        coEvery { api.searchCharactersByName("morty") } returns CharacterSearchResponseDto(
            listOf(characterDto(2, "Morty Smith")),
        )

        repository.searchCharactersByName("rick")
        repository.searchCharactersByName("morty")

        assertEquals(listOf(character()), repository.searchCharactersByName("rick"))
        assertEquals(listOf(character(2, "Morty Smith")), repository.searchCharactersByName("morty"))
        coVerify(exactly = 1) { api.searchCharactersByName("rick") }
        coVerify(exactly = 1) { api.searchCharactersByName("morty") }
    }
}
