package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/** Hotel image, name, stay dates, guest count, and room type. */
@Composable
internal fun HotelInfoBlock(state: ReservationConfirmationState) {
    Column {
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        ) {
            HotelInfoThumbnail(
                imageUrl = state.hotelImageUrl.orEmpty(),
                contentDescription = state.hotelName,
                modifier = Modifier
                    .size(
                        width = 103.dp,
                        height = generalDimens.space_xxxlarge + generalDimens.space_small,
                    )
                    .clip(RoundedCornerShape(generalDimens.border_radius_lg))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .align(Alignment.CenterVertically),
            )
            Column(modifier = Modifier.weight(1f).align(Alignment.CenterVertically)) {
                Text(
                    text = state.hotelName.orEmpty(),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 2,
                )
                Text(
                    text = state.bookingDate.orEmpty(),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(vertical = generalDimens.space_small),
                )
                Text(
                    text = state.roomDetails.orEmpty(),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(vertical = generalDimens.space_small),
                )
                Text(
                    text = state.roomType.orEmpty(),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(top = generalDimens.space_small),
                )
            }
        }
        Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
    }
}

@Composable
private fun HotelInfoThumbnail(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(R.drawable.default_image_blank_10),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        DynamicImage(
            url = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            loadingDrawable = R.drawable.ic_gray_loading,
            errorDrawable = R.drawable.default_image_blank_10,
            contentScale = ContentScale.Crop,
        )
    }
}

@MrtPreview
@Composable
internal fun HotelInfoBlockPreview() {
    BonvoyTheme {
        HotelInfoBlock(state = ReservationConfirmationPreviewData.hotelInfoState)
    }
}
