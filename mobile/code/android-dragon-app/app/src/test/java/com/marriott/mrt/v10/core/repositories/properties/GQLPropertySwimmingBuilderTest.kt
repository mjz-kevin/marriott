package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertySwimmingQuery
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertySwimmingBuilderTest : MarriottBaseBuilderTest<GQLPropertySwimmingBuilder>() {
    private val propertyAPIService: PropertyGQLService = mockk()
    override fun builderProvider() = GQLPropertySwimmingBuilder(
            propertyAPIService = propertyAPIService
    )

    @Test
    fun `Successful load with no swimming`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertySwimming(propCode)
        } returns EitherUtils.buildGQLSuccessEither(DataDefaults.defaultData())

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.swimmingList.size isEqualTo 0
            }
        }
    }

    @Test
    fun `Successful load with multiple swimming`() {
        val propCode = "123"
        val defaultString = "default"

        DataDefaults.registerDefaultValue(defaultString)

        val node = DataDefaults.defaultData<AndroidPropertySwimmingQuery.Node>()
        val edge = AndroidPropertySwimmingQuery.Edge(node)
        val data = AndroidPropertySwimmingQuery.Data(
                AndroidPropertySwimmingQuery.Property(
                        AndroidPropertySwimmingQuery.Swimming(
                                edges = List(3) { edge },
                                total = 3
                        )
                )
        )
        coEvery {
            propertyAPIService.fetchPropertySwimming(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.swimmingList.size isEqualTo 3
                this.swimmingList[0].run {
                    categoryDescription isEqualTo defaultString
                    onProperty.isFalse()
                    swimmingId isEqualTo defaultString
                    operationHours isEqualTo defaultString
                }
            }
        }
    }

    @Test
    fun `Failure to load swimming`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertySwimming(propCode)
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifyError()
        }
    }
}
