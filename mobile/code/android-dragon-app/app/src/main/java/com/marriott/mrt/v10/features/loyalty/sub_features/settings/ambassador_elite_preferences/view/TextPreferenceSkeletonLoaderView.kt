package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun TextPreferenceSkeletonLoaderView(
        @StringRes title: Int,
        modifier: Modifier = Modifier,
        withDivider: Boolean = true
) {
    TextPreferenceSkeletonLoaderView(stringResource(title), modifier, withDivider)
}

@Composable
fun TextPreferenceSkeletonLoaderView(
        title: String,
        modifier: Modifier = Modifier,
        withDivider: Boolean = true
) {
    Column(modifier.padding(bottom = BonvoyTheme.generalDimens.space_demi_xlarge)) {
        Text(
                title,
                Text.Type.LABEL,
                Text.Size.X_SMALL
        )
        SkeletonLoaderText(
                size = SkeletonSize.LARGE, length = SkeletonLength.HALF,
                modifier = Modifier.padding(top = 6.dp)
        )
        if (withDivider) {
            Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_large))
        }
    }
}

@Preview
@Composable
private fun TextPreferenceSkeletonLoaderViewPreview() {
    TextPreferenceSkeletonLoaderView("Some Preference")
}