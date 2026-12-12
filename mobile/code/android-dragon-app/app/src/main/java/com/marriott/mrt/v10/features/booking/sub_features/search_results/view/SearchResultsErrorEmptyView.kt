package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsErrorEmptyActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsErrorEmptyItem

@Composable
fun SearchResultsErrorEmptyView(
    errorItem: SearchResultsErrorEmptyItem,
    onErrorActionSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                    .fillMaxSize()
                    .background(color = BonvoyTheme.colors.baseBackground)
                    .padding(
                            top = 48.dp,
                            start = generalDimens.space_xxlarge,
                            end = generalDimens.space_xxlarge
                    )
    ) {
        errorItem.title?.let {
            Text(
                    text = stringResource(it),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 1,
                    modifier = Modifier
                            .padding(bottom = generalDimens.space_medium)
            )
        }
        Text(
                text = errorItem.message,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                modifier = Modifier
        )
        PrimaryButton(
                modifier = Modifier.padding(top = generalDimens.space_large),
                label = stringResource(errorItem.buttonText),
                type = PrimaryButton.Type.SMALL,
        ) {
            onErrorActionSelect(errorItem.isError)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultsErrorEmptyViewPreview() {
    BonvoyTheme {
        SearchResultsErrorEmptyView(
                errorItem = SearchResultsErrorEmptyItem(
                        isError = true,
                        actions = object : SearchResultsErrorEmptyActions {
                            override fun onActionSelect(isError: Boolean) {}
                        },
                ),
                {}
        )
    }
}