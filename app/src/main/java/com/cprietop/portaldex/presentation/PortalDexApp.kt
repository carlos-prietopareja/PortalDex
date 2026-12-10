package com.cprietop.portaldex.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cprietop.portaldex.domain.usecase.SearchCharactersUseCase
import com.cprietop.portaldex.domain.usecase.GetCharacterDetailsUseCase
import com.cprietop.portaldex.presentation.navigation.PortalDexNavHost
import com.cprietop.portaldex.presentation.theme.PortalDexTheme

@Composable
fun PortalDexApp(
    searchCharacters: SearchCharactersUseCase,
    getCharacterDetails: GetCharacterDetailsUseCase,
) {
    PortalDexTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
            PortalDexNavHost(
                searchCharacters = searchCharacters,
                getCharacterDetails = getCharacterDetails,
                modifier = Modifier.padding(padding),
            )
        }
    }
}
