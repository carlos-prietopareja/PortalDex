package com.cprietop.portaldex.di

import android.os.SystemClock
import com.cprietop.portaldex.data.cache.CharacterSearchCache
import com.cprietop.portaldex.data.cache.MonotonicClock
import com.cprietop.portaldex.data.remote.RickAndMortyApi
import com.cprietop.portaldex.data.repository.CharacterRepositoryImpl
import com.cprietop.portaldex.domain.repository.CharacterRepository
import com.cprietop.portaldex.domain.usecase.GetCharacterDetailsUseCase
import com.cprietop.portaldex.domain.usecase.SearchCharactersUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private val api: RickAndMortyApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://rickandmortyapi.com/api/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RickAndMortyApi::class.java)
    }

    private val repository: CharacterRepository by lazy {
        CharacterRepositoryImpl(
            api = api,
            cache = CharacterSearchCache(MonotonicClock { SystemClock.elapsedRealtime() }),
            dispatcher = Dispatchers.IO,
        )
    }

    val searchCharacters: SearchCharactersUseCase by lazy { SearchCharactersUseCase(repository) }
    val getCharacterDetails: GetCharacterDetailsUseCase by lazy { GetCharacterDetailsUseCase(repository) }
}
