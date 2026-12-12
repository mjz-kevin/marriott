package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

typealias ReviewReservationIntentLambda = (ReviewReservationIntent) -> Unit

sealed interface ReviewReservationIntent {
    object OnNavigateBack : ReviewReservationIntent
    object OnBookNowClicked : ReviewReservationIntent
    object OnCancelClicked : ReviewReservationIntent
    object ScrollToIndexComplete : ReviewReservationIntent
    object OnPetPolicyClicked : ReviewReservationIntent
    object OnAppliedAwardsClicked : ReviewReservationIntent
    object OnRateSplitInfoClicked : ReviewReservationIntent
    object OnWhatToExpectClicked : ReviewReservationIntent
    object OnRoomPreferencesClicked : ReviewReservationIntent
    data class OnCoBrandMarketingItemClicked(val destinationUrl: String) : ReviewReservationIntent
    data class OnDispatchEvent(val event: ReviewReservationEvents) : ReviewReservationIntent
}
