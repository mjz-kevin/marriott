package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver

/**
 * Interface used to provide dependencies to the [LazySharedKeyActiveCardItem] to do more work.
 * This provider is implemented by the ViewModel and then passed into the GenericItem in the constructor
 * thus giving the item access to the repos, resolvers, etc.
 */
interface SharedKeyDependencyProvider {
    val propertyRepository: PropertyRepository
    val sharedKeyRepository: SharedKeyRepository
    val contentResolver: MRTContentResolver
    val dateResolver: MRTDateResolver
}
