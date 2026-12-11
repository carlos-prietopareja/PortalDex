package com.cprietop.portaldex.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.cprietop.portaldex.domain.usecase.GetCharacterDetailsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterDetailViewModel(
    private val characterId: Int,
    private val getCharacterDetails: GetCharacterDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterDetailUiState())
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadCharacter()
    }

    fun retry() = loadCharacter()

    private fun loadCharacter() {
        loadJob?.cancel()
        _uiState.value = CharacterDetailUiState()
        loadJob = viewModelScope.launch {
            try {
                val character = getCharacterDetails(characterId)
                ensureActive()
                _uiState.value = CharacterDetailUiState(character = character, isLoading = false)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                ensureActive()
                _uiState.value = CharacterDetailUiState(isLoading = false, hasError = true)
            }
        }
    }

    companion object {
        fun factory(
            characterId: Int,
            getCharacterDetails: GetCharacterDetailsUseCase,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { CharacterDetailViewModel(characterId, getCharacterDetails) }
        }
    }
}
