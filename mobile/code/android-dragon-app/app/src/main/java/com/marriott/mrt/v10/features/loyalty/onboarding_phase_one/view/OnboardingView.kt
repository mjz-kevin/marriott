package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.animation.VideoAnimation
import com.marriott.mrt.bonvoy_components.composables.CustomPrimaryButton
import com.marriott.mrt.bonvoy_components.composables.CustomSecondaryButton
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingViewModel

@Composable
fun OnboardingView(viewModel: OnboardingViewModel) {
    OnboardingContent(
        onSignInClicked = viewModel::onSignInClicked,
        onJoinNowClicked = viewModel::onJoinClicked,
        onSkipClicked = viewModel::onContinueAsGuestClicked,
    )
}

@Composable
private fun OnboardingContent(
    onSignInClicked: () -> Unit,
    onJoinNowClicked: () -> Unit,
    onSkipClicked: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        VideoAnimation(
            modifier = Modifier.fillMaxSize(),
            videoUrl = "file:///android_asset/onboarding_phase_one_video.mp4"
        )
        Column(
            modifier = Modifier.systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            Image(
                painterResource(R.drawable.ic_marriott_bonvoy_brand_logo_dark),
                "",
                modifier = Modifier
                    .size(132.74.dp, 55.dp)
                    .testTag("logoImage")
            )
            Box(modifier = Modifier.weight(1f)) { }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium, Alignment.CenterHorizontally),
            ) {
                CustomSecondaryButton(
                    modifier = Modifier
                        .height(52.dp)
                        .weight(1f),
                    label = stringResource(R.string.ONBOARDING_PHASE_ONE_SIGNIN),
                    borderColor = StaticBonvoyColors.base_20,
                    textColor = StaticBonvoyColors.default_text_inverse,
                    onClick = onSignInClicked,
                )
                CustomPrimaryButton(
                    modifier = Modifier
                        .height(52.dp)
                        .weight(1f),
                    label = stringResource(R.string.ONBOARDING_PHASE_ONE_JOIN),
                    backgroundColor = StaticBonvoyColors.action_background_inverse,
                    textColor = StaticBonvoyColors.default_text_light,
                    onClick = onJoinNowClicked,
                )
            }
            Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
            TextButton(
                label = stringResource(R.string.ONBOARDING_PHASE_ONE_CONTINUE_AS_GUEST),
                rightIcon = R.drawable.ic_arrow_forward_10,
                action = onSkipClicked,
                labelColor = StaticBonvoyColors.default_text_inverse,
            )
            Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
        }
    }
}

@Preview(locale = "zh", widthDp = 375, heightDp = 812, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun OnboardingContentPreview() {
    BonvoyTheme {
        Box(modifier = Modifier.background(Color.Gray)) {
            OnboardingContent(
                onSignInClicked = {},
                onJoinNowClicked = {},
                onSkipClicked = {},
            )
        }
    }
}
