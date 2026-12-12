package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.AmbassadorConciergeAgentSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.MyAccountAmbassadorSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view.AmbassadorConciergeEmptyHubTileItemView
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSupportInfo

@Composable
fun AmbassadorSupportTileView(
        info: AmbassadorSupportInfo,
        makeSupportRequest: (isAmbassadorSupport: Boolean, emailOrNumber: String) -> Unit
) {
    Column(
            Modifier
                    .background(colors.contentBackground)
                    .padding(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge,
                            vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                    )
    ) {
        Text(R.string.AMBASSADOR_CONCIERGE_HEADER, Text.Type.SUB_TITLE, Text.Size.LARGE)
        Spacer(Modifier.height(BonvoyTheme.generalDimens.space_demi_xlarge))
        AmbassadorSupportView(info, makeSupportRequest)
    }
}

@Composable
fun AmbassadorSupportView(
        info: AmbassadorSupportInfo,
        makeSupportRequest: (isAmbassadorSupport: Boolean, emailOrNumber: String) -> Unit
) {
    Column {
        info.personalSupportItem?.let {
            AmbassadorSupportItemView(it, makeSupportRequest)
        } ?: run {
            AmbassadorConciergeEmptyHubTileItemView()
        }
        info.anytimeSupportItem?.let {
            Spacer(Modifier.height(BonvoyTheme.generalDimens.space_large))
            AmbassadorSupportItemView(it, makeSupportRequest)
        }
        info.legacySupportItems?.let {
            it.forEachIndexed { index, item ->
                ListLink(
                        header1 = stringResource(item.titleResourceId),
                        body = "${item.emailOrNumber}${item.tollFreeMsg ?: ""}",
                        endImage = {
                            Image(painterResource(item.endIcon), null)
                        },
                        horizontalDivider = index != it.lastIndex
                )
            }
        }
    }
}

@Composable
fun AmbassadorSupportItemView(
        item: AmbassadorConciergeAgentSupportHubItem,
        makeSupportRequest: (isAmbassadorSupport: Boolean, emailOrNumber: String) -> Unit
) {
    var detailsVisible by remember { mutableStateOf(item.showDetailsByDefault) }
    Card(type = Card.Type.TYPE_2, onClick = { detailsVisible = !detailsVisible }) {
        Row(Modifier.padding(BonvoyTheme.generalDimens.space_large)) {
            Column(Modifier.weight(1f)) {
                Text(
                        text = item.title,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.testTag("ambSupportTitle")
                )
                item.subtitle1?.let {
                    Text(
                            text = it,
                            type = Text.Type.LABEL,
                            textSize = Text.Size.X_SMALL,
                            modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_small)
                                    .testTag("ambSupportSubTitle")
                    )
                }
                if (!detailsVisible && item.subtitle2 != null) {
                    Text(
                            text = item.subtitle2,
                            type = Text.Type.BODY,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            Image(
                    modifier = Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_medium)
                            .size(24.dp)
                            .clickable {
                                detailsVisible = !detailsVisible
                            },
                    painter = painterResource(
                            if (detailsVisible) R.drawable.ic_dropdown_down_10 else R.drawable.ic_dropdown_up_10
                    ),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.iconDefault)
            )
        }
        if (detailsVisible) {
            Divider()
            ListLink(
                    header1 = item.numberForAgentName,
                    type = ListLink.Type.SMALL,
                    startImage = {
                        Icon(
                                painter = painterResource(id = R.drawable.ic_call_small_10),
                                contentDescription = "",
                                tint = colors.iconDefault
                        )
                    },
                    endImage = {
                        Icon(
                                painter = painterResource(
                                        id = R.drawable.ic_arrow_right_10
                                ), contentDescription = "",
                                tint = colors.iconDefault
                        )
                    },
                    innerPadding = PaddingValues(BonvoyTheme.generalDimens.space_large)
            ) {
                makeSupportRequest(false, item.numberToCallAgent)
            }
            Divider()
            ListLink(
                    header1 = item.emailForAgentName,
                    type = ListLink.Type.SMALL,
                    startImage = {
                        Icon(
                                painter = painterResource(id = R.drawable.ic_mail_small_10),
                                contentDescription = "",
                                tint = colors.iconDefault
                        )
                    },
                    endImage = {
                        Icon(
                                painter = painterResource(
                                        id = R.drawable.ic_arrow_right_10
                                ), contentDescription = "",
                                tint = colors.iconDefault
                        )
                    },
                    innerPadding = PaddingValues(BonvoyTheme.generalDimens.space_large)
            ) {
                makeSupportRequest(false, item.emailToAgent)
            }
        }
    }
}

@Preview
@Composable
private fun AmbassadorSupportTileViewPreview_noPersonalConcierge() {
    BonvoyTheme {
        AmbassadorSupportTileView(AmbassadorSupportInfo(
                AmbassadorConciergeAgentSupportHubItem(
                        "Anytime Ambassador Team",
                        "Available 24/7",
                        null,
                        "Call Toll-Free",
                        "Email Us",
                        "",
                        "",
                        true
                ),
                null
        )) {_, _ ->}
    }
}

@Preview
@Composable
private fun AmbassadorSupportTileViewPreview_withPersonalConcierge() {
    BonvoyTheme {
        AmbassadorSupportTileView(AmbassadorSupportInfo(
                AmbassadorConciergeAgentSupportHubItem(
                        "Anytime Ambassador Team",
                        "Available 24/7",
                        null,
                        "Call Toll-Free",
                        "Email Us",
                        "",
                        "",
                        true
                ),
                AmbassadorConciergeAgentSupportHubItem(
                        "Tom Lewiston",
                        "Personal Ambassador",
                        "available 6AM - 10PM",
                        "Call Toll-Free",
                        "Email Us",
                        "",
                        "",
                        true
                )
        )) {_, _ ->}
    }
}

@Preview
@Composable
private fun AmbassadorSupportTileViewPreview_legacy() {
    BonvoyTheme {
        AmbassadorSupportTileView(AmbassadorSupportInfo(
                null,
                null,
                listOf(
                        MyAccountAmbassadorSupportHubItem(
                                titleResourceId = R.string.CALL_AMBASSADOR_SERVICE,
                                emailOrNumber = "+1 888 123 4567",
                                endIcon = R.drawable.ic_call_10,
                                tollFreeMsg = stringResource(R.string.TOLL_FREE)
                        ),
                        MyAccountAmbassadorSupportHubItem(
                                titleResourceId = R.string.EMAIL_AMBASSADOR_SERVICE,
                                emailOrNumber = stringResource(R.string.ambassador_support_email),
                                endIcon = R.drawable.ic_mail_10
                        )
                )
        )
        ) { _, _ -> }
    }
}