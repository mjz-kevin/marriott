package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model

import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import java.util.Date

/**
 * Used in the ServiceOptionsViewModel to collect and pass data to GQL API
 *
 * @param categoryType contains service category type
 * @param quantity contains  the count for service options under service category
 * @param comment contains the valet ticket number
 * @param dueDate contains the Wake-Up call time
 */
data class ServiceOptions(
        val categoryType: ServiceRequestCategoryType? = null,
        val quantity: Int? = null,
        val comment: String? = null,
        val dueDate: Date? = null
)
