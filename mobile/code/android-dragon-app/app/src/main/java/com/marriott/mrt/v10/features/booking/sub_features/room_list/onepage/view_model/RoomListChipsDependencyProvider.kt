package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository

/**
 * Interface to be used to provide dependencies to our Generic Items that need to do more work.
 * This provider is implemented by the ViewModel and then passed into the GenericItem in the constructor
 * thus giving the item access to the repos, resolvers, etc.
 */
interface RoomListChipsDependencyProvider {
    val bookingRepository: BookingRepository
    val contentResolver: MRTContentResolver
    val featureFlagRepository: FeatureFlagRepository
}
