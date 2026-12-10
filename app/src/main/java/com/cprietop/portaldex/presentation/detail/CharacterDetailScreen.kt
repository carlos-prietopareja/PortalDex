package com.cprietop.portaldex.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.cprietop.portaldex.R
import com.cprietop.portaldex.domain.model.Character
import com.cprietop.portaldex.presentation.theme.Dimens
import com.cprietop.portaldex.presentation.theme.PortalDexTheme

@Composable
fun CharacterDetailScreen(
    state: CharacterDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(R.string.character_detail_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        when {
            state.isLoading -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.character_detail_loading))
            }
            state.hasError -> {
                Text(stringResource(R.string.character_detail_error))
                TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
            else -> state.character?.let { character ->
                val placeholder = painterResource(R.drawable.ic_character_placeholder)
                AsyncImage(
                    model = character.imageUrl,
                    contentDescription = null,
                    placeholder = placeholder,
                    error = placeholder,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(Dimens.detailImageSize).clip(MaterialTheme.shapes.small),
                )
                Text(character.name, style = MaterialTheme.typography.titleLarge)

                val species = stringResource(
                    when (character.species) {
                        "Human" -> R.string.character_species_human
                        "Humanoid" -> R.string.character_species_humanoid
                        else -> R.string.character_species_unknown
                    },
                )
                val status = stringResource(
                    when (character.status) {
                        "Alive" -> R.string.character_status_alive
                        "Dead" -> R.string.character_status_dead
                        else -> R.string.character_status_unknown
                    },
                )
                Text(stringResource(R.string.character_species, species))
                Text(stringResource(R.string.character_status, status))
            }
        }
    }
}

@Preview(name = "Detalle de personaje", showBackground = true, locale = "es")
@Composable
private fun CharacterDetailScreenPreview() {
    PortalDexTheme {
        CharacterDetailScreen(
            state = CharacterDetailUiState(
                isLoading = false,
                character = Character(
                    id = 1,
                    name = "Rick Sánchez",
                    status = "Alive",
                    species = "Human",
                    gender = "Male",
                    origin = "Earth",
                    location = "Citadel of Ricks",
                    imageUrl = "",
                ),
            ),
            onBack = {},
            onRetry = {},
        )
    }
}
