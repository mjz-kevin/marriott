package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyAttractionsQuery
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertyAttractionBuilderTest : MarriottBaseBuilderTest<GQLPropertyAttractionsBuilder>() {
    private val propertyAPIService: PropertyGQLService = mockk(relaxed = true)
    override fun builderProvider() = GQLPropertyAttractionsBuilder(
            propertyAPIService = propertyAPIService
    )

    @Test
    fun `Successful load with no property attractions`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyAttractions(propCode)
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        setupBuilder()

        runTest {
            val result = builder.build(propCode, null)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.total isEqualTo 0
            }
        }
    }

    @Test
    fun `Successful load with multiple property attractions`() {
        val propCode = "123"
        val defaultName = "Attraction Name"
        val defaultAttractionId = "Attraction Id"
        val defaultAttractionDescription = "Attraction Description"
        val defaultUrl = "http://attraction.url"
        val defaultEmail = listOf("attraction@hotel.com")
        val defaultPhone = listOf("(555)554-2333")

        val edge = defaultData<AndroidPropertyAttractionsQuery.Edge>().run {
            copy(
                    node = this.node?.copy(
                            id = defaultAttractionId,
                            name = defaultName,
                            category = AndroidPropertyAttractionsQuery.Category(
                                    description = defaultAttractionDescription
                            ),
                            url = defaultUrl,
                            contactInformation = AndroidPropertyAttractionsQuery.ContactInformation(
                                    phones = defaultPhone,
                                    emails = defaultEmail,
                            )
                    )
            )
        }
        val attractions = AndroidPropertyAttractionsQuery.Attractions(edges = List(3) { edge })
        val data = AndroidPropertyAttractionsQuery.Data(
                property = AndroidPropertyAttractionsQuery.Property(
                        attractions = attractions
                )
        )
        coEvery {
            propertyAPIService.fetchPropertyAttractions(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode, null)

            result.verifySuccess {
                this.total isEqualTo 3
                this.propertyCode isEqualTo propCode
                this.attractionsList.size isEqualTo 3
                this.attractionsList.first().run {
                    this.id isEqualTo defaultAttractionId
                    this.name isEqualTo defaultName
                    this.description isEqualTo defaultAttractionDescription
                    this.url isEqualTo defaultUrl
                    this.emails isEqualTo defaultEmail
                }
            }
        }
    }

    @Test
    fun `Successful load with multiple property attractions null values backup`() {
        val propCode = "123"
        val defaultName = "Attraction Name"
        val defaultAttractionId = "Attraction Id"
        val defaultAttractionDescription = "Attraction Description"
        val defaultUrl = "http://attraction.url"
        val defaultEmail = listOf("attraction@hotel.com")
        val defaultPhone = listOf("(555)554-2333")

        val existingAttractionsModel = PropertyAttractionsModel(
            propertyCode = propCode,
            attractionsList = List(3) {
                PropertyAttraction(
                        id = defaultAttractionId,
                        name = defaultName,
                        description = defaultAttractionDescription,
                        url = defaultUrl,
                        phones = defaultPhone,
                        emails = defaultEmail
                )
            },
            total = 3
        )

        val edge = defaultData<AndroidPropertyAttractionsQuery.Edge>().run {
            copy(
                    node = this.node?.copy(
                            id = defaultAttractionId,
                            name = null,
                            category = null,
                            url = null,
                            contactInformation = null
                    )
            )
        }
        val attractions = AndroidPropertyAttractionsQuery.Attractions(edges = List(3) { edge })
        val data = AndroidPropertyAttractionsQuery.Data(
                property = AndroidPropertyAttractionsQuery.Property(
                        attractions = attractions
                )
        )
        coEvery {
            propertyAPIService.fetchPropertyAttractions(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode, existingAttractionsModel)

            result.verifySuccess {
                this.total isEqualTo 3
                this.propertyCode isEqualTo propCode
                this.attractionsList.size isEqualTo 3
                this.attractionsList.first().run {
                    this.id isEqualTo defaultAttractionId
                    this.name isEqualTo defaultName
                    this.description isEqualTo defaultAttractionDescription
                    this.url isEqualTo defaultUrl
                    this.emails isEqualTo defaultEmail
                }
            }
        }
    }

    @Test
    fun `Failure to load property attractions`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyAttractions(propCode)
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.build(propCode, null)

            result.verifyError()
        }
    }
}
