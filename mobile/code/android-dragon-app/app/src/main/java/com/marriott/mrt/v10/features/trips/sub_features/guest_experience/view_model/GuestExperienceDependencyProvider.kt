package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import android.content.SharedPreferences
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.traveler_content.TravelerContentRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceWishlistAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceSharedData
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface GuestExperienceDependencyProvider {
    val tripId: String
    val sharedDataFlow: StateFlow<GuestExperienceSharedData>
    val coachShownEvents: SharedFlow<CoachMessage>
    val userRepository: UserRepository
    val tripsRepository: TripsRepository
    val configRepository: ConfigRepository
    val demRepository: DEMContentRepository
    val wishlistRepository: WishlistRepository
    val propertyRepository: PropertyRepository
    val featureFlagRepository: FeatureFlagRepository
    val travelerContentRepository: TravelerContentRepository
    val sharedPrefs: SharedPreferences
    val brandInfo: BrandInfo
    val dateResolver: MRTDateResolver
    val contentResolver: MRTContentResolver
    val tripsContentProvider: TripsContentProvider
    val guestExperienceAnalytics: GuestExperienceAnalytics
    val sonderAnalytics: TripsSonderAnalytics
    val wishlistAnalytics: GuestExperienceWishlistAnalytics
    val authManager: AuthManager
    val roomUpgradeRepository: RoomUpgradeRepository
    val coBrandRepository: CoBrandRepository
}
