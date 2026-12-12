package com.marriott.mrt.v10.core.persistence.models.rate_type

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.network.services.rate_types.response.DefaultRateTypesResponse
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.HIGH_PRIORITY
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_CORP
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_GROUP
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD

/**
 * Model used to populate the default rate code selections on the rate code options screen.
 * This list of defaults varies based on device locale.
 */
@Entity
data class DefaultRateTypesModel(
        @PrimaryKey val locale: String,
        val rateTypes: List<DefaultRateTypesResponse.DefaultRateModel>
) : BaseModel(currentModelVersion = 1) {

    /**
     * Gets the rate type model list and filters out standard, group and corporate rates
     *
     * @param locale
     * @return the filtered rate type list
     */
    fun getRateTypeModelList(locale: String): List<RateTypeModel> = rateTypes.filterNot {
        // remove the standard / group / corp codes
        it.id == CODE_STANDARD || it.id == CODE_GROUP || it.id == CODE_CORP
    }.map {
        RateTypeModel(
                code = it.id.uppercase(),
                displayName = it.name,
                locale = locale,
                displayPriority = HIGH_PRIORITY
        )
    }
}
