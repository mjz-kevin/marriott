package com.marriott.mrt.v10.core.persistence.models.lowest_available_rate

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel

/**
 * Data class used to return information on the Lowest Available Rate(s) (LAR)
 * for a particular hotel on Search Results.
 */
data class LARItem(
        val property: LARPropertyModel,
        val rates: LARRateModel?,
        val distance: Double?,
) {
    // read-only "lazy" helper vals to make accessing nested data more readable
    val propertyCode by lazy { property.propertyCode }
    val propertyName by lazy { property.propertyName }
    val brandCode by lazy { property.brandCode }
    val hasUniqueLogo by lazy { property.hasUniqueLogo }
    val city by lazy { property.city }
    val imageUrl by lazy { property.imageUrl }
    val latitude by lazy { property.latitude }
    val longitude by lazy { property.longitude }
    val bookable by lazy { property.bookable }
    val amenitiesFlag by lazy { property.amenitiesFlag }
    val hasDestinationFee by lazy { property.hasDestinationFee }
    val hasResortFee by lazy { property.hasResortFee }
    val maxNumberInRooms: Int? = property.maxNumberInRooms
    val isMaxHotel by lazy { property.isMaxHotel }
    val phones by lazy { property.phones }
    val countryCode by lazy { property.countryCode }
    val region by lazy { property.region }
    val averageRating by lazy { property.hotelRating.averageRating }
    val reviewCount by lazy { property.hotelRating.reviewCount }

    val allAvailableFullPriceRates by lazy { rates?.allAvailableFullPriceRates }
    val lowestRate by lazy { rates?.lowestRate }
    val lowestRateFullPrice by lazy { rates?.lowestRateFullPrice }
    val points by lazy { rates?.points }
    val lowestPointsRateCode by lazy { rates?.lowestPointsRateCode }
    val mandatoryFee by lazy { rates?.mandatoryFee }
    val maxOccupancyMessage by lazy { rates?.maxOccupancyMessage }
    val isRatesUnavailable by lazy { rates?.isRatesUnavailable }
    var hotelCurrency: CurrencyType? = null

    /**
     * @return The lowest rate available for this LAR item [withTaxesAndFees]
     */
    fun getLowestRate(withTaxesAndFees: Boolean): RatePrice? =
            if (withTaxesAndFees) rates?.lowestRateFullPrice else rates?.lowestRate

    /**
     * Converter function to a [SelectedPropertyModel.PropertyLARModel].
     */
    fun toPropertyLARModel() = SelectedPropertyModel.PropertyLARModel(
            openDate = property.openDate,
            bookable = property.bookable,
            maxNumberInRooms = property.maxNumberInRooms,
            isMaxHotel = property.isMaxHotel,
            allAvailableFullPriceRates = rates?.allAvailableFullPriceRates,
            points = rates?.points,
            hasNoRates = rates?.hasNoRates.getOrTrue(),
            isRatesUnavailable = rates?.isRatesUnavailable,
            isSpecialRate = rates?.isSpecialRate,
            maxOccupancyMessage = rates?.maxOccupancyMessage,
            didLarFail = rates == null
    )

    fun hasAmenity(amenity: Amenity) = amenitiesFlag?.let { flag ->
        ((flag shr amenity.bitPosition) and 1L == 1L) && amenity.textResId != null
    } ?: false
}

/**
 * Contains information about the property corresponding to this LAR result.
 *
 * @param hasDestinationFee:            returns true if property has a destination fee
 * @param hasResortFee:                 returns true if property has a resort fee
 * @param hotelRating:                  contains hotel rating data
 *
 * LEGAL REQUIREMENT:
 * Both [hasResortFee] and [hasDestinationFee] fees are
 * part of the Mandatory Fees Requirement:
 * * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
 */
data class LARPropertyModel(
        val propertyCode: String,
        val propertyName: String,
        val brandCode: String,
        val hasUniqueLogo: Boolean,
        val city: String?,
        val imageUrl: String,
        val latitude: Double,
        val longitude: Double,
        val openDate: String?,
        val bookable: Boolean,
        var amenitiesFlag: Long?,
        val hasDestinationFee: Boolean,
        val hasResortFee: Boolean,
        val maxNumberInRooms: Int?,
        val isMaxHotel: Boolean,
        val phones: List<String>?,
        val countryCode: String?,
        val region: String?,
        var hotelRating: HotelRatingModel,
)

/**
 * Contains rate information about this LAR result.
 * If there are no rates available OR the hotel is not bookable,
 * holds data explaining unavailability / actions the user can take.
 *
 * If [points] and [lowestRate] are null --> this property is unavailable.
 *
 * @param allAvailableFullPriceRates:   list of all available rate prices, always including taxes and fees
 * @param lowestRate:                   lowest available rate for this item NOT including taxes and fees
 * @param lowestRateFullPrice:          lowest available rate for this item including taxes and fees
 * @param points:                       lowest available points only rate for this item (excluding T&F)
 * @param lowestPointsRateCode:         rate code string associated with the lowest available points rate
 * @param mandatoryFee:                 returns fee if available
 * @param maxOccupancyMessage:          the message displayed when this hotel's max occupancy has been exceeded
 */
