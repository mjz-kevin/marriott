package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository.Companion.MAXIMUM_PROPERTIES_BY_CATEGORY
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreLoadPropertyRepository @Inject constructor(
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
        private val preLoadPropertyBuilder: PreLoadPropertyBuilder
) {

    companion object {
        private const val MAXIMUM_PROPERTIES_BY_CATEGORY = 250
    }

    /**
     * Call during app launch to get the preload DB ready to use. If the DB has not been created
     * yet, this will create it so future calls will already have the DB available to consume. This
     * is done in an attempt to avoid some SQLiteExceptions we believe came from the DB being
     * accessed from multiple places asynchronously before it had been created.
     */
    suspend fun warmUpPreloadData() = withContext(Dispatchers.IO) {
        dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfo("AAESI") }
    }

    /**
     * This function should ONLY be called from developer options. Customer facing features should not see this
     */
    suspend fun buildDefaultPropertyDataBase(): LoadingState<Unit> =
            when (val defaultResponse = preLoadPropertyBuilder.buildDefaultProperties()) {
                is Either.Success -> {
                    preLoadPropertyInfoDao.insert(defaultResponse.value)
                    LoadingState.Success(Unit)
                }

                is Either.Failure -> LoadingState.Error(error = defaultResponse.reason)
            }

    /**
     * Query city list from local database named PreLoadDatabase.db by the country code list
     */
    suspend fun getCityListByCountryCodes(countryCodes: List<String>) =
            dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfoList(countryCodes) }.orEmpty()

    /**
     * Get property ids by category from the property database. If there are
     * multiple categories, find their intersection.
     *
     * @param categories the categories to search for
     */
    suspend fun getPropertyIdsByCategories(categories: List<Amenity>): List<String> {
        val propertiesByCategory = mutableListOf<List<String>>()
        categories.forEach {
            val properties = dbRunOrNull {
                preLoadPropertyInfoDao
                        .getPreLoadPropertyInfoByCategory(it.bitPosition)
            }.orEmpty().sorted()
            propertiesByCategory.add(properties)
        }
        return when (propertiesByCategory.size) {
            0 -> emptyList()
            1 -> propertiesByCategory.firstOrNull()?.take(MAXIMUM_PROPERTIES_BY_CATEGORY).orEmpty()
            else -> {
                var intersection = propertiesByCategory.first()
                for (list in propertiesByCategory.drop(1)) {
                    intersection = intersection.intersect(list.toSet()).toList()
                }
                intersection.take(MAXIMUM_PROPERTIES_BY_CATEGORY)
            }
        }
    }

    /**
     * Get property ids by brands from the property database. Multiple brands are combined into a
     * single list of which the [MAXIMUM_PROPERTIES_BY_CATEGORY] are returned sorted by MARSHA code
     *
     * @param brands the brands to search for
     */
    suspend fun getPropertyIdsByBrands(brands: List<String>): List<String> {
        val propertiesByBrands = mutableListOf<String>()
        brands.forEach {
            val propByBrand = dbRunOrNull {
                preLoadPropertyInfoDao.getPreLoadPropertyInfoByBrand(it)
            }.orEmpty()

            propertiesByBrands.addAll(propByBrand)
        }

        return when (propertiesByBrands.size) {
            0 -> emptyList()
            1 -> propertiesByBrands
            else -> {
                propertiesByBrands.sorted().take(MAXIMUM_PROPERTIES_BY_CATEGORY)
            }
        }
    }

    /**
     * Returns the preload property data for [propertyIds] from [GQLPropertiesInfoBuilder]
     * @param propertyIds
     * @return propertyInfoList
     */
    suspend fun getPropertyInfoFromPreload(propertyIds: List<String>): List<PreLoadPropertyModel> =
            preLoadPropertyBuilder.getPropertyInfoFromPreload(propertyIds)

    /**
     * Returns the selected property data for a [newQuery] from location input page
     */
    suspend fun getSelectedPropertyModelFromPreload(newQuery: String): SelectedPropertyModel? =
        preLoadPropertyInfoDao.getPreLoadPropertyInfoForLAR(newQuery)?.let { preLoadPropertyModel ->
            SelectedPropertyModel(
                    propertyCode = preLoadPropertyModel.propertyCode,
                    propertyName = preLoadPropertyModel.propertyName,
                    brandCode = preLoadPropertyModel.brand
            )
        }
}
