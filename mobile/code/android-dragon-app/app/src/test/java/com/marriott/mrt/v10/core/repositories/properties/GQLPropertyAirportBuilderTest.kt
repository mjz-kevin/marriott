package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAirportQuery
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertyAirportBuilderTest : MarriottBaseBuilderTest<GQLPropertyAirportBuilder>() {

    private val propertyAPIService: PropertyGQLService = mockk()
    override fun builderProvider() = GQLPropertyAirportBuilder(
            propertyAPIService = propertyAPIService
    )

    @Test
    fun `successful airport load with multiple airports returned`() {
        val propCode = "123"
        val defaultInt = 10
        val defaultDouble = 12.0
        val defaultString = "default"

        registerDefaultValue(defaultInt)
        registerDefaultValue(defaultDouble)
        registerDefaultValue(defaultString)
        val fee = defaultData<AndroidPropertyAirportQuery.Fee>()
        val airport = defaultData<AndroidPropertyAirportQuery.Airport>().copy(fees = listOf(fee))
        val property = AndroidPropertyAirportQuery.Property(List(3) { airport })
        val data = AndroidPropertyAirportQuery.Data(property)
        coEvery {
            propertyAPIService.fetchPropertyAirport(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propertyCode
                this.airports.size isEqualTo 3
                this.airports[0].run {
                    this.complimentaryShuttle.isFalse()
                    this.distanceValue isEqualTo 12.0F
                    //verify fees
                    val returnedFee = this.fees[0]
                    returnedFee.value isEqualTo defaultInt
                    returnedFee.valueDecimalPoint isEqualTo defaultInt
                    returnedFee.frequency isEqualTo defaultString
                }
            }
        }
    }

    @Test
    fun `successful airport load with 0 airports returned`() {
        val propCode = "123"
        setupBuilder()

        val property = AndroidPropertyAirportQuery.Property(emptyList())
        val data = AndroidPropertyAirportQuery.Data(property)
        coEvery {
            propertyAPIService.fetchPropertyAirport(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.airports.size isEqualTo 0
            }
        }
    }

    @Test
    fun `failed airport load`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyAirport(propCode)
        } returns EitherUtils.buildGQLFailureError("error")

        setupBuilder()

        runTest {
            val result = builder.build(propCode)
            result.verifyError()
        }
    }
}
