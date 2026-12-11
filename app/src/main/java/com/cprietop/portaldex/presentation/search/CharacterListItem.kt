package com.cprietop.portaldex.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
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
fun CharacterListItem(
    character: Character,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val species = stringResource(
        when (character.species) {
            "Human" -> R.string.character_species_human
            "Humanoid" -> R.string.character_species_humanoid
            else -> R.string.character_species_unknown
        },
    )

    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(Dimens.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val imageModifier = Modifier
                .size(Dimens.characterImageSize)
                .clip(MaterialTheme.shapes.small)
            val placeholder = painterResource(R.drawable.ic_character_placeholder)

            AsyncImage(
                model = character.imageUrl,
                contentDescription = null,
                placeholder = placeholder,
                error = placeholder,
                contentScale = ContentScale.Crop,
                modifier = imageModifier,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
            ) {
                Text(character.name, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.character_species, species))
            }
        }
    }
}

@Preview(name = "Personaje", showBackground = true, locale = "es")
@Composable
private fun CharacterListItemPreview() {
    PortalDexTheme {
        CharacterListItem(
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
            onClick = {},
        )
    }
}
