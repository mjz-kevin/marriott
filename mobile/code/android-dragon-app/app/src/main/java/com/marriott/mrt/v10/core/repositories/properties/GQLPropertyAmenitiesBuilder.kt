package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAttributeQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.features.in_stay.in_stay.InStayUtils
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyAmenitiesBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {
    companion object {
        private const val FEE_FORMAT = "%.2f"
    }

    suspend fun build(
            propertyCode: String
    ): Either<List<PropertyAmenitiesModel>, ApiError> = withContext(Dispatchers.IO) {
        val attributeResponse =
                propertyAPIService.fetchPropertyAttributes(propertyCode)

        return@withContext if (attributeResponse is Either.Success &&
                attributeResponse.value.response?.propertyAttributes != null
        ) {
            Either.Success(
                    attributeResponse.value.response?.propertyAttributes?.mapNotNull {
                        it?.let {
                            processAmenityAttribute(propertyCode, it)
                        }
                    }.orEmpty()
            )
        } else {
            val reason = (attributeResponse as? Either.Failure)?.reason?.toString() ?: ""
            Either.Failure(ApiError("Failed to fetch property amenities for $propertyCode.$reason"))
        }
    }

    private fun processAmenityAttribute(
            propertyCode: String,
            attribute: AndroidPropertyAttributeQuery.PropertyAttribute
    ): PropertyAmenitiesModel {
        var amenityHeader = if (!attribute.groupName.isNullOrEmpty()) {
            attribute.groupName
        } else if (!attribute.name.isNullOrEmpty()) {
            attribute.name
        } else {
            attribute.type?.description.getOrDefault()
        }

        var feeString: String? = null
        // Check for Internet fee
        if (InStayUtils.isInternetServiceAttribute(attribute.attribute)) {
            feeString = FEE_FORMAT.format(attribute.fee)
        }

        var description = attribute.description.getOrDefault()
        attribute.feeDetails?.amount?.let {
            val formattedFee = Convert.scaleValueByDecimalPlacesWithoutZeroStripping(
                    it.value.toDouble(),
                    it.valueDecimalPoint
            )
            description += " $formattedFee ${it.currency}"
        }

        return PropertyAmenitiesModel(
                propertyCode = propertyCode,
                name = attribute.name,
                amenityHeader = amenityHeader.orEmpty(),
                description = description,
                attributeCategory = attribute.attributeCategory,
                attributeCode = attribute.attribute.getOrDefault(),
                typeCode = attribute.type?.code,
                typeDescription = attribute.type?.description,
                groupId = attribute.groupId,
                groupName = attribute.groupName,
                fee = feeString,
                feeDetailsDescription = attribute.feeDetails?.description,
                feeDetailsOriginCurrency = attribute.feeDetails?.amount?.currency,
                feeDetailsOriginValue = attribute.feeDetails?.amount?.value.toString(),
                feeDetailsOriginValueDecimalPoint = attribute.feeDetails?.amount?.valueDecimalPoint
        )
    }
}
