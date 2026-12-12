package com.marriott.mrt.v10.core.repositories.mandatory_fees

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.mandatory_fees.MandatoryFeesModel
import com.marriott.mrt.v10.core.util.ResourceUtils
import javax.inject.Inject

class MandatoryFeesBuilder @Inject constructor() {
    /**
     * Returns all mandatory fees in the mandatory fees json file as a List of [MandatoryFeesModel]s
     */
    val mandatoryFeeParser by lazy {
        ResourceUtils.readJsonResourceFile(
            MainApplication.getInstance(),
            R.raw.mandatory_fee_info,
            Array<MandatoryFeesModel>::class.java
        )?.toList()
    }
}
