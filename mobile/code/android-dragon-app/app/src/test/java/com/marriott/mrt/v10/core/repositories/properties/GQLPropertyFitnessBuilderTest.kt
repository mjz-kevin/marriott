package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFitnessQuery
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

class GQLPropertyFitnessBuilderTest : MarriottBaseBuilderTest<GQLPropertyFitnessBuilder>() {
    private val propertyAPIService: PropertyGQLService = mockk(relaxed = true)
    override fun builderProvider() = GQLPropertyFitnessBuilder(
            propertyAPIService = propertyAPIService
    )

    @Test
    fun `Successful load with no fitness options`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyFitness(propCode)
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.fitnessList.size isEqualTo 0
            }
        }
    }

    @Test
    fun `Successful load with multiple fitness options`() {
        val propCode = "123"
        val defaultString = "default"

        registerDefaultValue(123.0)
        registerDefaultValue(defaultString)
        val fitnessDetails = defaultData<AndroidPropertyFitnessQuery.FitnessDetail>()
        val edge = defaultData<AndroidPropertyFitnessQuery.Edge>().run {
            copy(node = this.node?.copy(fitnessDetails = listOf(fitnessDetails)))
        }
        val fitness = AndroidPropertyFitnessQuery.Fitness(edges = List(3) { edge }, total = 3)
        val data = AndroidPropertyFitnessQuery.Data(
                AndroidPropertyFitnessQuery.Property(
                        fitness
                )
        )
        coEvery {
            propertyAPIService.fetchPropertyFitness(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.fitnessList.size isEqualTo 3
                this.fitnessList[0].run {
                    this.description isEqualTo defaultString
                    this.distanceUnitCode isEqualTo defaultString
                    this.onProperty.isFalse()
                }
            }
        }
    }

    @Test
    fun `Failure to load fitness options`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyFitness(propCode)
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifyError()
        }
    }
}
