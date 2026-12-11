package com.cprietop.portaldex.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val gender: String,
    val origin: CharacterLocationDto,
    val location: CharacterLocationDto,
    val image: String,
)

@Serializable
data class CharacterLocationDto(val name: String)

@Serializable
data class CharacterSearchResponseDto(val results: List<CharacterDto>)
