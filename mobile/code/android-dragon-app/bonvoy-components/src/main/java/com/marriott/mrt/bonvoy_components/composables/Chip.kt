package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun ChipAction(
        text: String,
        @DrawableRes icon: Int? = null,
        onClick: () -> Unit
) {
    Row(Modifier
                .background(
                        BonvoyTheme.colors.actionTertiary,
                        RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
                )
                .clickable(
                        remember { MutableInteractionSource() },
                        indication = ripple()
                ) {
                    onClick()
                }
                .padding(12.dp)
                .padding(end = 4.dp)
    ) {
        icon?.let {
            Icon(
                    painterResource(it),
                    null,
                    Modifier
                            .padding(end = BonvoyTheme.generalDimens.space_medium)
                            .size(16.dp),
                    tint = BonvoyTheme.colors.iconDefault
            )
        }
        Text(text, Text.Type.BUTTON, Text.Size.SMALL)
    }
}


@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun ChipActionPreviewDark() {
    ChipActionPreviewLight()
}

@Preview
@Composable
internal fun ChipActionPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            ChipActionPreview()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChipActionPreview() {
    FlowRow(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
    ) {
        ChipAction(
                text = "Action Chip 1",
                R.drawable.ic_alert
        ) {
            Log.d("ChipAction", "Chip Action clicked")
        }
        ChipAction(
                text = "Action Chip 2",
                R.drawable.ic_alert
        ) {
            Log.d("ChipAction", "Chip Action clicked")
        }
        ChipAction(
                text = "Action Chip 3"
        ) {
            Log.d("ChipAction", "Chip Action clicked")
        }
        ChipAction(
                text = "Action Chip 4"
        ) {
            Log.d("ChipAction", "Chip Action clicked")
        }
    }
}
