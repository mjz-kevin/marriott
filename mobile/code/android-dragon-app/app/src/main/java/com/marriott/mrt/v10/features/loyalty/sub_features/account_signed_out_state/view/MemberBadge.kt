package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun MemberBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_profile_member_background_10),
            contentDescription = "",
        )
        Image(
            painter = painterResource(id = R.drawable.ic_ico_elitestatus_10),
            contentDescription = "",
            colorFilter = ColorFilter.tint(color = colors.iconBasic),
        )
    }
}

@MrtPreview
@Composable
fun MemberBadgePreview() {
    BonvoyTheme {
        MemberBadge()
    }
}
