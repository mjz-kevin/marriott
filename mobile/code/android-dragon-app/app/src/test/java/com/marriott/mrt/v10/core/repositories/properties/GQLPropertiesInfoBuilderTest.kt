package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertiesByGeolocationQuery
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertiesGQLService
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertiesInfoBuilderTest : MarriottBaseBuilderTest<GQLPropertiesInfoBuilder>() {

    private val propertiesAPIService: PropertiesGQLService = mockk(relaxed = true)
    private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    override fun builderProvider() = GQLPropertiesInfoBuilder(
            propertiesAPIService = propertiesAPIService,
            preLoadPropertyInfoDao = preLoadPropertyInfoDao,
            propertyInfoDao = propertyInfoDao
    )

    @Test
    fun `find properties by geo success - from property DAO`() {
        val lat = 123.0
        val long = 213.0
        val distance = 100.0
        val defaultString = "default"

        registerDefaultValue(distance)
        registerDefaultValue(defaultString)
        val edge = defaultData<AndroidPropertiesByGeolocationQuery.Edge>()
        val properties = defaultData<AndroidPropertiesByGeolocationQuery.SearchPropertiesByGeolocation>().copy(
                edges = listOf(edge),
                total = 1
        )
        coEvery {
            propertiesAPIService.fetchPropertiesByGeolocation(search = any(), sort = any())
        } returns EitherUtils.buildGQLSuccessEither(AndroidPropertiesByGeolocationQuery.Data(properties))

        val propInfo = defaultData<PropertyInfoModel>().copy(fallbackPrimaryImageUrl = defaultString)
        coEvery {
            propertyInfoDao.getPropertyInfo(defaultString)
        } returns propInfo

        setupBuilder()

        runTest {
            val result = builder.findPropertiesByGeoLocation(Pair(lat, long))
            result.verifySuccess {
                this.size isEqualTo 1
                this[0].run {
                    this.brandCode isEqualTo defaultString
                    this.distance isEqualTo distance
                    this.propertyCode isEqualTo defaultString
                    this.imageUrl isEqualTo defaultString
                }
            }
        }
    }

    @Test
    fun `find properties by geo success - from preload DAO`() {
        val lat = 123.0
        val long = 213.0
        val distance = 100.0
        val defaultString = "default"

        registerDefaultValue(distance)
        registerDefaultValue(defaultString)
        val edge = defaultData<AndroidPropertiesByGeolocationQuery.Edge>()
        val properties = defaultData<AndroidPropertiesByGeolocationQuery.SearchPropertiesByGeolocation>().copy(
                edges = listOf(edge),
                total = 1
        )
        coEvery {
            propertiesAPIService.fetchPropertiesByGeolocation(search = any(), sort = any())
        } returns EitherUtils.buildGQLSuccessEither(AndroidPropertiesByGeolocationQuery.Data(properties))

        val propInfo = defaultData<PreLoadPropertyModel>().copy(primaryImageURL = defaultString)
        coEvery {
            propertyInfoDao.getPropertyInfo(defaultString)
        } returns null

        coEvery {
            preLoadPropertyInfoDao.getPreLoadPropertyInfo(defaultString)
        } returns propInfo

        setupBuilder()

        runTest {
            val result = builder.findPropertiesByGeoLocation(Pair(lat, long))
            result.verifySuccess {
                this.size isEqualTo 1
                this[0].run {
                    this.brandCode isEqualTo defaultString
                    this.distance isEqualTo distance
                    this.propertyCode isEqualTo defaultString
                    this.imageUrl isEqualTo defaultString
                }
            }
        }
    }

    @Test
    fun `find properties by geo failure`() {
        coEvery {
            propertiesAPIService.fetchPropertiesByGeolocation(search = any(), sort = any())
        } returns EitherUtils.buildGQLFailureError("failureMessage")

        setupBuilder()

        runTest {
            val result = builder.findPropertiesByGeoLocation(Pair(10.0, 11.0))
            result.verifyError(message = "Failed to fetch properties by geolocation: (10.0, 11.0)")
        }
    }
}
