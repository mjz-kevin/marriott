package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.CheckInSharedData
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface to be used to provide dependencies to the Check In Nested VMs
 * This provider is implemented by the primary VM and passed into the Nested VMs to give them access
 * to repos, resolves, etc.
 */
interface CheckInDependencyProvider {
    val sharedDataFlow: StateFlow<CheckInSharedData>
    val userRepo: UserRepository
    val contentResolver: MRTContentResolver
    val brandInfo: BrandInfo
    val tripsContentProvider: TripsContentProvider
}
