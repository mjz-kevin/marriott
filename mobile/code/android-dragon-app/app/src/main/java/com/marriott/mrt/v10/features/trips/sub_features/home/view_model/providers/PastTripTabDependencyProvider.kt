package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics

/**
 * Interface to be used to provide dependencies to our Generic Items that need to do more work.
 * This provider is implemented by the ViewModel and then passed into the GenericItem in the constructor
 * thus giving the item access to the repos, resolvers, etc.
 */
interface PastTripTabDependencyProvider {
    val userRepository: UserRepository
    val reservationRepository: ReservationRepository
    val tripsRepository: TripsRepository
    val propertyRepository: PropertyRepository
    val mobileKeyRepository: MobileKeyRepository
    val configRepository: ConfigRepository
    val folioRepository: FolioRepository
    val nuaRepository: NUARepository
    val featureFlagRepository: FeatureFlagRepository
    val dateResolver: MRTDateResolver
    val contentResolver: MRTContentResolver
    val wishlistAnalytics: CreateWishlistAnalytics
}
