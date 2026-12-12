package com.marriott.mrt.v10.features.home.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun HomeSearchBar(
        modifier: Modifier = Modifier,
        showShadow: Boolean = true,
        onClick: () -> Unit
) {
    androidx.compose.material3.Card(
            modifier.applyIf(showShadow, elseBlock = {
                border(1.dp, BonvoyTheme.colors.borderAlternate, RoundedCornerShape(50))
            }) {
                shadow(
                        elevation = BonvoyTheme.generalDimens.shadow_02,
                        ambientColor = BonvoyTheme.colors.shadow02,
                        spotColor = BonvoyTheme.colors.shadow02,
                        shape = CardDefaults.shape
                )
            },
            colors = CardDefaults.cardColors().copy(BonvoyTheme.colors.cardBackground),
            shape = RoundedCornerShape(50)
    ) {
        Row(
                Modifier
                        .fillMaxWidth()
                        .padding(
                                vertical = BonvoyTheme.generalDimens.space_demi_large,
                                horizontal = BonvoyTheme.generalDimens.space_large
                        )
                        .clickable { onClick() },
                verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                    painterResource(R.drawable.ic_search_10), stringResource(R.string.SEARCH_LABEL),
                    Modifier
                            .size(BonvoyTheme.generalDimens.space_demi_xlarge)
                            .padding(end = 2.dp)
                            .testTag("searchIcon"),
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
            )
            Text(
                    R.string.SEARCH_BAR_TEXT, Text.Type.BODY, Text.Size.SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).testTag("searchFieldSignedInState")
            )
        }
    }
}

@Preview
@Composable
private fun HomeSearchBarPreview() {
    BonvoyTheme {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            HomeSearchBar { }
            HomeSearchBar(showShadow = false) { }
        }

    }
}