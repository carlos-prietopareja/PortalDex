package com.cprietop.portaldex.domain.repository

import com.cprietop.portaldex.domain.model.Character

interface CharacterRepository {
    suspend fun searchCharactersByName(query: String): List<Character>

    suspend fun getCharacter(id: Int): Character
}
