package com.cprietop.portaldex.domain.usecase

import com.cprietop.portaldex.domain.model.Character
import com.cprietop.portaldex.domain.repository.CharacterRepository

class GetCharacterDetailsUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(id: Int): Character {
        require(id > 0) { "Character ID must be positive" }
        return repository.getCharacter(id)
    }
}
