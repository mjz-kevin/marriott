package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import com.marriott.mrt.v10.model.property.getParkingFee
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Used on Review Reservation to encapsulate the logic and display any information about
 * Additional Charges associated with the booking.
 *
 * If the property has a pet fee and the user is booking a pet-friendly room,
 * will also include more information about the pet policy.
 */
class ReviewReservationAdditionalChargesItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationAdditionalChargesState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationAdditionalChargesContent(
            viewState = viewState,
            processIntent = processIntent,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                cartsRepository.cartFlow.distinctUntilChangedBy { it?.additionalContent },
                bookingRepository.booking().distinctUntilChangedBy {
                    it.search.area.property.hashCode().toString() +
                        it.reservation.isBookingWithPets().hashCode().toString()
                }
            ) { cartModel, booking ->
                Pair(cartModel, booking)
            }.collectLatest {
                val cart = it.first ?: return@collectLatest
                updateAdditionalCharges(cart, it.second)
                updatePetPolicy(it.second)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationAdditionalChargesState()

    /**
     * Update the view with the Additional Charges information.
     */
    private suspend fun updateAdditionalCharges(
        cart: CartModel,
        booking: BookingModel,
    ) {
        val transportationInfo = propertyRepository.getTransportation(
            booking.search.area.property?.propertyCode.orEmpty()
        )
            .observeProperty()
            .filterTerminalValues()
            .first()
            .value()

        var additionalChargeText: String =
            transportationInfo?.transportationList?.getParkingFee().orEmpty()

        if (cart.additionalContent.isNotEmpty() && additionalChargeText.isNotEmpty()) {
            additionalChargeText += "\n"
        }
        additionalChargeText += cart.additionalContent.joinToString("\n")

        updateState { copy(additionalChargesText = additionalChargeText) }
    }

    /**
     * Used to collect changes made to the booking model in regards to property info or booking with pets
     * and update state accordingly
     */
    private suspend fun updatePetPolicy(booking: BookingModel) {
        booking.search.area.property?.propertyCode?.let { propertyCode ->
            val showPetPolicy = if (booking.reservation.isBookingWithPets()) {
                propertyRepository.getPolicyInformation(propertyCode).observeProperty()
                    .filterTerminalValues().first()
                    .value()?.petsAllowed.getOrFalse()
            } else {
                false
            }

            updateState { copy(showPetPolicy = showPetPolicy) }
            if (showPetPolicy) {
                logInfo("updatePetPolicy", "Pet Policy Updated", booking)
            }
        }
    }
}

@Composable
internal fun ReviewReservationAdditionalChargesContent(
    viewState: ReviewReservationAdditionalChargesState,
    processIntent: ReviewReservationIntentLambda,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        if (!viewState.additionalChargesText.isNullOrEmpty()) {
            ListLink(
                header1 = stringResource(R.string.ADDITIONAL_CHARGES_LABEL),
                body = viewState.additionalChargesText,
                autosizeText = false,
                innerPadding = PaddingValues(top = 6.dp),
                horizontalDivider = false,
            )
        }

        if (viewState.showPetPolicy == true) {
            Text(
                text = stringResource(R.string.PETS_POLICY),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(top = generalDimens.space_medium)
                    .semantics { role = Role.Button }
                    .clickable {
                        processIntent(ReviewReservationIntent.OnPetPolicyClicked)
                    },
                inlineEndIcon = {
                    Image(
                        painter = painterResource(R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.iconDefault),
                    )
                },
            )
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

data class ReviewReservationAdditionalChargesState(
    val additionalChargesText: String? = null,
    val showPetPolicy: Boolean? = null
)

@MrtPreview
@Composable
private fun ReviewReservationAdditionalChargesContentPreview() {
    BonvoyTheme {
        ReviewReservationAdditionalChargesContent(
            viewState = ReviewReservationAdditionalChargesState(
                additionalChargesText = "test",
                showPetPolicy = true,
            ),
            processIntent = {},
        )
    }
}
