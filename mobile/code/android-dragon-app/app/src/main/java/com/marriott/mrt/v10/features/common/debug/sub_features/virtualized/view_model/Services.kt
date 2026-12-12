package com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddOrderToProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidBrandsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCalendarSearchByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCartByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCommerceCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmCancelOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartToModifyOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateGuestListMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCustomerPaymentMethodsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCustomerPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCancelAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCreateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttGetNUAStatusQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttUpdateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFindMyReservationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetOrderRequestedByQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetRoomUpgradeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLowestAvailableRateByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLowestAvailableRateByLocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLowestAvailableRateByPropertyIdsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferByIdQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidOfferQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdProductExtrasQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdRoomDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdTermsAndConditionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertiesByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAirportQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAttributeQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyBasicInformationListQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFacilitiesAndServicesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFitnessQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyMediaQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyMessagesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyOffersQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyPhotoToursQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyPoliciesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyRestaurantsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertySpaQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertySwimmingQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyTransportationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLocationAutoSuggestionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByLocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchLowestAvailableRateByPropertyIdsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartAddOnsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartNonRoomProductsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartRedemptionRecommendationsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUserRewardsInformationQuery
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import okhttp3.Request

/**
 * List of services that can be virtualized. Broken into lists to help categorize. Just because
 * a service is listed does not mean it has a virtual service defined just that one can be made
 * if not already made.
 */
object Services {

    private val searchServices = setOf(
            AndroidSearchLocationAutoSuggestionsQuery.OPERATION_NAME,
            AndroidPropertyOffersQuery.OPERATION_NAME,
            AndroidOfferQuery.OPERATION_NAME,
            AndroidOfferByIdQuery.OPERATION_NAME,
            AndroidLowestAvailableRateByGeolocationQuery.OPERATION_NAME,
            AndroidLowestAvailableRateByLocationQuery.OPERATION_NAME,
            AndroidLowestAvailableRateByPropertyIdsQuery.OPERATION_NAME,
            AndroidProductsByPropertyQuery.OPERATION_NAME,
            AndroidSearchLowestAvailableRateByLocationQuery.OPERATION_NAME,
            AndroidSearchLowestAvailableRateByPropertyIdsQuery.OPERATION_NAME,
            AndroidSearchLowestAvailableRateByGeolocationQuery.OPERATION_NAME,
            AndroidCalendarSearchByPropertyQuery.OPERATION_NAME
    )

    private val bookingServices = setOf(
            AndroidAddOrderToProfileMutation.OPERATION_NAME,
            AndroidCreateGuestListMutation.OPERATION_NAME,
            AndroidGetOrderRequestedByQuery.OPERATION_NAME,
            AndroidGetRoomUpgradeQuery.OPERATION_NAME,
            AndroidUpdateOrderMutation.OPERATION_NAME,
            AndroidUpdateOrderPaymentMethodMutation.OPERATION_NAME,
    )

    private val bookingDTTServices = setOf(
            AndroidProductByIdProductExtrasQuery.OPERATION_NAME,
            AndroidProductByIdRoomDetailsQuery.OPERATION_NAME,
            AndroidProductByIdTermsAndConditionsQuery.OPERATION_NAME,
            AndroidSearchProductsByPropertyQuery.OPERATION_NAME,
            AndroidCreateCartMutation.OPERATION_NAME,
            AndroidCreateCartToModifyOrderMutation.OPERATION_NAME,
            AndroidCartByIdQuery.OPERATION_NAME,
            AndroidDeleteCartMutation.OPERATION_NAME,
            AndroidCreateOrderMutation.OPERATION_NAME,
            AndroidCommerceCreateGuestListMutation.OPERATION_NAME,
            AndroidUpdateCartAddOnsMutation.OPERATION_NAME,
            AndroidUpdateCartNonRoomProductsMutation.OPERATION_NAME,
            AndroidUpdateOrderLineItemMutation.OPERATION_NAME,
            AndroidUpdateCartRedemptionRecommendationsMutation.OPERATION_NAME,
            AndroidCancelOrderMutation.OPERATION_NAME,
            AndroidConfirmCancelOrderMutation.OPERATION_NAME,
            AndroidCancelOrderLineItemMutation.OPERATION_NAME,
            AndroidConfirmCancelOrderLineItemMutation.OPERATION_NAME
    )

