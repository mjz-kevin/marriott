package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model.SettingsTermsAndConditionsViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model.SettingsTermsAndConditionsViewState

@Composable
fun SettingsTermsAndConditionsView(viewModel: SettingsTermsAndConditionsViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    SettingsTermsAndConditionsViewContent(
            state,
            onUpClicked = { viewModel.onBackClicked() },
            onSeeAllTermsConditionsClicked = { viewModel.onClickAllBonvoyTermsAndConditions() },
            onSeeOtherTermsConditionsClicked = { viewModel.onClickTermsAndConditions() },
            onGotItClicked = { viewModel.onGotItThanksClicked() })
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsTermsAndConditionsViewContent(
        state: SettingsTermsAndConditionsViewState, onUpClicked: () -> Unit,
        onSeeAllTermsConditionsClicked: () -> Unit,
        onSeeOtherTermsConditionsClicked: () -> Unit,
        onGotItClicked: () -> Unit
) {
    ConstraintLayout(
            Modifier
                    .fillMaxSize()
                    .background(colors.contentBackground)
                    .semantics { testTagsAsResourceId = true }
    ) {
        val (termsRef, ctaRef) = createRefs()
        Box(Modifier.constrainAs(termsRef) {
            start.linkTo(parent.start)
            top.linkTo(parent.top)
            bottom.linkTo(ctaRef.top, margin = 16.dp)
            height = Dimension.fillToConstraints
        }) {
            CollapsibleHeaderLayout(
                    title = stringResource(R.string.ABOUT_MENU_TERMS_TITLE),
                    leftIcon = R.drawable.ic_close_10,
                    onLeftIconClicked = onUpClicked
            ) {
                LazyColumn(
                        modifier = Modifier
                                .fillMaxSize()
                                .background(colors.contentBackground)
                                .padding(
                                        start = generalDimens.space_xlarge,
                                        end = generalDimens.space_xlarge,
                                ).testTag("pageScroll")
                ) {
                    item {
                        Text(
                                modifier = Modifier.padding(bottom = generalDimens.space_large)
                                        .testTag("para1Text"),
                                text = stringResource(id = R.string.ABOUT_TERMS_TEXT_PARAGRAPH_1),
                                type = Text.Type.BODY,
                                textSize = Text.Size.SMALL,
                                overflow = TextOverflow.Ellipsis
                        )
                    }
                    items(state.bulletList) { bullet ->
                        Row(modifier = Modifier.padding(top = generalDimens.space_medium)) {
                            Icon(
                                    modifier = Modifier.padding(top = 6.dp),
                                    painter = painterResource(
                                            id = R.drawable.ic_password_criteria_match_default_10
                                    ), contentDescription = "",
                                    tint = colors.iconDefault
                            )
                            Text(
                                    modifier = Modifier.padding(start = generalDimens.space_medium),
                                    text = bullet.bulletText, type = Text.Type.BODY,
                                    textSize = Text.Size.SMALL
                            )
                        }
                    }
                    item {
                        TextButton(
                                modifier = Modifier.padding(top = generalDimens.space_xlarge)
                                        .testTag("marriottTermsAndConditions"),
                                label = stringResource(id = R.string.ABOUT_TERMS_LINK_1),
                                rightIcon = R.drawable.ic_forward_arrow_10,
                                action = onSeeAllTermsConditionsClicked)
                        TextButton(
                                modifier = Modifier.padding(top = generalDimens.space_large)
                                        .testTag("otherTermsAndConditions"),
                                label = stringResource(id = R.string.ABOUT_TERMS_LINK_2),
                                rightIcon = R.drawable.ic_forward_arrow_10,
                                action = onSeeOtherTermsConditionsClicked)
                    }
                }
            }
        }
        PrimaryButton(
                modifier = Modifier.constrainAs(ctaRef) {
                    start.linkTo(parent.start, margin = 32.dp)
                    end.linkTo(parent.end, margin = 32.dp)
                    top.linkTo(termsRef.bottom, margin = 16.dp)
                    bottom.linkTo(parent.bottom, margin = 24.dp)
                    width = Dimension.fillToConstraints
                }
                        .testTag("gotItThanksButton"),
                label = stringResource(id = R.string.TERMS_AND_CONDITIONS_DISMISS_BUTTON_TITLE),
                onClick = onGotItClicked
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SettingsTermsAndConditionsViewPreview() {
    BonvoyTheme {
        SettingsTermsAndConditionsViewContent(
                SettingsTermsAndConditionsViewState(
                        bulletList = listOf(
                                SettingsTermsAndConditionsBulletItem(
                                        stringResource(
                                                id = R.string.ABOUT_TERMS_TEXT_BULLET_1
                                        )
                                ),
                                SettingsTermsAndConditionsBulletItem(
                                        stringResource(
                                                id = R.string.ABOUT_TERMS_TEXT_BULLET_2
                                        )
                                ),
                                SettingsTermsAndConditionsBulletItem(
                                        stringResource(
                                                id = R.string.ABOUT_TERMS_TEXT_BULLET_3
                                        )
                                ),
                                SettingsTermsAndConditionsBulletItem(
                                        stringResource(
                                                id = R.string.ABOUT_TERMS_TEXT_BULLET_4
                                        )
                                )
                        )
                ), {}, {}, {}, {})
    }
}