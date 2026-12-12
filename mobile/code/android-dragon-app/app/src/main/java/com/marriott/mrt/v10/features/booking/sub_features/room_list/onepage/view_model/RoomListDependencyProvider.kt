package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider

/**
 * Interface to be used to provide dependencies to our Generic Items that need to do more work.
 * This provider is implemented by the ViewModel and then passed into the GenericItem in the constructor
 * thus giving the item access to the repos, resolvers, etc.
 */
interface RoomListDependencyProvider {
    val bookingRepository: BookingRepository
    val exchangeRateRepository: ExchangeRateRepository
    val contentResolver: MRTContentResolver
    val tripsContentProvider: TripsContentProvider
    val propertyRepository: PropertyRepository
    val featureFlagRepository: FeatureFlagRepository
    val roomRateUtils: RoomRateUtils
}
