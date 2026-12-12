package com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAttribute
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAvailabilityAttributes
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomBasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductSearchByPropertyConnection

/**
 * @param id Product Id
 * @return list of AddOns based on the product id.
 */
fun List<AndroidProductSearchByPropertyConnection.Edge?>.getHotelRoomAttributesByProductId(
        id: String
): List<AndroidHotelRoomAttribute.Attribute?>? =
        firstOrNull {
            it?.node?.id == id
        }?.node?.androidHotelRoom?.roomAttributes?.firstOrNull()?.androidHotelRoomAttribute?.attributes

/**
 * @param id Product Id
 * @return the basic info object [AndroidHotelRoomBasicInformation] for a specific product id.
 */
fun List<AndroidProductSearchByPropertyConnection.Edge?>.getBasicInfoByProductID(
        id: String
): AndroidHotelRoomBasicInformation? =
        firstOrNull {
            it?.node?.id == id
        }?.node?.androidHotelRoom?.basicInformation?.androidHotelRoomBasicInformation

/**
 * Each product id belongs to a rate category, this function will determine which rate category that is.
 *
 * Rate category can be considered the tabs on rooms and rates.
 *
 * @param id Product Id
 * @return [AndroidHotelRoomAvailabilityAttributes] if availability attributes exists or null if no availability attributes
 */
fun List<AndroidProductSearchByPropertyConnection.Edge?>.getRateCategoryByProductId(
        id: String
): AndroidHotelRoomAvailabilityAttributes? =
        firstOrNull {
            it?.node?.id == id
        }?.node?.androidHotelRoom?.availabilityAttributes?.androidHotelRoomAvailabilityAttributes
