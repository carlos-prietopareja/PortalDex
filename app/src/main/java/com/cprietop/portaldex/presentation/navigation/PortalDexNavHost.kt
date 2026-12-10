package com.cprietop.portaldex.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cprietop.portaldex.domain.usecase.SearchCharactersUseCase
import com.cprietop.portaldex.presentation.search.SearchScreen
import com.cprietop.portaldex.presentation.search.SearchViewModel
import kotlinx.serialization.Serializable

@Serializable
private data object SearchRoute

@Composable
fun PortalDexNavHost(
    searchCharacters: SearchCharactersUseCase,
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
            )
        }
    }
}