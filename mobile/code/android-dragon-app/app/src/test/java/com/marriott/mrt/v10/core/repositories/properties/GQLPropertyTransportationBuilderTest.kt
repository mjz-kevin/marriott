package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyTransportationQuery
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertyTransportationBuilderTest : MarriottBaseBuilderTest<GQLPropertyTransportationBuilder>() {
    private val propertyAPIService: PropertyGQLService = mockk()
    override fun builderProvider() = GQLPropertyTransportationBuilder(
            propertyAPIService = propertyAPIService
    )

    @Test
    fun `Successful load with no transportation`() {
        val propCode = "123"

        val data = AndroidPropertyTransportationQuery.Data(
                AndroidPropertyTransportationQuery.Property(
                        transportation = emptyList()
                )
        )

        coEvery {
            propertyAPIService.fetchPropertyTransportation(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.transportationList.size isEqualTo 0
            }
        }
    }

    @Test
    fun `Successful load with multiple transportation`() {
        val propCode = "123"
        val defaultString = "default"

        DataDefaults.registerDefaultValue(defaultString)
        val transportation = defaultData<AndroidPropertyTransportationQuery.Transportation>()
        val data = AndroidPropertyTransportationQuery.Data(
                AndroidPropertyTransportationQuery.Property(
                        transportation = List(3) { transportation }
                )
        )
        coEvery {
            propertyAPIService.fetchPropertyTransportation(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.transportationList.size isEqualTo 3
                this.transportationList[0].run {
                }
            }
        }
    }

    @Test
    fun `Failure to load transportation`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyTransportation(propCode)
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifyError()
        }
    }
}
