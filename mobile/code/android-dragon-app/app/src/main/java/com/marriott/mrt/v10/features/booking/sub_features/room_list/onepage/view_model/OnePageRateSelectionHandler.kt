package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateNavEvent
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateCardItem
import kotlinx.coroutines.flow.first

sealed class OnePageRateSelectionResult {
    data class Navigate(val event: RoomListEvents) : OnePageRateSelectionResult()
    data class ShowSnackBarToWebView(
        val url: String,
        @StringRes val messageResId: Int,
    ) : OnePageRateSelectionResult()
}

class OnePageRateSelectionHandler(
    private val bookingRepository: BookingRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val roomRateUtils: RoomRateUtils,
    private val dttBookingUtils: DTTBookingUtils,
) {

    suspend fun handle(
        rateCardItem: OnePageRateCardItem,
        onProgressVisibilityChanged: (Boolean) -> Unit,
    ): OnePageRateSelectionResult {
        val nonRoomProducts = resolveNonRoomProducts(rateCardItem, onProgressVisibilityChanged)
        val navEvent = roomRateUtils.getOnRateSelectedNavEvent(
            isMemberRate = rateCardItem.isMemberRate,
            isPoints = rateCardItem.isPointsRate,
            pointsRate = rateCardItem.totalPointsRate,
            nonRoomProducts = nonRoomProducts,
            qualifiedRateRestriction = rateCardItem.qualifiedRateRestriction,
        )
        return mapRateNavEventToResult(rateCardItem, navEvent)
    }

    private suspend fun resolveNonRoomProducts(
        rateCardItem: OnePageRateCardItem,
        onProgressVisibilityChanged: (Boolean) -> Unit,
    ): List<NonRoomProduct> {
        val bookingModel = bookingRepository.booking().first()
        if (
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS) &&
            dttBookingUtils.isNRPEligible(
                propertyId = bookingModel.propertyCode.orEmpty(),
                numRooms = bookingModel.search.numberOfRooms,
                isModifyFlow = bookingModel.reservation.isExistingReservation(),
                isGroupFlow = bookingModel.search.isGroupEventSearch,
            )
        ) {
            onProgressVisibilityChanged(true)
            val nonRoomProducts = roomRateUtils.getNonRoomProductAddOns(
                productId = rateCardItem.rateId,
                propertyId = bookingModel.propertyCode.orEmpty(),
            )
            onProgressVisibilityChanged(false)
            return nonRoomProducts
        }
        return emptyList()
    }

    private suspend fun mapRateNavEventToResult(
        rateCardItem: OnePageRateCardItem,
        navEvent: RateNavEvent,
    ): OnePageRateSelectionResult = when (navEvent) {
        RateNavEvent.NAVIGATE_TO_MEMBER_RATE ->
            OnePageRateSelectionResult.Navigate(RoomListEvents.NavigateToMemberRate())

        RateNavEvent.NAVIGATE_TO_QRV_MEMBER_RATE ->
            OnePageRateSelectionResult.Navigate(
                RoomListEvents.NavigateToMemberRate(
                    isQrvMemberRate = true,
                    qrvRateType = rateCardItem.qualifiedRateRestriction?.restrictedRateType,
                )
            )

        RateNavEvent.NAVIGATE_TO_QRV_EXPLORE_RATE_VERIFICATION_PAGE ->
            OnePageRateSelectionResult.Navigate(
                RoomListEvents.NavigateToQrvRateVerification(HotelRoomRateRestrictedType.EXPLORE),
            )

        RateNavEvent.NAVIGATE_TO_QRV_CORPORATE_RATE_VERIFICATION_PAGE ->
            OnePageRateSelectionResult.Navigate(
                RoomListEvents.NavigateToQrvRateVerification(HotelRoomRateRestrictedType.CORPORATE),
            )

        RateNavEvent.NAVIGATE_TO_REVIEW_RESERVATION -> {
            saveRate(rateCardItem.rateId)
            bookingRepository.saveToDisk(bookingRepository.booking().first())
            OnePageRateSelectionResult.Navigate(RoomListEvents.NavigateToReviewReservation)
        }

        RateNavEvent.NAVIGATE_TO_CUSTOMIZE_YOUR_STAY -> {
            saveRate(rateCardItem.rateId)
            OnePageRateSelectionResult.Navigate(RoomListEvents.NavigateToCustomizeYourStay)
        }

        RateNavEvent.NAVIGATE_TO_WEB ->
            OnePageRateSelectionResult.ShowSnackBarToWebView(
                url = roomRateUtils.getDeepLinkURL(),
                messageResId = R.string.INSUFFICIENT_POINTS_FOR_REDEMPTION_BOOKING_WINDOW_TITLE_TEXT_SPECIFIC,
            )
    }

    suspend fun saveRateForDetails(rateId: String) {
        saveRate(rateId)
    }

    private suspend fun saveRate(rateId: String) {
        val selectedRoomType = bookingRepository.booking().first().roomRate.selectedRoom
        val selectedRate = selectedRoomType?.roomProducts?.firstOrNull {
            it.productRates.any { rate -> rate.id == rateId }
        }?.let {
            it.copy(productRates = it.productRates.filter { rate -> rate.id == rateId })
        }
        bookingRepository.updateRoomRate { copy(selectedRate = selectedRate) }
    }
}
