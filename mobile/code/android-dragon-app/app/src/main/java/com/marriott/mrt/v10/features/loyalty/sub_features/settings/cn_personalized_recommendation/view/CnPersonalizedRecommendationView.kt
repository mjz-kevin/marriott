package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view_model.CnPersonalizedRecommendationViewModel

@Composable
fun CnPersonalizedRecommendationView(viewModel: CnPersonalizedRecommendationViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    CnPersonalizedRecommendationViewContent(
            isChecked = state.isChecked, onUpClicked = { viewModel.onBackClicked() }, onCheckedChanged = { checked -> viewModel.onCheckedChanged(checked) })
}

@Composable
fun CnPersonalizedRecommendationViewContent(
        isChecked: Boolean, onUpClicked: () -> Unit, onCheckedChanged: (Boolean) -> Unit
) {
    Column(
            Modifier
                    .fillMaxSize()
                    .background(colors.contentBackground)
                    .padding(horizontal = generalDimens.space_xlarge,)
    ) {
        Icon(
                painterResource(id = R.drawable.ic_arrow_back),
                "",
                tint = colors.iconDefault,
                modifier = Modifier
                        .padding(
                                top = BonvoyTheme.generalDimens.space_xxlarge,
                                bottom = BonvoyTheme.generalDimens.space_xlarge
                        ).clickable { onUpClicked() })
        Text(
                text = stringResource(id = R.string.SETTINGS_PERSONALIZED_RECOMMENDATION),
                type = Text.Type.TITLE, textSize = Text.Size.SMALL
        )
        ListSwitch(
                checked = isChecked,
                modifier = Modifier.padding(top = generalDimens.space_large),
                title = stringResource(R.string.SETTINGS_PERSONALIZED_RECOMMENDATION),
                body = stringResource(
                        id = R.string.SETTINGS_PERSONALIZED_RECOMMENDATION_TURN_ON
                ), onCheckedChange = onCheckedChanged
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CnPrivacySummaryViewPreview() {
    BonvoyTheme {
        CnPersonalizedRecommendationViewContent(true, {}, {})
    }
}