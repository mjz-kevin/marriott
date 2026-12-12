package com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model

/**
 * To handle the events related to between CheckOutFragment and CheckOutViewModel.
 */
sealed class CheckoutEvents {
    object NavigateBack : CheckoutEvents()
    object DismissKeyboard : CheckoutEvents()
    data class NavigateToGuestExperience(val tripsId: String) : CheckoutEvents()
    data class ShowErrorEvent(val errorMessage: String?) : CheckoutEvents()
}
