package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property Transportation info.
 */
@Entity
data class PropertyTransportationModel(
        @PrimaryKey
        val propertyCode: String,
        val transportationList: List<PropertyTransportation> = emptyList()
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold property transportation information
 */
data class PropertyTransportation(
        val transportationId: String? = null,
        val typeCode: String? = null,
        val typeDescription: String? = null,
        val attribute: String? = null,
        val name: String? = null,
        val address: String? = null,
        val phones: List<String> = emptyList(),
        val distance: String? = null,
        val description: String? = null,
        val url: String? = null,
        val fees: List<Fee> = emptyList(),
        val feesTypeCode: String? = null,
        val feesTypeDescription: String? = null
)

data class Fee(
        val fee: Float? = null,
        val code: String? = null,
        val description: String? = null
)

/**
 * Utility function to return a String of all the parking information the customer needs to know.
 */
fun List<PropertyTransportation>.getParkingFee(): String? {
    val parkingInfo = filter {
        it.name != null && (
                it.typeCode.equals(CODE_ON_SITE_PARKING, true) ||
                        it.typeCode.equals(CODE_OFF_SITE_PARKING, true) ||
                        it.typeCode.equals(CODE_VALET_PARKING, true) ||
                        it.typeCode.equals(CODE_PARKING, true)
                )
    }

    return if (parkingInfo.isNotEmpty()) {
        var description = ""
        parkingInfo.forEach { propertyTransportation ->
            description += propertyTransportation.name + StringConstants.NEW_LINE_SINGLE
        }
        description.trim()
    } else {
        null
    }
}

/**
 * Utility function to return a String of additional Charges the customer needs to know.
 */
fun List<PropertyTransportation>.getAdditionalCharges(): String? {
    val additionalChargeCodes: Set<String> = setOf("HAC.63", "HAC.97", "HAC.68", "HAC.64")
    val additionalCharges = filter { propertyTransportation ->
        propertyTransportation.attribute?.uppercase() in additionalChargeCodes
    }
    return if (additionalCharges.isNotEmpty()) {
        var description = ""
        additionalCharges.forEach { propertyTransportation ->
            propertyTransportation.let { propertyTransportation ->
                description += (
                        propertyTransportation.name
                                ?: propertyTransportation.description
                        ) + StringConstants.NEW_LINE_SINGLE
            }
        }
        description.trim()
    } else {
        null
    }
}

/**
 * Constant codes that align with specific Transportation TypCodes to be used for
 * specific display on various features.
 */
const val EV_CHARGING_CODE = "HAC.316"
const val CAR_RENTAL_CODE = "HAC.15"
const val CODE_ON_SITE_PARKING = "On-site parking"
const val CODE_OFF_SITE_PARKING = "Off-site parking"
const val CODE_VALET_PARKING = "Valet parking"
const val CODE_PARKING = "parking"
