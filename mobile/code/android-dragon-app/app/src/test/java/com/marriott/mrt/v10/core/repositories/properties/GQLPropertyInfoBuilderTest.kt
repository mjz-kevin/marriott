@file:OptIn(ExperimentalCoroutinesApi::class)

package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyBasicInformationListQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyBasicInformationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ContactlessFeatures
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.PropertyBasicInformation
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyMediaDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.BazaarVoiceService
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResponse
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.BazaarResult
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.ProductStatistics
import com.marriott.mrt.v10.core.networking.ratings_and_reviews.response.ReviewStatistics
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.DESTINATION_FEE_DESCRIPTION_TYPE
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils.Companion.RESORT_FEE_DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.HEADER_MESSAGE_TYPE
import com.marriott.mrt.v10.model.property.LONG_DESCRIPTION_TYPE
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.SHORT_DESCRIPTION_TYPE
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GQLPropertyInfoBuilderTest : MarriottBaseBuilderTest<GQLPropertyInfoBuilder>() {

    private val propertyAPIService: PropertyGQLService = mockk(relaxed = true)
    private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao = mockk(relaxed = true)
    private val propertyMediaDao: PropertyMediaDao = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val voiceService: BazaarVoiceService = mockk(relaxed = true)

    override fun builderProvider(): GQLPropertyInfoBuilder {
        return GQLPropertyInfoBuilder(
                propertyAPIService = propertyAPIService,
                preLoadPropertyInfoDao = preLoadPropertyInfoDao,
                propertyMediaDao = propertyMediaDao,
                featureFlagRepository = featureFlagRepository,
                voiceService = voiceService
        )
    }

    @Test
    fun `load single property with contactless and reviews from BV`() {
        val propertyCode = "123"
        val descriptions = buildDescriptions(hasResortFee = true, hasDestinationFee = true)
        val useDac = true

        //stub out the BV fetch.
        coEvery {
            propertyAPIService.fetchPropertyBasicInfo(any(), useDac)
        } returns EitherUtils.buildGQLSuccessEither(mockPropertyInfo(propertyCode = propertyCode, descriptions = descriptions))

        mockBazaarVoice(propertyCode = propertyCode, totalCount = 100, rating = 4.2f)
        setupBuilder()

        runTest {
            val result = builder.build(propertyCode, useDac)

            //verify results are correct
            result.verifySuccess {
                propertyCode isEqualTo propertyCode
                totalReviewCount isEqualTo 100
                averageOverallRating isEqualTo 4.2f
                longDescription isEqualTo "long"
                shortDescription isEqualTo "short"
                description isEqualTo "description"
                Amenity.MOBILE_KEY.isAmenitySupported(amenitiesFlags).isTrue()
                descriptionHeaderMessage isEqualTo "header"
                hasResortFee().isTrue()
                hasDestinationFee().isTrue()
            }

            //verify that photo tour data is saved
            coVerify {
                propertyMediaDao.insert(any<List<PropertyMediaModel>>())
            }
        }
    }

    @Test
    fun `load single property with no contactless and no reviews from BV`() {
        val propertyCode = "123"
        val descriptions = buildDescriptions(hasResortFee = true, hasDestinationFee = true)
        val useDac = true
        //stub out the BV fetch.
        mockBazaarVoice(propertyCode = propertyCode, totalCount = 0, rating = 0f)

        coEvery {
            propertyAPIService.fetchPropertyBasicInfo(any(), useDac)
        } returns EitherUtils.buildGQLSuccessEither(mockPropertyInfo(propertyCode = propertyCode, mobileKeyEnabled = false, descriptions = descriptions))

        setupBuilder()

        runTest {
            val result = builder.build(propertyCode, useDac)

            //verify results are correct
            result.verifySuccess {
                propertyCode isEqualTo propertyCode
                totalReviewCount isEqualTo 0
                averageOverallRating isEqualTo 0f
                longDescription isEqualTo "long"
                shortDescription isEqualTo "short"
                description isEqualTo "description"
                descriptionHeaderMessage isEqualTo "header"
                Amenity.MOBILE_KEY.isAmenitySupported(amenitiesFlags).isFalse()
                hasResortFee().isTrue()
                hasDestinationFee().isTrue()
            }

            //verify that photo tour data is saved
            coVerify {
                propertyMediaDao.insert(any<List<PropertyMediaModel>>())
            }
        }
    }

    @Test
    fun `fail to load single property`() {
        val propertyCode = "123"
        val useDac = true
        mockBazaarVoice(propertyCode)

        coEvery {
            propertyAPIService.fetchPropertyBasicInfo(any(), useDac)
        } returns EitherUtils.buildGQLFailureError("failed property")

        setupBuilder()
        runTest {
            val result = builder.build(propertyCode, useDac)

            //verify failure
            result.verifyError(message = "failed property")
            //verify no other calls made to BV, Photo Tour, or Contactless
            coVerify(exactly = 0) {
                propertyMediaDao.insert(any<List<PropertyMediaModel>>())
            }
        }
    }

    @Test
    fun `successfully load 50 properties from list`() {
        val propertyCode = "123"
        val useDac = true
        val propertyCodeList = List(50) { propertyCode }
        val descriptions = buildDescriptions(hasResortFee = true, hasDestinationFee = true)
        //stub out the BV fetch.
        coEvery {
            propertyAPIService.fetchPropertyBasicInfoList(any(), useDac)
        } returns EitherUtils.buildGQLSuccessEither(mockPropertyInfoList(propertyCodes = propertyCodeList, descriptions = descriptions))

        mockBazaarVoice(propertyCode = propertyCode, totalCount = 100, rating = 4.2f)
        setupBuilder()

        runTest {
            val result = builder.buildList(propertyCodeList, useDac)

            //verify results are correct
            result.verifySuccess {
                this.size isEqualTo 50
                val firstProperty = get(0)
                firstProperty.propertyCode isEqualTo propertyCode
                firstProperty.totalReviewCount isEqualTo 100
                firstProperty.averageOverallRating isEqualTo 4.2f
                firstProperty.longDescription isEqualTo "long"
                firstProperty.shortDescription isEqualTo "short"
                firstProperty.description isEqualTo "description"
                Amenity.MOBILE_KEY.isAmenitySupported(firstProperty.amenitiesFlags).isTrue()
                firstProperty.descriptionHeaderMessage isEqualTo "header"
                firstProperty.hasResortFee().isTrue()
                firstProperty.hasDestinationFee().isTrue()
            }

            //verify that photo tour data is saved
            coVerify {
                propertyMediaDao.insert(any<List<PropertyMediaModel>>())
            }
        }
    }

    @Test
    fun `successfully load 25 property from api and fail other 25`() {
        val propertyCode = "123"
        val propertyCodeList = List(50) { propertyCode }
        val descriptions = buildDescriptions(hasResortFee = true, hasDestinationFee = true)
        val useDac = true
        //return first 25 success and second 25 failure
        coEvery {
            propertyAPIService.fetchPropertyBasicInfoList(any(), useDac)
        } returns EitherUtils.buildGQLSuccessEither(mockPropertyInfoList(propertyCodes = propertyCodeList.subList(0, 25), descriptions = descriptions)) andThen EitherUtils.buildGQLFailureError("second 25 failed")

        mockBazaarVoice(propertyCode = propertyCode, totalCount = 100, rating = 4.2f)
        setupBuilder()

        runTest {
            val result = builder.buildList(propertyCodeList, useDac)

            //verify results are correct
            result.verifySuccess {
                this.size isEqualTo 25
                val firstProperty = get(0)
                firstProperty.propertyCode isEqualTo propertyCode
                firstProperty.totalReviewCount isEqualTo 100
                firstProperty.averageOverallRating isEqualTo 4.2f
                firstProperty.longDescription isEqualTo "long"
                firstProperty.shortDescription isEqualTo "short"
                firstProperty.description isEqualTo "description"
                Amenity.MOBILE_KEY.isAmenitySupported(firstProperty.amenitiesFlags).isTrue()
                firstProperty.descriptionHeaderMessage isEqualTo "header"
                firstProperty.hasResortFee().isTrue()
                firstProperty.hasDestinationFee().isTrue()
            }

            //verify that photo tour data is saved
            coVerify {
                propertyMediaDao.insert(any<List<PropertyMediaModel>>())
            }
        }
    }

    @Test
    fun `fail to load list of properties`() {
        val propertyCode = "123"
        val propertyCodeList = List(50) { propertyCode }
        val useDac = true
        //stub out the BV fetch.
        coEvery {
            propertyAPIService.fetchPropertyBasicInfoList(any(), useDac)
        } returns EitherUtils.buildGQLFailureError("failed to load list")

        setupBuilder()
        runTest {
            val result = builder.buildList(propertyCodeList, useDac)

            //verify failure
            result.verifyError(message = "failed to load list")
            //verify no other calls made to BV, Photo Tour, or Contactless
            coVerify(exactly = 0) {
                propertyMediaDao.insert(any<List<PropertyMediaModel>>())
            }
        }
    }

    /**
     * Function that abstracts away mocking various property query data results.
     * You can provide variables you want and have them return in the mocks if you desire.
     */
    private fun mockPropertyInfo(
            propertyCode: String,
            mobileKeyEnabled: Boolean = true,
            isBookable: Boolean = true,
            descriptions: List<PropertyBasicInformation.Description> = emptyList()
    ): AndroidPropertyBasicInformationQuery.Data {
        val hotelMedia = defaultData<PropertyBasicInformation.Media>().copy(
            photoTour = listOf(defaultData<PropertyBasicInformation.PhotoTour>())
        )
        val onHotel = defaultData<PropertyBasicInformation.OnHotel>().copy(media = hotelMedia)

        val contactlessFeatures = defaultData<ContactlessFeatures>().copy(
            propertyCode = propertyCode,
            mobileKeyEnabled = mobileKeyEnabled
        )
        val contactlessFeaturesQuery = defaultData<AndroidPropertyBasicInformationQuery.ContactlessFeature>().copy(
            contactlessFeatures = contactlessFeatures
        )
        val basicInfo = defaultData<PropertyBasicInformation.BasicInformation>().copy(
                bookable = isBookable,
                descriptions = descriptions
        )

        val propBasicInfo = defaultData<PropertyBasicInformation>().copy(
                id = propertyCode,
                basicInformation = basicInfo,
                onHotel = onHotel
        )

        val pb = AndroidPropertyBasicInformationQuery.Property(
                __typename = "type",
                propertyBasicInformation = propBasicInfo
        )

        return AndroidPropertyBasicInformationQuery.Data(
                property = pb,
                contactlessFeatures = listOf(contactlessFeaturesQuery)
        )
    }

    /**
     * Function that abstracts away mocking various property query data results when loading as a list.
     * You can provide variables you want and have them return in the mocks if you desire.
     */
    private fun mockPropertyInfoList(
            propertyCodes: List<String>,
            mobileKeyEnabled: Boolean = true,
            isBookable: Boolean = true,
            descriptions: List<PropertyBasicInformation.Description> = emptyList()
    ): AndroidPropertyBasicInformationListQuery.Data {
        val hotelMedia = defaultData<PropertyBasicInformation.Media>().copy(
            photoTour = listOf(defaultData<PropertyBasicInformation.PhotoTour>())
        )
        val onHotel = defaultData<PropertyBasicInformation.OnHotel>().copy(media = hotelMedia)

        val contactlessFeatures = defaultData<ContactlessFeatures>().copy(
            propertyCode = propertyCodes[0],
            mobileKeyEnabled = mobileKeyEnabled
        )
        val contactlessFeaturesQuery = defaultData<AndroidPropertyBasicInformationListQuery.ContactlessFeature>().copy(
            contactlessFeatures = contactlessFeatures
        )
        val basicInfo = defaultData<PropertyBasicInformation.BasicInformation>().copy(
                bookable = isBookable,
                descriptions = descriptions
        )
        val propBasicInfo = defaultData<PropertyBasicInformation>().copy(
                id = propertyCodes[0],
                basicInformation = basicInfo,
                onHotel = onHotel
        )

        val propById = AndroidPropertyBasicInformationListQuery.PropertiesById(
                propertyBasicInformation = propBasicInfo,
                __typename = ""
        )
        return AndroidPropertyBasicInformationListQuery.Data(
                propertiesByIds = List(propertyCodes.size) { propById },
                contactlessFeatures = List(propertyCodes.size) { contactlessFeaturesQuery }
        )
    }

    /**
     * Utility to build out descriptions
     */
    private fun buildDescriptions(
            description: String = "description",
            shortDescription: String = "short",
            longDescription: String = "long",
            headerDescription: String = "header",
            hasResortFee: Boolean = false,
            hasDestinationFee: Boolean = false,
    ): List<PropertyBasicInformation.Description> {
        return mutableListOf<PropertyBasicInformation.Description>().apply {
            addDescription(description, DESCRIPTION_TYPE)
            addDescription(longDescription, LONG_DESCRIPTION_TYPE)
            addDescription(shortDescription, SHORT_DESCRIPTION_TYPE)
            addDescription(headerDescription, HEADER_MESSAGE_TYPE)
            if (hasResortFee) {
                addDescription("resort fee", RESORT_FEE_DESCRIPTION_TYPE)
            }
            if (hasDestinationFee) {
                addDescription("destination fee", DESTINATION_FEE_DESCRIPTION_TYPE)
            }
        }
    }

    /**
     * utility to abstract away the construction of descriptions
     */
    private fun MutableList<PropertyBasicInformation.Description>.addDescription(description: String, type: String) {
        add(
                PropertyBasicInformation.Description(
                        text = description,
                        type = PropertyBasicInformation.Type(code = type, description = null)
                )
        )
    }

    /**
     * function to quickly stub out BV response and return specific values for the ratings
     */
    private fun mockBazaarVoice(
            propertyCode: String,
            rating: Float = 5.0f,
            totalCount: Int = 1
    ) {
        val mockBVResponse = mockk<BazaarResponse>(relaxed = true)
        val mockBVResult = mockk<BazaarResult>(relaxed = true)
        val mockProdStats = mockk<ProductStatistics>(relaxed = true)
        val mockRevStats = mockk<ReviewStatistics>(relaxed = true)

        every { mockBVResponse.results } returns listOf(mockBVResult)
        every { mockBVResult.productStatistics } returns mockProdStats
        every { mockProdStats.reviewStatistics } returns mockRevStats
        every { mockProdStats.productId } returns propertyCode
        every { mockRevStats.averageOverallRating } returns rating
        every { mockRevStats.totalReviewCount } returns totalCount

        coEvery { voiceService.fetchBazaarVoiceContent(any()) } returns Either.Success(mockBVResponse)
    }
}
