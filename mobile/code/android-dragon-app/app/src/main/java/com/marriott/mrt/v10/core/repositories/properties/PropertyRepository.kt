package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.v10.core.models.persistence.property.PropertyAirportDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyAmenitiesDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyAttractionsDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyDiningDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyFitnessDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyHousekeepingDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyMediaDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyMessagesDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertySpaDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertySwimmingDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyTransportationDao
import com.marriott.mrt.v10.core.persistence.daos.booking.DTTPropertyReservationSystemDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.PropertyReservationSystemModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWENTY_FOUR_HOURS
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.dynamicCachePolicy
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observeList
import com.marriott.mrt.v10.core.repositories.products.DTTPropertyReservationSystemBuilder
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository.Companion.PROPERTY_EXPIRY_TIME
import com.marriott.mrt.v10.model.property.NearbyPropertyModel
import com.marriott.mrt.v10.model.property.PropertyAirportModel
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyFitnessModel
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.model.property.PropertySpaModel
import com.marriott.mrt.v10.model.property.PropertySwimmingModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for PropertyRepository
 */
private val expirePolicy = cachePolicyNoExpire

/**
 * This observer should used when we need to fetch the information about only one property
 */
fun <T : BaseModel> MRTModelState<T>.observeProperty(): Flow<LoadingState<T>> = observe(
        expirePolicy,
        dynamicCachePolicy(PROPERTY_EXPIRY_TIME)
)

/**
 * This observer should used when we need to fetch the information about only list of properties
 */
fun <T : List<U>, U : BaseModel> MRTModelState<T>.observeProperties(expectedSize: Int? = null): Flow<LoadingState<T>> {
    return observeList(
            expirePolicy,
            dynamicCachePolicy(PROPERTY_EXPIRY_TIME),
            expectedSize
    )
}

/**
 * This repository to fetch all the property related information.
 */
