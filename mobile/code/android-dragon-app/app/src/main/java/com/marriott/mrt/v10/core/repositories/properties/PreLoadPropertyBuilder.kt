package com.marriott.mrt.v10.core.repositories.properties

import android.content.Context
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.cache.DiskIOUtils
import com.marriott.mrt.core.persistence.offline_property_mgmt.model.PropertyInfo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.sortedById
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import javax.inject.Inject

/**
 * Builder that loads the default properties from the JSON file.
 *
 * This builder should only be exposed on developer features and should not be called from
 * customer facing features.
 *
 * DOCUMENTATION ON HOW TO USE THIS BUILDER AND GENERATE NEW DEFAULT DB FILES:
 * https://confluence.marriott.com/display/DBU4/Default+Property+File
 */
class PreLoadPropertyBuilder @Inject constructor(
        @ApplicationContext private val context: Context,
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
        private val propertyInfoDao: PropertyInfoDao,
        private val propertyRepository: PropertyRepository
) {

    companion object {
        private val TAG by lazy { PreLoadPropertyBuilder::class.simpleName }

        //replace int(-1) below with real resource ID R.raw.mrt_preload
        const val DEFAULT_JSON_FILE = -1
    }

    suspend fun buildDefaultProperties(): Either<List<PreLoadPropertyModel>, ApiError> = withContext(Dispatchers.IO) {
        var propertyInfoJsonStream: InputStream? = null
        var inputStreamReader: InputStreamReader? = null
        var bufferedReader: BufferedReader? = null
        var reader: JsonReader? = null

        var mapInfo: Map<String, PropertyInfo>? = null
        try {
            propertyInfoJsonStream = context.resources.openRawResource(DEFAULT_JSON_FILE)
            inputStreamReader = InputStreamReader(propertyInfoJsonStream)
            bufferedReader = BufferedReader(inputStreamReader)
            reader = JsonReader(bufferedReader)
            val builder = GsonBuilder()
            builder.disableHtmlEscaping()
            val type = object : TypeToken<Map<String?, PropertyInfo?>?>() {}.type
            mapInfo = builder.create().fromJson<Map<String, PropertyInfo>>(reader, type)
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception building property DB", e)
        } finally {
            DiskIOUtils.close(reader, TAG)
            DiskIOUtils.close(bufferedReader, TAG)
            DiskIOUtils.close(inputStreamReader, TAG)
            DiskIOUtils.close(propertyInfoJsonStream, TAG)
        }

        if (mapInfo.isNullOrEmpty()) {
            Either.Failure(ApiError("Something went Wrong"))
        } else {
            Either.Success(mapInfo.toDefaultPropertyList())
        }
    }

    /**
     * Get property data from on-device cache in [PropertyInfoDao],
     * and if NOT found there then pulls from the [PreLoadPropertyInfoDao].
     * If property data is NOT found in either of those sources,
     * only then will a backend call be made to fetch property data.
     *
     * @param propertyIds
     * @return propertyInfoList
     */
    suspend fun getPropertyInfoFromPreload(propertyIds: List<String>): List<PreLoadPropertyModel> {
        val propertyInfoList: MutableList<PreLoadPropertyModel> = mutableListOf()
        val missingPropertyIds: MutableList<String> = mutableListOf()
        // add logs to analyze APP-57873
        CrashReporter.leaveBreadcrumbMessageForPropertyList(
            this.javaClass.simpleName,
            "getPropertyInfoFromPreload>propertyIds",
            propertyIds
        )
        propertyIds.forEach { id ->
            val propInfo = propertyInfoDao.getPropertyInfo(id)
                    ?: dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfoForLAR(id) }
            propInfo.let {
                when (it) {
                    is PropertyInfoModel -> {
                        propertyInfoList.add(it.toPreLoadPropertyModel())
                    }

                    is PreLoadPropertyModel -> {
                        propertyInfoList.add(it)
                    }

                    else -> {
                        missingPropertyIds.add(id)
                    }
                }
            }
        }
        if (missingPropertyIds.isNotEmpty()) {
            // add logs to analyze APP-57873
            CrashReporter.leaveBreadcrumbMessageForPropertyList(
                this.javaClass.simpleName,
                "getPropertyInfoFromPreload>missingPropertyIds",
                missingPropertyIds
            )
            propertyRepository.getPropertyInformation(missingPropertyIds)
                    .observeProperties(missingPropertyIds.size).filterTerminalValues().first().value()?.map {
                        it.toPreLoadPropertyModel()
                    }?.let {
                        propertyInfoList.addAll(it)
                    }
        }
        return propertyInfoList.sortedById(propertyIds) { it.propertyCode.uppercase() }
    }

    private fun Map<String, PropertyInfo>.toDefaultPropertyList(): List<PreLoadPropertyModel> {
        val content = mutableListOf<PreLoadPropertyModel>()
        entries.stream().filter {
            it.value.nameLocalized != null
        }.forEach {
            val propInfo = it.value
            content.add(
                    PreLoadPropertyModel(
                            propertyCode = it.key.uppercase(),
                            propertyName = propInfo.name,
                            city = propInfo.city,
                            localNames = propInfo.localNames,
                            timeZone = propInfo.timeZone,
                            openDate = propInfo.openDate,
                            latitude = propInfo.latitude,
                            longitude = propInfo.longitude,
                            category = propInfo.category,
                            brand = propInfo.brand,
                            imageColor = propInfo.imageColor,
                            imageFP = propInfo.imageFP,
                            region = propInfo.region,
                            countryCode = propInfo.countryCode,
                            phones = propInfo.phones,
                            imageURL = propInfo.imageUrl,
                            imageSize = propInfo.imageSize,
                            primaryImageURL = propInfo.primaryImageURL,
                            amenitiesFlags = propInfo.amenitiesFlagsLong,
                            maxNumberInRooms = propInfo.maxInRooms
                    ).addDefaultModelData()
            )
        }

        return content
    }
}
