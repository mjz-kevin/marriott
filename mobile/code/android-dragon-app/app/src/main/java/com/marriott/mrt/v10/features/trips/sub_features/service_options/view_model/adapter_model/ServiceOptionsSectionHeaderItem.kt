package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model

/**
 * SectionHeaderItem is a UI Component which shows the description of the Service option
 * @param description - description for the Request option
 */
data class ServiceOptionsSectionHeaderItem(
        val description: Int
) : ServiceOptionsItem

interface ServiceOptionsItem
