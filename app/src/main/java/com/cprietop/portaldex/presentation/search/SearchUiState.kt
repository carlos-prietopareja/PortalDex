package com.cprietop.portaldex.presentation.search

import com.cprietop.portaldex.domain.model.Character

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val hasSearched: Boolean = false,
    val error: SearchError? = null,
)

enum class SearchError { NETWORK, UNKNOWN }
