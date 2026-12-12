package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.v10.core.repositories.products.ProductsRepository

/**
 * Interface to be used to provide dependencies to our Generic Items that need to do more work.
 * This provider is implemented by the ViewModel and then passed into the GenericItem in the constructor
 * thus giving the item access to the repos, resolvers, etc.
 */
interface RateListDependencyProvider {
    val productsRepository: ProductsRepository
}
