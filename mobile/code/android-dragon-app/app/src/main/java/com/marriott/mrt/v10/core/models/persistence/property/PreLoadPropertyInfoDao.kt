package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.withDefaultImageBaseUrl
import kotlinx.coroutines.CancellationException

/**
 * Dao used to store and access Default PropertyInfo data. This is the DAO that ships with the app.
 */
@Dao
abstract class PreLoadPropertyInfoDao : BaseDao<PreLoadPropertyModel> {

    @Query("SELECT * FROM PreLoadPropertyModel WHERE propertyCode COLLATE NOCASE in (:propertyCodeList)")
    abstract suspend fun getPreLoadPropertyInfoFromDb(propertyCodeList: List<String>): List<PreLoadPropertyModel>

    suspend fun getPreLoadPropertyInfo(propertyCodeList: List<String>): List<PreLoadPropertyModel> =
            getPreLoadPropertyInfoFromDb(propertyCodeList).withDefaultCacheHost()

    @Query("SELECT * FROM PreLoadPropertyModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    abstract suspend fun getPreLoadPropertyInfoFromDb(propertyCode: String): PreLoadPropertyModel?

    suspend fun getPreLoadPropertyInfo(propertyCode: String): PreLoadPropertyModel? =
            getPreLoadPropertyInfoFromDb(propertyCode)?.withDefaultImageBaseUrl()

    /**
     * Query used to fetch preload property data for LAR/Search Results. This filters out preload
     * data that may be missing fields that are necessary for critical Search Results functionality
     * such as filters and showing hotel information. We are not filtering by all values here to
     * limit any performance and backend load impacts.
     */
    @Query(
            "SELECT * FROM PreLoadPropertyModel " +
                    "WHERE propertyCode = :propertyCode " +
                    "AND propertyName IS NOT NULL " +
                    "AND city IS NOT NULL " +
                    "AND brand IS NOT NULL " +
                    "AND latitude IS NOT NULL " +
                    "AND longitude IS NOT NULL " +
                    "AND amenitiesFlags IS NOT NULL " +
                    "AND countryCode IS NOT NULL " +
                    "COLLATE NOCASE"
    )
    abstract suspend fun getPreLoadPropertyInfoForLARFromDb(propertyCode: String): PreLoadPropertyModel?

    suspend fun getPreLoadPropertyInfoForLAR(propertyCode: String): PreLoadPropertyModel? =
            getPreLoadPropertyInfoForLARFromDb(propertyCode)?.withDefaultImageBaseUrl()

    @Query("SELECT * FROM PreLoadPropertyModel WHERE countryCode COLLATE NOCASE IN (:countryCodes)")
    abstract suspend fun getPreLoadPropertyInfoListFromDb(countryCodes: List<String>): List<PreLoadPropertyModel>

    suspend fun getPreLoadPropertyInfoList(countryCodes: List<String>): List<PreLoadPropertyModel> =
            getPreLoadPropertyInfoListFromDb(countryCodes).withDefaultCacheHost()

    @Query(
        "SELECT * FROM PreLoadPropertyModel WHERE countryCode COLLATE NOCASE IN (:countryCodes) ORDER BY RANDOM() LIMIT 199"
    )
    abstract suspend fun getPreLoadPropertyInfoCountryListFromDb(countryCodes: List<String>): List<PreLoadPropertyModel>

    suspend fun getPreLoadPropertyInfoCountryList(countryCodes: List<String>): List<PreLoadPropertyModel> =
            getPreLoadPropertyInfoCountryListFromDb(countryCodes).withDefaultCacheHost()

    @Query(
        "SELECT * FROM PreLoadPropertyModel WHERE region IS NOT NULL AND region = :region COLLATE NOCASE ORDER BY RANDOM() LIMIT 199"
    )
    abstract suspend fun getPreLoadPropertyInfoStateListFromDb(region: String): List<PreLoadPropertyModel>

    suspend fun getPreLoadPropertyInfoStateList(region: String): List<PreLoadPropertyModel> =
            getPreLoadPropertyInfoStateListFromDb(region).withDefaultCacheHost()

    /**
     * Get a list of properties that match a given of category. Each category (amenity) has a bit position in the
     * [amenitiesFlags] field. This method uses a bitwise operation to find properties that support the given category.
     * @param amenityBitPosition the amenity's bit position to search for
     */
    @Query("SELECT propertyCode FROM PreLoadPropertyModel WHERE (amenitiesFlags & (1 << :amenityBitPosition) > 0)")
    abstract suspend fun getPreLoadPropertyInfoByCategory(amenityBitPosition: Int): List<String>

    /**
     * Get a list of properties under the passed in [brand]
     * @param brand the brand to return properties of
     */
    @Query("SELECT propertyCode FROM PreLoadPropertyModel WHERE brand = :brand COLLATE NOCASE")
    abstract suspend fun getPreLoadPropertyInfoByBrand(brand: String): List<String>

    suspend fun getPreLoadPropertyInfoByRange(
        latStart: Double,
        latEnd: Double,
        lngStart: Double,
        lngEnd: Double
    ): List<PreLoadPropertyModel> =
            getPreLoadPropertyInfoByRangeFromDb(latStart, latEnd, lngStart, lngEnd).withDefaultCacheHost()

    @Query(
        """SELECT * FROM PreLoadPropertyModel WHERE latitude BETWEEN :latStart AND :latEnd 
           AND longitude BETWEEN :lngStart AND :lngEnd"""
    )
    abstract suspend fun getPreLoadPropertyInfoByRangeFromDb(
        latStart: Double,
        latEnd: Double,
        lngStart: Double,
        lngEnd: Double
    ): List<PreLoadPropertyModel>
}

private fun List<PreLoadPropertyModel>.withDefaultCacheHost(): List<PreLoadPropertyModel> =
        map { it.withDefaultImageBaseUrl() }

/**
 * Extension function that works similar to the native runCatching that Kotlin offers. However,
 * This will instead of returning Result return null or the value of the block. Additionally,
 * this function will also fire an embrace error that can be used ot track how often this is happening.
 *
 * This function should be limited to use within DB transactions as that is what the crash reporter
 * will be reporting it as.
 */
inline fun <T, R> T.dbRunOrNull(block: T.() -> R): R? {
    return try {
        block()
    } catch (_: CancellationException) {
        null
    } catch (e: Throwable) {
        CrashReporter.logWarning(
                title = "Database Exception", message = "Exception: ${e.message}", throwable = e
        )
        null
    }
}
