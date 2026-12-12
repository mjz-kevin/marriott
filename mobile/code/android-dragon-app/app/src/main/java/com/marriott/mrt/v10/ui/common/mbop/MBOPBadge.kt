package com.marriott.mrt.v10.ui.common.mbop

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.tag.ATagBody
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun MBOPBadge(text: String = stringResource(R.string.MBOP_ACTIVITY)) {
    val contentColor = LocalBonvoyColors.current.attentionText
    val shape = CircleShape
    ATagBody(
        modifier = Modifier
            .height(20.dp)
            .border(
                width = 1.dp,
                color = LocalBonvoyColors.current.defaultBorderColor,
                shape = shape
            ),
        leadingIcon = R.drawable.ic_tag,
        isIconVisible = true,
        boxShape = shape,
        boxColor = LocalBonvoyColors.current.indicatorNewItemBackgroundLight,
        textStyle = LocalBonvoyTextStyles.current.textLabelXSmall.copy(color = contentColor),
        iconTint = contentColor,
        value = text,
        verticalPadding = 0.dp
    )
}

@MrtPreview
@Composable
private fun MBOPBadgePreview() {
    BonvoyTheme {
        MBOPBadge(text = "活动")
    }
}
