package com.marriott.mrt.v10.core.repositories.folio

import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.v10.core.repositories.user.GQLFolioBuilder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolioRepository @Inject constructor(
        private val builder: GQLFolioBuilder
) {

    /**
     * Returns a single folio.
     *
     * @param rewardsNumber member rewards number
     * @param startDate start date of folio stay
     * @param endDate end date of folio stay
     * @param propertyId the property id of folio
     */
    suspend fun getFolio(
            rewardsNumber: String,
            startDate: String,
            endDate: String,
            propertyId: String
    ) = builder.buildFolio(
            rewardsNumber,
            startDate,
            endDate,
            propertyId
    ).mapToLoadingState()

    /**
     * Returns multiple folios.
     *
     * @param rewardsNumber member rewards number
     * @param startDate start date of folio stay
     * @param endDate end date of folio stay
     * @param propertyId the property id of folio
     */
    suspend fun getFolios(
            rewardsNumber: String,
            startDate: String,
            endDate: String,
            propertyId: String
    ) = builder.buildFolios(
            rewardsNumber,
            startDate,
            endDate,
            propertyId
    ).mapToLoadingState()
}
