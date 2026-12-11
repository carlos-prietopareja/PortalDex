package com.cprietop.portaldex.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
        verticalArrangement = Arrangement.spacedBy(Dimens.sectionSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                )
            }
            Text(
                text = stringResource(R.string.character_detail_title),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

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
                    modifier = Modifier.widthIn(max = Dimens.detailImageSize)
                        .fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.large),
                )
                Text(
                    text = character.name,
                    modifier = Modifier.fillMaxWidth().semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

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
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(modifier = Modifier.padding(horizontal = Dimens.screenPadding)) {
                        DetailInfoRow(stringResource(R.string.character_species_label), species)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        DetailInfoRow(stringResource(R.string.character_status_label), status)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.screenPadding)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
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
