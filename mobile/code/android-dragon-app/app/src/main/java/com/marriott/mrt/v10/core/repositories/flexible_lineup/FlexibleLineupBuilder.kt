package com.marriott.mrt.v10.core.repositories.flexible_lineup

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.networking.dem.DEMRequestHelper
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Class to build the Flexible Lineup
 */
class FlexibleLineupBuilder @Inject constructor(
        private val demRequestHelper: DEMRequestHelper,
) {

    /**
     * Function to build the Flexible Lineup. Calls target to get the flexible lineup and converts
     * the response to a [FlexibleLineupModel].
     * @param customerId Customer Id
     * @param demParameters List of [DEMParameter]s to be passed to Target.
     */
    suspend fun build(
            customerId: String,
            demParameters: List<DEMParameter>
    ): Either<FlexibleLineupModel, ApiError> = withContext(
            Dispatchers.IO
    ) {
        when (val response = demRequestHelper.callTarget(demParameters)) {
            is Either.Success -> {
                val flexibleLineup = response.value.values.firstOrNull()?.lineUpItems?.map {
                    FlexibleLineupModel.LineupData(
                            layoutHint = it.layoutHint.orEmpty(),
                            laneTitle = it.laneTitle?.orNull()
                    )
                }.orEmpty()
                val flexibleLineupAnalyticsCategory = response.value.values.firstOrNull()?.analyticsCategory.orEmpty()
                val model = FlexibleLineupModel(customerId, flexibleLineup, flexibleLineupAnalyticsCategory)
                Either.Success(model)
            }

            is Either.Failure -> Either.Failure(ApiError(response.reason.message))
        }
    }
}