    private val paymentServices = setOf(
            AndroidCustomerPaymentMethodsQuery.OPERATION_NAME,
            AndroidDeleteCustomerPaymentMethodMutation.OPERATION_NAME,
            AndroidUpdateCustomerPaymentMethodMutation.OPERATION_NAME
    )

    private val propertyServices = setOf(
            AndroidBrandsQuery.OPERATION_NAME,
            AndroidPropertiesByGeolocationQuery.OPERATION_NAME,
            AndroidPropertyAirportQuery.OPERATION_NAME,
            AndroidPropertyAttributeQuery.OPERATION_NAME,
            AndroidPropertyBasicInformationQuery.OPERATION_NAME,
            AndroidPropertyBasicInformationListQuery.OPERATION_NAME,
            AndroidPropertyFacilitiesAndServicesQuery.OPERATION_NAME,
            AndroidPropertyFitnessQuery.OPERATION_NAME,
            AndroidPropertyMediaQuery.OPERATION_NAME,
            AndroidPropertyMessagesQuery.OPERATION_NAME,
            AndroidPropertyPhotoToursQuery.OPERATION_NAME,
            AndroidPropertyPoliciesQuery.OPERATION_NAME,
            AndroidPropertyRestaurantsQuery.OPERATION_NAME,
            AndroidPropertySpaQuery.OPERATION_NAME,
            AndroidPropertySwimmingQuery.OPERATION_NAME,
            AndroidPropertyTransportationQuery.OPERATION_NAME
    )

    private val tripsServices = setOf(
            AndroidTripsQuery.OPERATION_NAME,
            AndroidTripDetailsQuery.OPERATION_NAME,
            AndroidFindMyReservationQuery.OPERATION_NAME,
            AndroidDttGetNUAStatusQuery.OPERATION_NAME,
            AndroidDttCreateAwardOrderMutation.OPERATION_NAME,
            AndroidDttUpdateAwardOrderMutation.OPERATION_NAME,
            AndroidDttCancelAwardOrderMutation.OPERATION_NAME
    )

    private val userServices = setOf(
            AndroidUserRewardsInformationQuery.OPERATION_NAME
    )

    /**
     * Add any new services that are capable of virtualization here so they show in Debug menu.
     */
    val virtualizableServices: Map<String, Set<String>> = mapOf(
            Pair("Search", searchServices),
            Pair("Booking", bookingServices),
            Pair("BookingDTT", bookingDTTServices),
            Pair("Payment", paymentServices),
            Pair("Property", propertyServices),
            Pair("Trips", tripsServices),
            Pair("User", userServices)
    )
}

/**
 * Checks to see if it is a GQL via headers (i.e. androidAddOrderToProfile) that matches
 * services the user set up to be virtualized in the debug menu.
 *
 * NOTE: This only works with GQL the virtual services on the server have not been configured to
 * work with eAPI services.
 *
 * @return true if service should be virtualize otherwise false
 */
fun shouldVirtualize(debugRepository: DebugRepository, originalRequest: Request): Boolean {
    var shouldVirtualize = false

    if (debugRepository.isDebugActivityEnabled() &&
        debugRepository.isVirtualizedServicesEnabled()
    ) {
        shouldVirtualize = true

    } else if (debugRepository.isDebugActivityEnabled() &&
        debugRepository.isPartialVirtualizedServicesEnabled()
    ) {
        val services = debugRepository.getPartialVirtualizedServices()

        shouldVirtualize = services?.any { service ->
            originalRequest.headers.values("X-APOLLO-OPERATION-NAME").contains(service)
        }.getOrFalse()

    }

    return shouldVirtualize
}
