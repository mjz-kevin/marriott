package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import com.marriott.mrt.bonvoy_components.composables.ModalBottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageBottomSheet
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyBottomSheet(
    levelType: String?,
    onDismiss: () -> Unit,
    action: (String) -> Unit,
    modifier: Modifier = Modifier,
    bottomSheetModel: MarketingPageBottomSheet? = null,
    bottomSheetItemId: String = ""
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        modifier = modifier,
        sheetState = state,
        title = bottomSheetModel?.title,
        shape = RoundedCornerShape(
            topStart = generalDimens.border_radius_demi_xlarge,
            topEnd = generalDimens.border_radius_demi_xlarge
        ),
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = generalDimens.space_xlarge)
                .navigationBarsPadding()
        ) {
            bottomSheetModel?.apply {
                items?.forEachIndexed { index, item ->
                    LoyaltyBottomSheetBody(
                        modifier = Modifier.fillMaxWidth(),
                        levelType = levelType,
                        item = item,
                        expanded = item.redeemIdentifier == bottomSheetItemId,
                        action = { destination ->
                            onDismiss()
                            action(destination)
                        }
                    )
                    if (index != items.lastIndex) {
                        HorizontalDivider(
                            thickness = generalDimens.border_width_thin,
                            color = colors.divider
                        )
                    }
                }
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .wrapContentWidth()
                        .padding(bottom = generalDimens.space_large)
                        .clickable(onClick = {
                            onDismiss()
                            action(termsAndCondition?.target.orEmpty())
                        }),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    text = termsAndCondition?.title.orEmpty(),
                    textDecoration = TextDecoration.Underline
                )
            }
        }
    }
}

@SuppressWarnings("MagicNumber")
@MrtPreview
@Composable
fun LoyaltyBottomSheetPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    val tabItems = cncms?.loyaltyPage?.sections?.firstOrNull()?.items
    val marketingPageNavigationItemBlock = tabItems?.filterIsInstance<MarketingPageNavigationItemBlock>()?.firstOrNull()
    val bottomSheet = marketingPageNavigationItemBlock?.page?.bottomSheet

    BonvoyTheme {
        LoyaltyBottomSheet(
            levelType = null,
            bottomSheetModel = bottomSheet,
            bottomSheetItemId = "abc123",
            onDismiss = {},
            action = {}
        )
    }
}
