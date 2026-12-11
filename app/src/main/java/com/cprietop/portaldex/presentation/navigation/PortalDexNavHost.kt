package com.cprietop.portaldex.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.cprietop.portaldex.domain.usecase.GetCharacterDetailsUseCase
import com.cprietop.portaldex.domain.usecase.SearchCharactersUseCase
import com.cprietop.portaldex.presentation.detail.CharacterDetailScreen
import com.cprietop.portaldex.presentation.detail.CharacterDetailViewModel
import com.cprietop.portaldex.presentation.search.SearchScreen
import com.cprietop.portaldex.presentation.search.SearchViewModel
import kotlinx.serialization.Serializable

@Serializable
private data object SearchRoute

@Serializable
private data class CharacterDetailRoute(val characterId: Int)

@Composable
fun PortalDexNavHost(
    searchCharacters: SearchCharactersUseCase,
    getCharacterDetails: GetCharacterDetailsUseCase,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SearchRoute,
        modifier = modifier,
    ) {
        composable<SearchRoute> {
            val searchViewModel: SearchViewModel = viewModel(
                factory = SearchViewModel.factory(searchCharacters),
            )
            val state by searchViewModel.uiState.collectAsStateWithLifecycle()

            SearchScreen(
                state = state,
                onQueryChanged = searchViewModel::onQueryChanged,
                onRetry = searchViewModel::retry,
                onCharacterClick = { id -> navController.navigate(CharacterDetailRoute(id)) },
            )
        }
        composable<CharacterDetailRoute> { entry ->
            val route = entry.toRoute<CharacterDetailRoute>()
            val detailViewModel: CharacterDetailViewModel = viewModel(
                factory = CharacterDetailViewModel.factory(route.characterId, getCharacterDetails),
            )
            val state by detailViewModel.uiState.collectAsStateWithLifecycle()

            CharacterDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onRetry = detailViewModel::retry,
            )
        }
    }
}