@Singleton
@Suppress("LongParameterList") //Suppressing for now until Platform breaks this up.
class PropertyRepository @Inject constructor(
    private val mrtModelStateManager: MRTModelStateManager,
    private val featureFlagRepository: FeatureFlagRepository,
        //DAOs
    private val propertyInfoDao: PropertyInfoDao,
    private val propertyAmenitiesDao: PropertyAmenitiesDao,
    private val propertyPoliciesDao: PropertyPoliciesDao,
    private val propertyMessageDao: PropertyMessagesDao,
    private val propertySpaDao: PropertySpaDao,
    private val propertyTransportationDao: PropertyTransportationDao,
    private val propertySwimmingDao: PropertySwimmingDao,
    private val propertyFitnessDao: PropertyFitnessDao,
    private val propertyDiningDao: PropertyDiningDao,
    private val propertyAttractionsDao: PropertyAttractionsDao,
    private val propertyAirportDao: PropertyAirportDao,
    private val propertyMediaDao: PropertyMediaDao,
    private val propertyHousekeepingDao: PropertyHousekeepingDao,
    private val dttPropertyReservationSystemDao: DTTPropertyReservationSystemDao,
    private val propertiesInfoBuilder: GQLPropertiesInfoBuilder,
    private val propertyInformationBuilder: GQLPropertyInfoBuilder,
    private val propertyMediaBuilder: GQLPropertyMediaBuilder,
    private val propertyPhotoToursBuilder: GQLPropertyPhotoToursBuilder,
    private val propertyAmenitiesBuilder: GQLPropertyAmenitiesBuilder,
    private val propertyPoliciesBuilder: GQLPropertyPoliciesBuilder,
    private val propertyMessagesBuilder: GQLPropertyMessagesBuilder,
    private val propertySpaBuilder: GQLPropertySpaBuilder,
    private val propertyTransportationBuilder: GQLPropertyTransportationBuilder,
    private val propertySwimmingBuilder: GQLPropertySwimmingBuilder,
    private val propertyFitnessBuilder: GQLPropertyFitnessBuilder,
    private val propertyRestaurantsBuilder: GQLPropertyRestaurantsBuilder,
    private val propertyAttractionsBuilderGQL: GQLPropertyAttractionsBuilder,
    private val propertyAttractionsBuilder: PropertyAttractionsBuilder,
    private val propertyAirportBuilder: GQLPropertyAirportBuilder,
    private val propertyHousekeepingBuilder: GQLPropertyFacilitiesAndServicesBuilder,
    private val dttPropertyReservationSystemBuilder: DTTPropertyReservationSystemBuilder,
) {

    companion object {
        //TODO, use in App-15625 as new expiration logic.
        var PROPERTY_EXPIRY_TIME: Long = CACHE_EXP_TWENTY_FOUR_HOURS
    }

    suspend fun getPropertyInformationFromDB(
            propertyCode: String
    ): PropertyInfoModel? = propertyInfoDao.getPropertyInfo(propertyCode)

    /**
     * Method fetches the information for only one Property.
     *
     * This will also fetch photos for the property and store them in the DAO,
     * so recommend invoking this function [getPropertyInformation] BEFORE [getMedia]
     * when both are needed in order to avoid an unnecessary request to fetch photo data.
     *
     * @param propertyCode - the Marsha code for the property
     */
    fun getPropertyInformation(
            propertyCode: String
    ): MRTModelState<PropertyInfoModel> {
        return mrtModelStateManager.mrtModelState(
                model = { propertyInfoDao.getPropertyInfoFlow(propertyCode) },
                modelBuilder = {
                    propertyInformationBuilder.build(
                            propertyCode = propertyCode,
                            useDacMedia = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC)
                    )
                },
                persist = {
                    propertyInfoDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyInfoModel"
        )
    }

    /**
     * Method returns the list of property's information for the supplied property codes in the
     * "propertyCodeList" parameter.
     *
     * @param propertyCodeList  a list of marsha code. This is mandatory field.<br>
     * @param sortOrderList Optional. Data will be sorted in the order of [propertyCodeList] if this
     * parameter is not set. Note: ALWAYS copy (ex. using .toList()) this list when providing it as
     * a parameter to avoid potential concurrent modification issues while the list is sorted.
     * @param sort Optional. Data is sorted in the natural order of 'propertyCodeList'
     * if this attribute is not set. ViewModels can send this param if it needs to sort the
     * returned list in different order.
     *
     * @return List<PropertyInfoModel>
     */
    fun getPropertyInformation(
            propertyCodeList: List<String>,
            sortOrderList: List<String> = propertyCodeList.toList(),
            sort: (List<PropertyInfoModel>) -> List<PropertyInfoModel> = { list ->
                // Sort the data in the natural order of 'propertyCodeList'
                defaultSort(list, sortOrderList) { model ->
                    model.propertyCode
                }
            }
    ): MRTModelState<List<PropertyInfoModel>> {
        return mrtModelStateManager.mrtModelStateList(
                model = {
                    propertyInfoDao.getPropertyInfoListFlow(propertyCodeList = propertyCodeList)
                },
                sort = sort,
                modelBuilder = {
                    propertyInformationBuilder.buildList(
                            propertyCodes = propertyCodeList,
                            useDacMedia = featureFlagRepository.isFlagEnabled(
                                    FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC
                            )
                    )
                },
                persist = propertyInfoDao::insert,
                cacheKey = "PropertyInfoModel ${propertyCodeList.sorted().hashCode()}"
        )
    }

    /**
     * Get nearby properties around the given [latLng]
     */
    suspend fun getPropertiesByGeolocation(latLng: Pair<Double, Double>): LoadingState<List<NearbyPropertyModel>> {
        return propertiesInfoBuilder.findPropertiesByGeoLocation(latLng).mapToLoadingState()
    }

    /**
     * Method fetches the amenities for only one Property.
     *
     * @param propertyCode - the Marsha code for the property
     */
    fun getAmenitiesInformation(
            propertyCode: String
    ): MRTModelState<List<PropertyAmenitiesModel>> {
        return mrtModelStateManager.mrtModelStateList(
                model = {
                    propertyAmenitiesDao.propertyAmenitiesFlowList(propertyCode)
                },
                sort = { it },
                modelBuilder = {
                    propertyAmenitiesBuilder.build(propertyCode)
                },
                persist = {
                    propertyAmenitiesDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyAmenitiesModel"
        )
    }

    /**
     * Method fetches the policies for only one Property.
     *
     * @param propertyCode - the Marsha code for the property
     */
    fun getPolicyInformation(
            propertyCode: String
    ): MRTModelState<PropertyPoliciesModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyPoliciesDao.propertyPoliciesFlow(propertyCode)
                },
                modelBuilder = {
                    propertyPoliciesBuilder.build(propertyCode)
                },
                persist = {
                    propertyPoliciesDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyPoliciesModel"
        )
    }

    /**
     * Method fetches the messages for only one Property.
     *
     * @param propertyCode - the Marsha code for the property
     */
    fun getMessages(
            propertyCode: String
    ): MRTModelState<PropertyMessagesModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyMessageDao.propertyMessagesFlow(propertyCode)
                },
                modelBuilder = {
                    propertyMessagesBuilder.build(propertyCode)
                },
                persist = {
                    propertyMessageDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyMessagesModel"
        )
    }

    /**
     * Method fetches the property spa information for single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getSpas(
            propertyCode: String
    ): MRTModelState<PropertySpaModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertySpaDao.propertySpaFlow(propertyCode)
                },
                modelBuilder = {
                    propertySpaBuilder.build(propertyCode)
                },
                persist = {
                    propertySpaDao.insert(it)
                },
                cacheKey = "$propertyCode PropertySpaModel"
        )
    }

    /**
     * Method fetches the property transportation information for single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getTransportation(
            propertyCode: String
    ): MRTModelState<PropertyTransportationModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyTransportationDao.propertyTransportationFlow(propertyCode)
                },
                modelBuilder = {
                    propertyTransportationBuilder.build(propertyCode)
                },
                persist = {
                    propertyTransportationDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyTransportationModel"
        )
    }

    /**
     * Method fetches the property swimming information for single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getSwimming(
            propertyCode: String
    ): MRTModelState<PropertySwimmingModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertySwimmingDao.propertySwimmingFlow(propertyCode)
                },
                modelBuilder = {
                    propertySwimmingBuilder.build(propertyCode)
                },
                persist = {
                    propertySwimmingDao.insert(it)
                },
                cacheKey = "$propertyCode PropertySwimmingModel"
        )
    }

    /**
     * Method fetches the property fitness information for single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getFitness(
            propertyCode: String
    ): MRTModelState<PropertyFitnessModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyFitnessDao.propertyFitnessFlow(propertyCode)
                },
                modelBuilder = {
                    propertyFitnessBuilder.build(propertyCode)
                },
                persist = {
                    propertyFitnessDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyFitnessModel"
        )
    }

    /**
     * Method fetches the property dining information for a single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getDining(
            propertyCode: String
    ): MRTModelState<PropertyDiningModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyDiningDao.propertyDiningFlow(propertyCode)
                },
                modelBuilder = {
                    propertyRestaurantsBuilder.build(propertyCode)
                },
                persist = {
                    propertyDiningDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyDiningModelGQL"
        )
    }

    /**
     * Method fetches the property attractions for a single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getAttractions(
            propertyCode: String
    ): MRTModelState<PropertyAttractionsModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyAttractionsDao.propertyAttractionsFlow(propertyCode)
                },
                modelBuilder = {
                    if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_ATTRACTIONS_GQL)) {
                        propertyAttractionsBuilderGQL.build(propertyCode, it)
                    } else {
                        propertyAttractionsBuilder.build(propertyCode)
                    }
                },
                persist = {
                    propertyAttractionsDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyAttractionsModel"
        )
    }

    /**
     * Method fetches the property airports for single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getAirports(
            propertyCode: String
    ): MRTModelState<PropertyAirportModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyAirportDao.propertyAirportFlow(propertyCode)
                },
                modelBuilder = {
                    propertyAirportBuilder.build(propertyCode)
                },
                persist = {
                    propertyAirportDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyAirportModel"
        )
    }

    /**
     * Method fetches the property media which are specific images for the PropertyMediaType
     * for the single property code.
     *
     * Note that [getPropertyInformation] will also fetch and store the property's photo data to the DAO.
     * If both are needed then recommend invoking [getPropertyInformation] BEFORE this function [getMedia]
     * to avoid an unnecessary request to fetch photo data.
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     */
    fun getMedia(
            propertyCode: String
    ): MRTModelState<PropertyMediaModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyMediaDao.propertyMediaFlow(propertyCode)
                },
                modelBuilder = {
                    if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_PROPERTY_MEDIA_DAC)) {
                        propertyMediaBuilder.build(propertyCode)
                    } else {
                        propertyPhotoToursBuilder.build(propertyCode)
                    }
                },
                persist = {
                    propertyMediaDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyMediaModel"
        )
    }

    /**
     * Method fetches the property house keeping information for single property code. Method checks the response
     * in Room DB. If the response is valid then it returns to the caller otherwise fetches from the backend
     *
     * @param propertyCode - AKA MARSHA CODE - A unique property identifier
     *
     */
    fun getHousekeeping(
            propertyCode: String
    ): MRTModelState<PropertyHousekeepingModel> {
        return mrtModelStateManager.mrtModelState(
                model = {
                    propertyHousekeepingDao.propertyHousekeepingModelFlow(propertyCode)
                },
                modelBuilder = {
                    propertyHousekeepingBuilder.build(propertyCode)
                },
                persist = {
                    propertyHousekeepingDao.insert(it)
                },
                cacheKey = "$propertyCode PropertyHousekeepingModel"
        )
    }

    /**
     * Builds RCPropertyInfoModel
     * */
    suspend fun getRCPropertyInfo(): RCPropertyInfoModel = withContext(Dispatchers.IO) {
        propertyInformationBuilder.rcPropertyInfoBuilder
    }

    /**
     * Method fetches the property's reservation system for a single property code.
     * Checks against the "cache" in Room DB otherwise fetches from the backend.
     */
    fun getPropertyReservationSystem(
        propertyCode: String
    ): MRTModelState<PropertyReservationSystemModel> =
        mrtModelStateManager.mrtModelState(
            model = {
                dttPropertyReservationSystemDao.propertyReservationSystemModelFlow(propertyCode)
            },
            modelBuilder = {
                dttPropertyReservationSystemBuilder.build(propertyCode)
            },
            persist = {
                dttPropertyReservationSystemDao.insert(it)
            },
            cacheKey = "$propertyCode PropertyReservationSystemModel"
        )

    /**
     * ## Default Sorting
     *
     * A Generic function to implement default sorting..
     * Default sorting is the natural order of
     * marsha code passed as parameter.
     * This method is internal method should only be used by *PropertyRepository*
     *
     *
     *  @param list - list of model that needs to be sorted
     * @param propertyCodeList - list of marsha codes provided by a caller (ViewModel)
     * @param getPropCode - function to return the property code of the model for sorting.
     *
     *
     */
    private fun <T : BaseModel> defaultSort(
            list: List<T>,
            propertyCodeList: List<String>,
            getPropCode: (T) -> String
    ) = if (list.isNotEmpty()) {
        val associatedResults = list.associateBy { getPropCode(it).uppercase() }
        propertyCodeList.toList().mapNotNull { associatedResults[it.uppercase()] }
    } else {
        emptyList()
    }
}
