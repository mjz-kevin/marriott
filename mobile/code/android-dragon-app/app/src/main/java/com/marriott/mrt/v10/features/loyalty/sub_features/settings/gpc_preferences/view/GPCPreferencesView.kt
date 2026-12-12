package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem

@Composable
fun GPCPreferencesView(
        title: String,
        preferences: List<GPCPreferencesItem>,
        subTitle: String? = null,
        skeletonLoadingPreferences: List<GPCPreferencesItem>? = null,
        onUpClicked: () -> Unit,
        onItemClicked: (GPCPreferencesItem) -> Unit
) {
    CollapsibleHeaderLayout(title, onLeftIconClicked = onUpClicked) {
        LazyColumn(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground),
                contentPadding = PaddingValues(
                        horizontal = BonvoyTheme.generalDimens.space_xlarge
                )
        ) {
            item {
                subTitle?.let {
                    Text(
                            it, Text.Type.BODY, Text.Size.SMALL,
                            Modifier
                                    .padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge)
                                    .testTag("subtitleText")
                    )
                }
            }
            itemsIndexed(skeletonLoadingPreferences ?: preferences) { index, item ->
                ListLink(
                        header1 = stringResource(item.labelResId),
                        body = item.bodyText,
                        autosizeText = false,
                        startImage = item.imageId?.let {
                            {
                                Icon(painterResource(it), null)
                            }
                        },
                        showBodySkeletonLoader = skeletonLoadingPreferences != null,
                        horizontalDivider = index < preferences.lastIndex
                ) {
                    onItemClicked(item)
                }
            }
        }
    }
}

@Preview
@Composable
private fun GPCPreferencesViewPreview() {
    GPCPreferencesView(
            title = "Food and Beverage",
            subTitle = "Please indicate your food and beverage preferences.",
            preferences = listOf(
                    GPCPreferencesItem(
                            labelResId = R.string.GPC_FOOD_TITLE
                    ),
                    GPCPreferencesItem(
                            labelResId = R.string.GPC_DIETARY_PREFERENCES_TITLE
                    ),
                    GPCPreferencesItem(
                            labelResId = R.string.GPC_BEVERAGE_TITLE
                    ),
                    GPCPreferencesItem(
                            labelResId = R.string.GPC_ALCO_BEVERAGE_TITLE
                    )
            ),
            onUpClicked = {}
    ) {

    }
}