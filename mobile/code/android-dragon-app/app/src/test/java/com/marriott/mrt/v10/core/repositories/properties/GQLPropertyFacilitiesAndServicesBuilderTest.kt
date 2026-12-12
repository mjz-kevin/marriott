package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFacilitiesAndServicesQuery
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.HOUSEKEEPING_TYPE_CODE
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertyFacilitiesAndServicesBuilderTest : MarriottBaseBuilderTest<GQLPropertyFacilitiesAndServicesBuilder>() {
    private val propertyAPIService: PropertyGQLService = mockk(relaxed = true)
    override fun builderProvider() = GQLPropertyFacilitiesAndServicesBuilder(
            propertyAPIService = propertyAPIService
    )

    @Test
    fun `success with empty services`() {
        val propCode = "123"
        coEvery {
            propertyAPIService.fetchPropertyFacilitiesAndServices(propCode)
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.housekeepingList.size isEqualTo 0
            }
        }
    }

    @Test
    fun `success with multiple services`() {
        val propCode = "123"
        val defaultInt = 10
        val defaultDouble = 12.0
        val defaultString = "default"

        registerDefaultValue(defaultInt)
        registerDefaultValue(defaultDouble)
        registerDefaultValue(defaultString)

        val serviceDetails = defaultData<AndroidPropertyFacilitiesAndServicesQuery.Detail>()
        val services = defaultData<AndroidPropertyFacilitiesAndServicesQuery.FacilitiesAndService>().run {
            copy(
                    details = listOf(serviceDetails),
                    categoryType = this.categoryType?.copy(code = HOUSEKEEPING_TYPE_CODE)
            )
        }

        coEvery {
            propertyAPIService.fetchPropertyFacilitiesAndServices(propCode)
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidPropertyFacilitiesAndServicesQuery.Data(
                        AndroidPropertyFacilitiesAndServicesQuery.Property(facilitiesAndServices = listOf(services))
                )
        )

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.housekeepingList.size isEqualTo 1
                this.housekeepingList[0].run {
                    key isEqualTo defaultString
                    value isEqualTo defaultString
                    lookupId isEqualTo defaultString
                }
            }
        }
    }

    @Test
    fun `failed to load services`() {
        val propCode = "123"
        coEvery {
            propertyAPIService.fetchPropertyFacilitiesAndServices(propCode)
        } returns EitherUtils.buildGQLFailureError("error")

        setupBuilder()

        runTest {
            val result = builder.build(propCode)
            result.verifyError()
        }
    }
}
