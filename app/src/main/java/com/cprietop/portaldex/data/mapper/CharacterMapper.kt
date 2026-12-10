package com.cprietop.portaldex.data.mapper

import com.cprietop.portaldex.data.remote.dto.CharacterDto
import com.cprietop.portaldex.domain.model.Character

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    gender = gender,
    origin = origin.name,
    location = location.name,
    imageUrl = image,
)
