package com.cprietop.portaldex.presentation.search

import com.cprietop.portaldex.character
import com.cprietop.portaldex.domain.repository.CharacterRepository
import com.cprietop.portaldex.domain.usecase.SearchCharactersUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<CharacterRepository>()
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = SearchViewModel(SearchCharactersUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search updates the screen state with results`() = runTest(dispatcher) {
        coEvery { repository.searchCharactersByName("rick") } returns listOf(character())

        viewModel.onQueryChanged("rick")
        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals("rick", viewModel.uiState.value.query)
        advanceUntilIdle()

        assertEquals(listOf(character()), viewModel.uiState.value.characters)
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.hasSearched)
        assertFalse(viewModel.uiState.value.hasError)
    }

    @Test
    fun `search without matches returns an empty result without error`() = runTest(dispatcher) {
        coEvery { repository.searchCharactersByName("no-match") } returns emptyList()

        viewModel.onQueryChanged("no-match")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.characters.isEmpty())
        assertTrue(viewModel.uiState.value.hasSearched)
        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.hasError)
    }

    @Test
    fun `failed search sets the error state and stops loading`() = runTest(dispatcher) {
        coEvery { repository.searchCharactersByName("rick") } throws IOException("Offline")

        viewModel.onQueryChanged("rick")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.hasError)
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.characters.isEmpty())
    }

    @Test
    fun `clearing search removes the query and results`() = runTest(dispatcher) {
        coEvery { repository.searchCharactersByName("rick") } returns listOf(character())
        viewModel.onQueryChanged("rick")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.characters.isNotEmpty())

        viewModel.onQueryChanged("")
        advanceUntilIdle()

        assertEquals(SearchUiState(), viewModel.uiState.value)
        coVerify(exactly = 1) { repository.searchCharactersByName(any()) }
    }

    @Test
    fun `clearing search cancels the active request`() = runTest(dispatcher) {
        var cancelled = false
        coEvery { repository.searchCharactersByName("rick") } coAnswers {
            try {
                awaitCancellation()
            } finally {
                cancelled = true
            }
        }
        viewModel.onQueryChanged("rick")
        advanceTimeBy(300)
        runCurrent()

        viewModel.onQueryChanged("")
        advanceUntilIdle()

        assertTrue(cancelled)
        assertEquals(SearchUiState(), viewModel.uiState.value)
        coVerify(exactly = 1) { repository.searchCharactersByName(any()) }
    }

    @Test
    fun `new search cancels the previous request and shows only new results`() = runTest(dispatcher) {
        var firstSearchCancelled = false
        coEvery { repository.searchCharactersByName("rick") } coAnswers {
            try {
                awaitCancellation()
            } finally {
                firstSearchCancelled = true
            }
        }
        coEvery { repository.searchCharactersByName("morty") } returns listOf(character(2, "Morty Smith"))
        viewModel.onQueryChanged("rick")
        advanceTimeBy(300)
        runCurrent()

        viewModel.onQueryChanged("morty")
        runCurrent()

        assertTrue(firstSearchCancelled)
        coVerify(exactly = 0) { repository.searchCharactersByName("morty") }
        assertTrue(viewModel.uiState.value.characters.isEmpty())
        advanceUntilIdle()
        assertEquals("morty", viewModel.uiState.value.query)
        assertEquals(listOf(character(2, "Morty Smith")), viewModel.uiState.value.characters)
    }
}
