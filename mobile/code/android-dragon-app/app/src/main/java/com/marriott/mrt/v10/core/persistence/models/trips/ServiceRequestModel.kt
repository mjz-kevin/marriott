package com.marriott.mrt.v10.core.persistence.models.trips

/**
 * Data class to hold the trip's service requests.
 *
 * @param id the identifier for this service request.
 * @param status the status for the item in this service request.
 * @param statusDescription the status description for the item in this service request.
 * @param destination the destination for this service request.
 * @param issueDate the date this service request was issued.
 * @param dueDate the date time used for Wake-Up Call service request.
 * @param maxWaitTime the max wait time for this service request.
 * @param quantity the quantity of items in this service request.
 * @param serviceId the identifier for the item in this service request.
 * @param serviceDescription the description for the item in this service request.
 * @param categoryCode the category code for the item in this service request.
 * @param categoryDescription the category description for the item in this service request.
 */
data class ServiceRequestModel(
        val id: String,
        val status: ServiceRequestStatus,
        val statusDescription: String,
        val issueDate: String,
        val dueDate: String,
        val quantity: Int,
        val serviceId: String,
        val serviceDescription: String,
        val categoryCode: String,
        val categoryDescription: String
)