data class LARRateModel(
        val allAvailableFullPriceRates: List<RatePrice>?,
        val lowestRate: RatePrice?,
        val lowestRateFullPrice: RatePrice?,
        val points: Int?,
        val lowestPointsRateCode: String?,
        val mandatoryFee: RatePrice?,
        val maxOccupancyMessage: String?,
        val isRatesUnavailable: Boolean?,
        val isSpecialRate: Boolean?,
        val hasNoRates: Boolean,
) {

    /**
     * The hotel's default currency, used to convert back to Hotel Currency.
     */
    val hotelCurrency by lazy { lowestRate?.getCurrencyType() }
}

/**
 * Contains rate information about a hotel displayed on Search Results (LAR).
 */
data class HotelRatingModel(
        val averageRating: Float?,
        val reviewCount: Int?,
)

/**
 * Generates a [LARPropertyModel] from a [PreLoadPropertyModel].
 */
fun PreLoadPropertyModel.toLARPropertyModel(): LARPropertyModel = LARPropertyModel(
        propertyCode = this.propertyCode,
        propertyName = this.getLocalizedPropertyName(),
        brandCode = this.brand.orEmpty(),
        hasUniqueLogo = Amenity.UNIQUE_LOGO.isAmenitySupported(this.amenitiesFlags),
        city = this.getLocalizedCityName(),
        imageUrl = this.getDefaultImageURL().orEmpty(),
        latitude = this.latitude?.toDouble().getOrDefault(),
        longitude = this.longitude?.toDouble().getOrDefault(),
        openDate = this.openDate,
        bookable = Amenity.BOOKABLE.isAmenitySupported(this.amenitiesFlags),
        amenitiesFlag = this.amenitiesFlags,
        hasDestinationFee = Amenity.DESTINATION_FEE.isAmenitySupported(this.amenitiesFlags),
        hasResortFee = Amenity.RESORT_FEE.isAmenitySupported(this.amenitiesFlags),
        maxNumberInRooms = this.maxNumberInRooms,
        isMaxHotel = Amenity.MAX_PROPERTY.isAmenitySupported(this.amenitiesFlags),
        phones = this.phones,
        countryCode = this.countryCode,
        region = this.region,
        hotelRating = HotelRatingModel(
                averageRating = this.averageRating?.zeroOrNegativeToNull(),
                reviewCount = this.reviewCount?.zeroOrNegativeToNull()
        ),
)

/**
 * Generates a [LARPropertyModel] from a [PropertyInfoModel].
 */
fun PropertyInfoModel.toLARPropertyModel(): LARPropertyModel = LARPropertyModel(
        propertyCode = this.propertyCode,
        propertyName = this.getLocalizedPropertyName(),
        brandCode = this.brandCode.orEmpty(),
        hasUniqueLogo = this.hasUniqueLogo,
        city = this.localizedCityName?.orNull() ?: this.addressCity?.orNull(),
        imageUrl = this.getPrimaryImage()?.imageUrl.orEmpty(),
        latitude = this.latitude.getOrDefault(),
        longitude = this.longitude.getOrDefault(),
        openDate = this.openingDate,
        bookable = this.bookable,
        amenitiesFlag = this.amenitiesFlags,
        hasDestinationFee = this.hasDestinationFee(),
        hasResortFee = this.hasResortFee(),
        maxNumberInRooms = this.maxNumberInRooms,
        isMaxHotel = this.isMaxHotel,
        phones = this.phones,
        countryCode = this.countryCode,
        region = this.addressStateProvinceCode,
        hotelRating = HotelRatingModel(
                averageRating = this.averageOverallRating?.zeroOrNegativeToNull(),
                reviewCount = this.totalReviewCount?.zeroOrNegativeToNull()
        ),
)

/**
 * Manually applies the all inclusive amenities bit from the list of all inclusive properties which
 * comes from the config repo and not from the preload properties amenities flag. Each bit in this
 * amenitiesFlag represents a unique amenity, with the 48th bit position representing all-inclusive
 *
 * @param isPropertyInAllInclusiveList whether the current propertyCode is in the all inclusive
 * property list
 * @return the propertyInfo with the applied amenities bit
 */
fun LARPropertyModel.applyAllInclusiveAmenitiesFlag(isPropertyInAllInclusiveList: Boolean): LARPropertyModel {
    return this.apply {
        amenitiesFlag = if (isPropertyInAllInclusiveList) {
            // set bit at pos 48 to 1
            amenitiesFlag?.or((1L shl Amenity.ALL_INCLUSIVE.bitPosition))
        } else {
            // set bit at pos 48 to 0
            amenitiesFlag?.and((1L shl Amenity.ALL_INCLUSIVE.bitPosition).inv())
        }
    }
}
