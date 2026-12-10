package com.cprietop.portaldex.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.cprietop.portaldex.domain.usecase.SearchCharactersUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val searchCharacters: SearchCharactersUseCase,
    private val debounceMillis: Long = 300L,
) : ViewModel() {
    init {
        require(debounceMillis >= 0) { "Debounce must not be negative" }
    }

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var requestId = 0L

    fun onQueryChanged(query: String) {
        if (query == _uiState.value.query) return
        search(query)
    }

    fun retry() = search(_uiState.value.query)

    private fun search(query: String) {
        searchJob?.cancel()
        val currentRequest = ++requestId
        _uiState.value = SearchUiState(query = query, isLoading = query.isNotBlank())
        if (query.isBlank()) return

        searchJob = viewModelScope.launch {
            delay(debounceMillis)
            try {
                val characters = searchCharacters(query)
                ensureActive()
                if (currentRequest == requestId) {
                    _uiState.value = SearchUiState(
                        query = query,
                        characters = characters,
                        hasSearched = true,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                ensureActive()
                if (currentRequest == requestId) {
                    _uiState.value = SearchUiState(query = query, hasSearched = true, hasError = true)
                }
            }
        }
    }

    companion object {
        fun factory(searchCharacters: SearchCharactersUseCase): ViewModelProvider.Factory =
            viewModelFactory { initializer { SearchViewModel(searchCharacters) } }
    }
}
