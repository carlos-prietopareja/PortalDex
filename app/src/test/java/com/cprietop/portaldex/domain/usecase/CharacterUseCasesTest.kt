package com.cprietop.portaldex.domain.usecase

import com.cprietop.portaldex.character
import com.cprietop.portaldex.domain.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterUseCasesTest {
    private val repository = mockk<CharacterRepository>()

    @Test
    fun `search returns characters from the repository`() = runTest {
        val expected = listOf(character())
        coEvery { repository.searchCharactersByName("Rick") } returns expected
        val useCase = SearchCharactersUseCase(repository)

        val result = useCase("  Rick  ")

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.searchCharactersByName("Rick") }
    }

    @Test
    fun `empty search does not call the repository`() = runTest {
        val useCase = SearchCharactersUseCase(repository)

        val result = useCase(" ")

        assertTrue(result.isEmpty())
        coVerify(exactly = 0) { repository.searchCharactersByName(any()) }
    }

    @Test
    fun `details returns the selected character`() = runTest {
        val expected = character(id = 2, name = "Morty Smith")
        coEvery { repository.getCharacter(2) } returns expected
        val useCase = GetCharacterDetailsUseCase(repository)

        val result = useCase(2)

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.getCharacter(2) }
    }
}
