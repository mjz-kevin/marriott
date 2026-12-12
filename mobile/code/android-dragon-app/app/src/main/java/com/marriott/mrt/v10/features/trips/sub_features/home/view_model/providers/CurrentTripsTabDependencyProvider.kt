package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeyAnalytics

interface CurrentTripsTabDependencyProvider {
    val tripsRepository: TripsRepository
    val reservationRepository: ReservationRepository
    val propertyRepository: PropertyRepository
    val mobileKeyRepository: MobileKeyRepository
    val sharedKeyRepository: SharedKeyRepository
    val userRepository: UserRepository
    val featureFlagRepository: FeatureFlagRepository
    val configRepository: ConfigRepository
    val sharedKeyAnalytics: SharedMobileKeyAnalytics
    val dateResolver: MRTDateResolver
    val contentResolver: MRTContentResolver
    val wishlistRepository: WishlistRepository
    val nuaRepository: NUARepository
}
