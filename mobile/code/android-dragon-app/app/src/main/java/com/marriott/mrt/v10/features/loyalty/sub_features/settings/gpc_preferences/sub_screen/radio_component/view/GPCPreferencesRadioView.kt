package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model.GPCPreferencesRadioItem

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GPCPreferencesRadioView(
        title: String,
        preferences: List<GPCPreferencesRadioItem>,
        subTitle: String? = null,
        isLoading: Boolean = false,
        onUpClicked: () -> Unit,
        onItemClicked: (GPCPreferencesRadioItem) -> Unit,
        onSaveClicked: () -> Unit
) {
    CollapsibleHeaderLayout(title, onLeftIconClicked = onUpClicked) {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground).semantics { testTagsAsResourceId = true }) {
            Column(
                    Modifier
                            .weight(1f)
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            ) {
                subTitle?.let {
                    Text(
                            it, Text.Type.BODY, Text.Size.SMALL,
                            Modifier.padding(
                                    vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                            ).testTag("subtitle")
                    )
                }
                if (preferences.isEmpty()) {
                    (0..2).forEachIndexed { index, item ->
                        SkeletonLoader(
                                Modifier
                                        .padding(top = BonvoyTheme.generalDimens.space_large)
                                        .fillMaxWidth(0.69f)
                                        .height(BonvoyTheme.generalDimens.space_demi_xlarge)
                                        .clip(RoundedCornerShape(100))
                        )
                        if (index < 2) {
                            SkeletonLoader(
                                    Modifier
                                            .padding(top = BonvoyTheme.generalDimens.space_large)
                                            .fillMaxWidth()
                                            .height(BonvoyTheme.generalDimens.border_width_thin)
                            )
                        }
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        itemsIndexed(preferences) { index, item ->
                            Column {
                                RadioButton(
                                        checked = item.buttonSelected, label = item.labelTile,
                                        textStyle = BonvoyTheme.textStyles.textButtonLarge,
                                        modifier = Modifier
                                                .padding(16.dp)
                                                .defaultMinSize(minHeight = 24.dp)
                                                .testTag("radioButton")
                                ) {
                                    onItemClicked(item)
                                }
                                if (index != preferences.lastIndex) {
                                    Divider()
                                }
                            }
                        }
                    }
                }
            }
            Divider()
            PrimaryButton(
                    label = stringResource(R.string.GENERAL_SAVE_BUTTON),
                    isLoading = isLoading,
                    loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
                    modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            ).testTag("saveButton")
            ) {
                onSaveClicked()
            }
        }
    }
}

@Preview
@Composable
private fun GPCPreferencesGridViewPreview() {
    GPCPreferencesRadioView(
            title = "Folio ",
            subTitle = "Select which activities you enjoy.",
            preferences = listOf(
                    GPCPreferencesRadioItem("Cooking"),
                    GPCPreferencesRadioItem("Kids Activities"),
                    GPCPreferencesRadioItem("Shopping")
            ),
            onUpClicked = {},
            onItemClicked = {},
            onSaveClicked = {}
    )
}