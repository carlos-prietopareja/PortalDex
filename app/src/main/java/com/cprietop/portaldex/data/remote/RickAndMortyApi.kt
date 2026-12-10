package com.cprietop.portaldex.data.remote

import com.cprietop.portaldex.data.remote.dto.CharacterDto
import com.cprietop.portaldex.data.remote.dto.CharacterSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {
    @GET("character/")
    suspend fun searchCharactersByName(@Query("name") query: String): CharacterSearchResponseDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto
}
