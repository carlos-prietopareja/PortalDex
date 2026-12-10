package com.cprietop.portaldex.presentation.detail

import com.cprietop.portaldex.character
import com.cprietop.portaldex.domain.repository.CharacterRepository
import com.cprietop.portaldex.domain.usecase.GetCharacterDetailsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<CharacterRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `opening details loads the selected character`() = runTest(dispatcher) {
        val expected = character(id = 2, name = "Morty Smith")
        coEvery { repository.getCharacter(2) } returns expected

        val viewModel = CharacterDetailViewModel(2, GetCharacterDetailsUseCase(repository))
        assertTrue(viewModel.uiState.value.isLoading)
        advanceUntilIdle()

        assertEquals(expected, viewModel.uiState.value.character)
        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.hasError)
        coVerify(exactly = 1) { repository.getCharacter(2) }
    }

    @Test
    fun `failed detail request shows an error`() = runTest(dispatcher) {
        coEvery { repository.getCharacter(1) } throws IOException("Offline")
        val viewModel = CharacterDetailViewModel(1, GetCharacterDetailsUseCase(repository))

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.hasError)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.character)
    }

    @Test
    fun `retry loads the character after a failure`() = runTest(dispatcher) {
        coEvery { repository.getCharacter(1) } throws IOException("Offline")
        val viewModel = CharacterDetailViewModel(1, GetCharacterDetailsUseCase(repository))
        advanceUntilIdle()
        coEvery { repository.getCharacter(1) } returns character()

        viewModel.retry()
        advanceUntilIdle()

        assertEquals(character(), viewModel.uiState.value.character)
        assertFalse(viewModel.uiState.value.hasError)
        coVerify(exactly = 2) { repository.getCharacter(1) }
    }
}
