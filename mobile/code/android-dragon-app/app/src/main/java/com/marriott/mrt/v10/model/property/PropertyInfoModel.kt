package com.marriott.mrt.v10.model.property

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import java.util.TimeZone

/**
 * Data model to hold the property basic info like name, address, phone etc
 *
 * LEGAL REQUIREMENT:
 * Both [hasResortFee] and [hasDestinationFee] fees are
 * part of the Mandatory Fees Requirement:
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
 */
@Entity
data class PropertyInfoModel(
        @PrimaryKey
        val propertyCode: String, //property marsha code
        val propertyName: String, //property name
        val bookable: Boolean, //whether property is available for booking
        val isResort: Boolean, // is it a resort type property
        val hasGolf: Boolean, //has golf
        val hasSpa: Boolean, //has Spa
        val hasFitness: Boolean, //has fitness
        val brandCode: String? = null, // brand code of the property
        val brandName: String? = null, //brand name
        val openingDate: String? = null,
        val roomRenovation: String? = null,
        val hasUniqueLogo: Boolean = false,
        val latitude: Double? = null,
        val longitude: Double? = null,
        val timeZone: TimeZone? = null,
        val gmtOffset: String,
        val currency: String? = null, //currency used at property
        val participatesInRewardsProgram: Boolean, //for points
        val category: Int? = null,
        val maxNumberInRooms: Int? = null,
        val countryCode: String? = null,
        val phones: List<String> = emptyList(),
        val addressLine1: String? = null,
        val addressCity: String? = null,
        val addressStateProvinceCode: String? = null,
        val addressStateProvince: String? = null,
        val addressPostalCode: String? = null,
        val addressCountryDescription: String? = null,
        val description: String, //property description
        val shortDescription: String,
        val longDescription: String,
        val descriptionHeaderMessage: String, //to show property description header
        val resortFeeText: String? = null,
        val destinationFeeText: String? = null,
        val surchargeOrdinanceCostText: String? = null,
        val isMaxHotel: Boolean = false,
        val creditCards: List<PropertyCreditCardsModel> = emptyList(),
        val acceptedPaymentMethods: List<PropertyAcceptedPaymentMethodsModel> = emptyList(),
        val averageOverallRating: Float? = null,
        val totalReviewCount: Int? = null,
        @Embedded val primaryImageModel: ImageModel? = null,
        val amenitiesFlags: Long = 0,
        private val localizedPropertyName: String? = null,
        val localizedCityName: String? = null,
        val fallbackPrimaryImageUrl: String? = null,
        val imageFocalPoint: Map<String, String>? = null,
        val imageSize: Map<String, String>? = null,
        val propertyHeroImageUrl: String? = null
) : BaseModel(currentModelVersion = 1) {

    /**
     * Function to return the property name safely and default to property name if null or empty
     */
    fun getLocalizedPropertyName(): String {
        return if (localizedPropertyName?.isNotEmpty() == true) {
            localizedPropertyName
        } else {
            propertyName
        }
    }

    /**
     * To read the primary image. If its null, it will try to use the default image from the prop file.
     */
    fun getPrimaryImage(): ImageModel? = primaryImageModel
            ?: fallbackPrimaryImageUrl?.let {
                ImageModel(imageUrl = it)
            } ?: propertyHeroImageUrl?.let { // should never hit here but adding as a fallback
                ImageModel(imageUrl = it)
            }

    /**
     * If a property has requested a specific image for their in-stay experience this will return
     * that, otherwise this will fall back to the default primary image. The in-stay image is
     * provided by the preloaded property data.
     */
    fun getInStayPrimaryImage(): ImageModel? = propertyHeroImageUrl?.let { ImageModel(imageUrl = it) }
            ?: getPrimaryImage()

    fun fullAddress(): String {
        val countryStateAddress = if (addressStateProvince.isNullOrEmpty()) {
            "$addressCountryDescription"
        } else {
            "$addressStateProvince $addressPostalCode"
        }

        return "$addressLine1\n$addressCity, $countryStateAddress"
    }

    /**
     * This function returns true if the Resort Mandatory fee is present for the selected property
     */
    fun hasResortFee(): Boolean = !resortFeeText.isNullOrBlank()

    /**
     * This function returns true if the Destination Mandatory fee is present for the selected property
     */
    fun hasDestinationFee(): Boolean = !destinationFeeText.isNullOrBlank()

    /**
     * This function returns true if the Surcharge for Ordinance Cost fee is present for the selected property
     */
    fun hasSurchargeOrdinanceCostFee(): Boolean = !surchargeOrdinanceCostText.isNullOrBlank()

    /**
     * This function converts [PropertyInfoModel] to [PreLoadPropertyModel]
     * Some of the field those are couldn't be encapsulated in [PreLoadPropertyModel]
     * since similar kind of field are missing in [PropertyInfoModel], hence missing fields are given below
     * { localNames, averageRatingTime, imageColor }
     */
    fun toPreLoadPropertyModel() = PreLoadPropertyModel(
            propertyCode = this.propertyCode,
            propertyName = this.propertyName,
            city = this.localizedCityName?.orNull() ?: this.addressCity?.orNull(),
            brand = this.brandCode.orEmpty(),
            category = this.category.toString(),
            timeZone = this.timeZone?.displayName,
            imageURL = this.getPrimaryImage()?.imageUrl.orEmpty(),
            primaryImageURL = this.fallbackPrimaryImageUrl,
            latitude = this.latitude.toString(),
            longitude = this.longitude.toString(),
            reviewCount = this.totalReviewCount?.zeroOrNegativeToNull(),
            openDate = this.openingDate,
            phones = this.phones,
            countryCode = this.countryCode,
            maxNumberInRooms = this.maxNumberInRooms,
            region = this.addressStateProvinceCode,
            amenitiesFlags = this.amenitiesFlags,
            imageFP = this.imageFocalPoint,
            imageSize = this.imageSize,
            averageRating = this.averageOverallRating,
    )
}

/**
 * If the property is a domestic or international property.
 *
 * @return true = domestic, false = international
 */
fun PropertyInfoModel.isDomestic(): Boolean = StringConstants.UNITED_STATES_COUNTRY_CODE.contentEquals(countryCode) ||
        StringConstants.CANADA_COUNTRY_CODE.contentEquals(countryCode) ||
        StringConstants.mEuropeCountryCodeList.contains(countryCode)

/**
 * Data Class to hold property credit cards
 */
data class PropertyCreditCardsModel(
        val creditCardCode: String? = null,
        val creditCardDescription: String? = null
)

/**
 * Data Class to hold property accepted payment methods
 */
data class PropertyAcceptedPaymentMethodsModel(
        val acceptedPaymentTypeCode: String? = null,
        val acceptedPaymentTypeDescription: String? = null,
        val asPayment: Boolean,
        val asGuarantee: Boolean
)

const val DESCRIPTION_TYPE = "description"
const val SHORT_DESCRIPTION_TYPE = "shortDescription"
const val LONG_DESCRIPTION_TYPE = "longDescription"
const val HEADER_MESSAGE_TYPE = "headerMessage"
