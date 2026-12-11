package com.cprietop.portaldex

import com.cprietop.portaldex.data.remote.dto.CharacterDto
import com.cprietop.portaldex.data.remote.dto.CharacterLocationDto
import com.cprietop.portaldex.domain.model.Character

fun character(id: Int = 1, name: String = "Rick Sanchez") = Character(
    id = id,
    name = name,
    status = "Alive",
    species = "Human",
    gender = "Male",
    origin = "Earth",
    location = "Citadel of Ricks",
    imageUrl = "https://rickandmortyapi.com/api/character/avatar/id.jpeg",
)

fun characterDto(id: Int = 1, name: String = "Rick Sanchez") = CharacterDto(
    id = id,
    name = name,
    status = "Alive",
    species = "Human",
    gender = "Male",
    origin = CharacterLocationDto("Earth"),
    location = CharacterLocationDto("Citadel of Ricks"),
    image = "https://rickandmortyapi.com/api/character/avatar/id.jpeg",
)
