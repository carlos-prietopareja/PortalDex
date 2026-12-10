package com.cprietop.portaldex.domain.usecase

import com.cprietop.portaldex.domain.model.Character
import com.cprietop.portaldex.domain.repository.CharacterRepository

class SearchCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(query: String): List<Character> {
        val trimmedQuery = query.trim()
        return if (trimmedQuery.isEmpty()) emptyList() else repository.searchCharactersByName(trimmedQuery)
    }
}
