package com.cprietop.portaldex.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.cprietop.portaldex.R
import com.cprietop.portaldex.domain.model.Character
import com.cprietop.portaldex.presentation.theme.Dimens
import com.cprietop.portaldex.presentation.theme.PortalDexTheme
import com.cprietop.portaldex.presentation.theme.Green

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onRetry: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.screenPadding),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Green,
        )

        Text(
            text = stringResource(R.string.search_characters_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = Dimens.itemSpacing).semantics { heading() },
        )

        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.character_name_label)) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChanged("") }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_clear),
                            contentDescription = stringResource(R.string.clear_search),
                        )
                    }
                }
            },
            singleLine = true,
        )

        when {
            state.isLoading -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.search_loading))
            }
            state.hasError -> {
                Text(stringResource(R.string.search_error))
                TextButton(onClick = onRetry) {
                    Text(stringResource(R.string.retry))
                }
            }
            state.hasSearched && state.characters.isEmpty() -> {
                Text(stringResource(R.string.search_no_results))
            }
            state.characters.isNotEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
                ) {
                    items(state.characters, key = { it.id }) { character ->
                        CharacterListItem(
                            character = character,
                            onClick = { onCharacterClick(character.id) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Búsqueda con resultados", showBackground = true, locale = "es")
@Composable
private fun SearchScreenWithResultsPreview() {
    val rick = Character(
        id = 1,
        name = "Rick Sánchez",
        status = "Alive",
        species = "Human",
        gender = "Male",
        origin = "Earth",
        location = "Citadel of Ricks",
        imageUrl = "",
    )
    PortalDexTheme {
        SearchScreen(
            state = SearchUiState(
                query = "Rick",
                characters = listOf(rick, rick.copy(id = 3, name = "Rick Pepinillo")),
                hasSearched = true,
            ),
            onQueryChanged = {},
            onRetry = {},
            onCharacterClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    PortalDexTheme {
        SearchScreen(
            state = SearchUiState(),
            onQueryChanged = {},
            onRetry = {},
            onCharacterClick = {},
        )
    }
}
