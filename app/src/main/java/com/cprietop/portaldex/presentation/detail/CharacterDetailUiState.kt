package com.cprietop.portaldex.presentation.detail

import com.cprietop.portaldex.domain.model.Character

data class CharacterDetailUiState(
    val character: Character? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
)
