package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.util.CityUtils
import java.util.Locale

/**
 * Data Class to hold onto the data that comes pre-loaded in the app for various properties.
 */
@Entity
data class PreLoadPropertyModel(
    @PrimaryKey
    val propertyCode: String,
    val propertyName: String,
    val city: String? = null,
    val localNames: Map<String, String>? = null,
    val timeZone: String? = null,
    val openDate: String? = null,
    val latitude: String? = null,
    val longitude: String? = null,
    val category: String? = null,
    val brand: String? = null,
    val imageColor: String? = null,
    val imageFP: Map<String, String>? = null,
    val region: String? = null,
    val countryCode: String? = null,
    val phones: List<String>? = null,
    val imageURL: String? = null,
    val imageSize: Map<String, String>? = null,
    val primaryImageURL: String? = null,
    val amenitiesFlags: Long? = null,
    val mandatoryFeeFlags: Long? = null,
    val maxNumberInRooms: Int? = null,
    var averageRating: Float? = null,
    var reviewCount: Int? = null,
    var averageRatingTime: Long = 0L
) : BaseModel(currentModelVersion = 1) {

    // Get the China city name according to the field localNames
    @Ignore
    var chinaCityName: String = ""
        get() = CityUtils.getChinaCityName(localNames)

    companion object {
        private const val SUFFIX_NAME_LOCALE = "name_"
        private const val SUFFIX_CITY_LOCALE = "city_"
    }

    /**
     * Function that returns the localized property name if one is available. Particularly useful
     * for non-latin based languages.
     */
    fun getLocalizedPropertyName(): String {
        val currentLocale = Locale.getDefault().language.orEmpty()
        return localNames?.getOrDefault(SUFFIX_NAME_LOCALE + currentLocale, propertyName).orEmpty()
    }

    /**
     * Function that returns the localized city name if one is available. Particularly useful
     * for non-latin based languages.
     */
    fun getLocalizedCityName(): String {
        val currentLocale = Locale.getDefault().language.orEmpty()
        return localNames?.getOrDefault(SUFFIX_CITY_LOCALE + currentLocale, city.orEmpty()).orEmpty()
    }

    /**
     * A property can optionally request a specific image to be shown for their in-stay
     * experience. When this is done, that image becomes the [imageURL] and the default image
     * provided by the backend becomes the [primaryImageURL]. However, if no specific image is
     * requested, there will only be an [imageURL] value that should be used in all places.
     */
    fun getDefaultImageURL(): String? = primaryImageURL ?: imageURL

    /**
     * Returns a Pair<Latitude, Longitude> if both can be safely cast.
     * Otherwise returns null.
     */
    fun getLatLon(): Pair<Double, Double>? =
        latitude?.toDoubleOrNull()?.let { lat ->
            longitude?.toDoubleOrNull()?.let { lon ->
                Pair(lat, lon)
            }
        }
}

/**
 * Data Class to hold onto the data that comes pre-loaded in the app for various properties along
 * with the distance from that property to a targeted coordinate
 *
 * @property distance of property to a search coordinate in miles
 * @property property
 */
data class PreLoadPropertyModelWithDistance(val property: PreLoadPropertyModel, val distance: Double? = null)

fun PreLoadPropertyModel.withDefaultImageBaseUrl(): PreLoadPropertyModel =
    copy(
        imageURL = imageURL?.toDefaultBaseUrlIfNeeded(),
        primaryImageURL = primaryImageURL?.toDefaultBaseUrlIfNeeded()
    ).copyModelInfo(this).apply {
        if (modelVersion.version == 0 || modelUpdateTime.time == null) {
            addDefaultModelData()
        }
    }
