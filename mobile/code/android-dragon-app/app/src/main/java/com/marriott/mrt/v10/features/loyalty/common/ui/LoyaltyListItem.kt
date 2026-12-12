package com.marriott.mrt.v10.features.loyalty.common.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.extension.clickableIfNotNull
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles

/**
 * List item for loyalty to use across multiple screens
 * This is an enhancement upon the MListLink item that will
 * support more customization for the ui. Placements within the
 * list item that vary across screens will allow for composables
 * to be passed in for enhanced support and usages
 *
 * See previews for potential usages across the different loyalty screens
 *
 * @param header Supports adding a header above the title, See Gift Card Transaction History UI
 * @param title The main text that is aligned with the starting icon in the list item. See Profile Hub List Items
 * @param titleStyle Style for the main text view
 * @param subtitle A composable function to allow support for more than just text, See Qualified Rates Page manage CTA. For a simple
 * text subtitle it can be inlined, but for more complex subtitles creating a separate composable function is recommended
 * @param startIcon A Composable function for the main icon that is will precede the title if passed. Will be aligned vertically with the title.
 * Most usages just Require an Icon(), but some places like preferences will require things like a radio button
 * @param endIcon A composable function that to allow support for more than a simple Icon. See Gift Card Lock Card. For simple
 * end icons you can inline, but for complex it's suggested to create a separate composable function to call
 * @param isDividerVisible Boolean for whether to show a divider
 * @param onClick Action for when item is click if applicable
 */
@Composable
fun LoyaltyListItem(
    modifier: Modifier = Modifier,
    header: String?,
    title: String,
    titleStyle: TextStyle = textStyles.textSubTitleMedium,
    subtitle: @Composable (() -> Unit)?,
    startIcon: @Composable (() -> Unit)?,
    endIcon: @Composable (() -> Unit)?,
    isDividerVisible: Boolean,
    onClick: (() -> Unit)?
) {
    Column(
        modifier = modifier.clickableIfNotNull(onClick)
    ) {
        Row(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth()
        ) {
            startIcon?.let {
                it()
                Spacer(modifier = Modifier.width(generalDimens.space_large))
            }

            LoyaltyListItemTextOptions(
                header = header,
                title = title,
                titleStyle = titleStyle,
                subtitle = subtitle
            )

            endIcon?.let {
                Spacer(modifier = Modifier.weight(1f))
                it()
            }
        }

        if (isDividerVisible) {
            Spacer(modifier = Modifier.height(generalDimens.space_large))
            Divider(isHorizontal = true)
        }
    }
}

/**
 * The LoyaltyListItemTextOptions is the core of the info being displayed in the list item
 * This ensures that all the text starting points are aligned properly
 */
@Composable
private fun LoyaltyListItemTextOptions(
    header: String?,
    title: String,
    titleStyle: TextStyle,
    subtitle: @Composable (() -> Unit)?
) {
    Column {
        header?.let {
            Text(
                text = it,
                style = textStyles.textOverLine
            )
            Spacer(modifier = Modifier.height(generalDimens.space_small))
        }

        Text(
            text = title,
            style = titleStyle
        )

        subtitle?.let {
            Spacer(modifier = Modifier.height(generalDimens.space_small))
            it()
        }
    }
}

@Preview
@Composable
private fun ProfileListItemPreview() {
    BonvoyTheme {
        LoyaltyListItem(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(color = colors.contentBackground),
            header = null,
            title = "Personal Information",
            subtitle = null,
            startIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_profile_small_10),
                    contentDescription = null
                )
            },
            endIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    modifier = Modifier.size(generalDimens.space_demi_xlarge),
                    contentDescription = null
                )
            },
            isDividerVisible = true,
            onClick = {}
        )
    }
}

@Preview
@Composable
private fun GiftCardFAQListItemPreview() {
    BonvoyTheme {
        LoyaltyListItem(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(color = colors.contentBackground),
            header = null,
            title = "How do I redeem my Marriott GiftCard?",
            titleStyle = textStyles.textSubTitleSmall,
            subtitle = null,
            startIcon = null,
            endIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null
                )
            },
            isDividerVisible = true,
            onClick = {}
        )
    }
}

@Preview
@Composable
private fun GiftCardTransactionHistoryListItemPreview() {
    BonvoyTheme {
        LoyaltyListItem(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(color = colors.contentBackground),
            header = "MARCH 31, 2026",
            title = "Vendor Name/ID Placeholder",
            subtitle = {
                Text(
                    text = "+ $300.00 USD",
                    style = textStyles.textBodySmall
                )
            },
            startIcon = null,
            endIcon = null,
            isDividerVisible = true,
            onClick = {}
        )
    }
}

@Preview
@Composable
private fun QualifiedRateValidationListItemPreview() {
    BonvoyTheme {
        LoyaltyListItem(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(color = colors.contentBackground),
            header = null,
            title = "Explore More Rate",
            subtitle = {
                QualifiedRateValidationSubtitlePreview()
            },
            startIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_qrv_badge_10),
                    contentDescription = null
                )
            },
            endIcon = null,
            isDividerVisible = true,
            onClick = {}
        )
    }
}

/**
 * NOTE: For use in preview/demo purposes here only to show complex subtitles should require their own composable fun
 */
@Composable
private fun QualifiedRateValidationSubtitlePreview() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Text(
            text = "Manage",
            style = textStyles.textButtonSmall
        )
        Spacer(modifier = Modifier.size(generalDimens.space_small))
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward_10),
            contentDescription = null,
            modifier = Modifier.size(generalDimens.space_large),
            tint = colors.iconDefault
        )
    }
}

@Preview
@Composable
private fun AccountActivityListItemPreview() {
    BonvoyTheme {
        LoyaltyListItem(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(color = colors.contentBackground),
            header = "DECEMBER 02,2025",
            title = "Q4 2025 GLOBAL PROMOTION",
            subtitle = {
                Text(
                    text = "2,025 Points Earned"
                )
            },
            startIcon = null,
            endIcon = {
                AccountActivityListItemEndIconPreview()
            },
            isDividerVisible = true,
            onClick = {}
        )
    }
}

/**
 * Use to demo more complex end icon should be separated out
 */
@Composable
private fun AccountActivityListItemEndIconPreview() {
    Column(
        modifier = Modifier
            .wrapContentSize()
    ) {
        Row(
            modifier = Modifier.wrapContentSize()
        ) {
            Text(
                text = "Bonus",
                style = textStyles.textBodySmallAlt
            )

            Spacer(modifier = Modifier.width(generalDimens.space_medium))

            Icon(
                modifier = Modifier.size(generalDimens.space_large),
                painter = painterResource(R.drawable.ic_star_10),
                contentDescription = null,
                tint = colors.iconAlt
            )
        }

        Spacer(modifier = Modifier.height(generalDimens.space_medium))

        Icon(
            modifier = Modifier.align(Alignment.End),
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = colors.iconDefault
        )
    }
}
